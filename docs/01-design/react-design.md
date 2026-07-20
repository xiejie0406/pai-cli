# PaiCLI ReAct 设计与实现详解

> 本文说明 PaiCLI 默认执行路径 ReAct（Reasoning + Acting）的设计思路、循环逻辑与关键实现，并用具体例子讲清楚一轮对话内部发生了什么。
>
> 涉及源文件：
> - [Agent.java](../src/main/java/com/paicli/agent/Agent.java) —— ReAct 主循环
> - [AgentBudget.java](../src/main/java/com/paicli/agent/AgentBudget.java) —— 循环退出的三道保险阀
> - [ToolRegistry.java](../src/main/java/com/paicli/tool/ToolRegistry.java) —— 工具定义与并行执行

---

## 一、什么是 ReAct

ReAct 是 "Reasoning + Acting" 的缩写，核心思想是让 LLM 在一次任务中**交替进行"思考"和"行动"**，而不是一次性给出答案：

```
思考（Reasoning）→ 行动（Acting，调用工具）→ 观察（Observation，工具结果）
   ↑                                                          │
   └──────────────────────────────────────────────────────────┘
                        循环，直到不再需要工具
```

LLM 每一轮可以：
1. **调用工具**（读文件、搜代码、执行命令……），拿到结果后继续下一轮思考；
2. **直接给出最终回复**（不再调用工具），此时循环结束。

PaiCLI 把 ReAct 作为**默认执行路径**：用户的普通输入（不带 `/plan`、`/team`）都走这条路。入口是 `Agent.run(String userInput)`。

---

## 二、整体循环逻辑

`Agent.run()` 是一个 `while (true)` 循环，**退出权主要交给 LLM 自己**——只要它返回了 content 且不再调用工具，循环就结束。`AgentBudget` 只在异常情况下兜底。

### 2.1 一轮迭代的伪代码

```
run(userInput):
    1. 预处理：清理历史图片 payload、存短期记忆、检索长期记忆注入 system prompt
    2. 把用户输入加入 conversationHistory
    3. while (true):
         a. 检查取消信号 → 取消则返回
         b. 注入挂起的 LSP 诊断（如有）
         c. maybeCompactHistory()  —— 上下文接近窗口上限就压缩早期对话
         d. budget.check()  —— 三道保险阀，命中任一就强制收尾
         e. budget.beginIteration()  —— 轮次 +1
         f. 调 llmClient.chat(history, tools, streamRenderer)  —— 流式拿回复
         g. budget.recordTokens(...)  —— 记账
         h. if (response.hasToolCalls()):       # 有工具调用 → 行动
                - 把 assistant 消息（含 toolCalls）加入历史
                - executeToolCalls(...)  —— 并行执行
                - 把每个 tool 结果加入历史
                - continue   # 回到循环顶部，让 LLM 看结果继续想
            else:                               # 无工具调用 → 收尾
                - 把 assistant 最终回复加入历史
                - 记账、推状态栏
                - return 最终回复
```

对应代码在 [Agent.java:153-259](../src/main/java/com/paicli/agent/Agent.java#L153-L259)。

### 2.2 关键判定：`response.hasToolCalls()`

这是整个循环的分叉点（[Agent.java:199](../src/main/java/com/paicli/agent/Agent.java#L199)）：

- **为 true**：LLM 决定"我需要先做点事再回答"。把它的工具调用执行掉，结果塞回历史，`continue` 进入下一轮。
- **为 false**：LLM 认为"我已经有足够信息了"，`response.content()` 就是给用户的最终答案，`return` 退出。

> 设计要点：循环不靠固定轮数控制，而靠 LLM 的自然停止。这让简单问题一轮结束，复杂问题自己多走几轮，无需预设步数。

---

## 三、举例：一次"修改文件"任务的完整循环

假设用户输入：

```
帮我把 README.md 里的 "PaiCLI" 全部改成 "PAI-CLI"
```

LLM 完成不了"凭空知道文件内容"，它会自己拆成多轮：

### 第 1 轮：思考 + 行动（读文件）

LLM 返回（流式）：
- reasoning：`需要先看 README.md 的内容才能知道哪里有 PaiCLI`
- toolCalls：`read_file({ "path": "README.md" })`

`hasToolCalls() == true`：
1. assistant 消息（含这次 `read_file` 调用）加入历史；
2. `executeToolCalls()` 真正去读文件，返回文件全文；
3. tool 结果消息加入历史；
4. `continue`。

此时 `conversationHistory` 变成：
```
[system, user("帮我改…"), assistant(toolCall: read_file), tool(README 全文)]
```

### 第 2 轮：思考 + 行动（写文件）

LLM 这次看到了文件内容，返回：
- reasoning：`找到 3 处 PaiCLI，替换后写回`
- toolCalls：`write_file({ "path": "README.md", "content": "…替换后的全文…" })`

`hasToolCalls() == true`：再次执行工具（写回文件），结果加入历史，`continue`。

### 第 3 轮：收尾（无工具调用）

LLM 看到写入成功的结果，认为任务完成，返回：
- content：`已把 README.md 中的 3 处 "PaiCLI" 替换为 "PAI-CLI"。`
- 没有 toolCalls

`hasToolCalls() == false`：把这条最终回复加入历史，`return` 给用户。循环结束，整个任务走了 3 轮。

> 注意：第 1、2 轮的工具结果都**沉淀在 conversationHistory 里**，所以第 3 轮 LLM 能"记得"自己刚才读了什么、写了什么。这就是 ReAct 的"观察"环节。

---

## 四、并行工具执行

如果某一轮 LLM **同时**返回多个工具调用（比如一次要读 3 个文件），PaiCLI 不会串行一个个跑，而是并行。

### 4.1 实现：`ToolRegistry.executeTools()`

入口在 [ToolRegistry.java:1287](../src/main/java/com/paicli/tool/ToolRegistry.java#L1287)：

- **只有 1 个调用**：直接同步执行，不开线程池（[ToolRegistry.java:1296-1301](../src/main/java/com/paicli/tool/ToolRegistry.java#L1296-L1301)）。
- **多个调用**：开一个固定线程池，并发度 = `min(调用数, MAX_PARALLEL_TOOLS)`，其中 `MAX_PARALLEL_TOOLS = 4`（[ToolRegistry.java:63](../src/main/java/com/paicli/tool/ToolRegistry.java#L63)）。用 `invokeAll` 提交，带批次超时。

### 4.2 关键保证：结果顺序与原始调用一致

并行执行后，`futures` 按**提交顺序**收集结果（[ToolRegistry.java:1325-1346](../src/main/java/com/paicli/tool/ToolRegistry.java#L1325-L1346)），所以即使 3 个工具完成时间不同，回填到 `conversationHistory` 的顺序仍与 LLM 请求的 `toolCalls` 顺序严格对应。这点很重要——OpenAI 风格的 tool message 必须用 `tool_call_id` 一一对应，顺序错乱会让模型对不上号。

> 举例：LLM 一轮返回 `read_file(A.java)`、`read_file(B.java)`、`grep_code("foo")` 三个调用。三者并行跑，假设 grep 最快完成、读 B 最慢，但最终塞回历史的顺序仍是 A → B → grep，与请求顺序一致。

### 4.3 异常与超时

每个 future 单独处理（[ToolRegistry.java:1329-1345](../src/main/java/com/paicli/tool/ToolRegistry.java#L1329-L1345)）：
- 被取消（批次超时）→ 返回 `timedOut` 结果；
- 执行抛异常 → 返回 `failed` 结果，带异常消息；
- 不会因为一个工具失败而中断其他工具。

失败的工具结果也会作为 tool message 塞回历史，让 LLM 知道"这一步没成"，自己决定重试还是换路。

---

## 五、循环的三道保险阀：AgentBudget

循环主退出靠 LLM，但为了防止模型在异常情况下无限打转，`AgentBudget` 提供三道兜底（[AgentBudget.java:35-40](../src/main/java/com/paicli/agent/AgentBudget.java#L35-L40)）。每轮 `budget.check()` 按"先到先触发"判定，命中任一就强制收尾。

| 保险阀 | 触发条件 | 默认值 | 用途 |
|--------|----------|--------|------|
| **Token 预算** | 累计 input+output token ≥ 阈值 | `Integer.MAX_VALUE`（实质不限） | 成本控制，仅显式配置时生效 |
| **停滞检测** | 连续 N 轮工具调用的"名字+参数"完全相同 | N = 3 | 防死循环 |
| **硬轮数** | 累计迭代轮数 ≥ 上限 | 50 | 最后兜底 |

### 5.1 为什么 Token 预算默认不限

设计取舍写在 [AgentBudget.java:28-31](../src/main/java/com/paicli/agent/AgentBudget.java#L28-L31)：长上下文模型（GLM-5.1 200k、DeepSeek V4 1M）配合套餐用户的"无限 token"诉求，不再以 80%×window 当硬墙。需要严格成本控制（CI、自动批跑）时用系统属性显式启用：

```bash
-Dpaicli.react.token.budget=200000
-Dpaicli.react.stagnation.window=3
-Dpaicli.react.hard.max.iterations=50
```

### 5.2 停滞检测举例

`recordToolCalls()`（[AgentBudget.java:107-121](../src/main/java/com/paicli/agent/AgentBudget.java#L107-L121)）给每轮工具调用算一个"签名"= 所有 `工具名|参数;` 拼接。最近 3 轮签名完全相同就判定停滞。

假设 LLM 卡住了，连续三轮都返回一模一样的 `read_file({"path":"X.java"})`：
- 第 1 轮签名 `read_file|{"path":"X.java"};` 入队
- 第 2 轮相同签名入队
- 第 3 轮相同签名入队，队列满 3 且全相等 → `stagnant = true`
- 下一次 `check()` 返回 `STAGNATION_DETECTED`，循环被强制收尾，提示用户"检测到连续 3 轮重复的工具调用，疑似死循环"。

> 注意签名包含参数：如果 LLM 是"读 A、读 B、读 C"这种参数不同的调用，签名不同，不会误判为停滞。只有完全重复才算。

---

## 六、上下文管理：两道压缩

ReAct 循环会让 `conversationHistory` 不断变长（每轮加 assistant + 多条 tool 消息），所以有两道独立的压缩机制：

1. **短期记忆压缩**（MemoryManager，第 3 期）：压的是 `shortTermMemory`。
2. **对话历史压缩**（`ConversationHistoryCompactor`）：每轮调 LLM 前 `maybeCompactHistory()`（[Agent.java:341-352](../src/main/java/com/paicli/agent/Agent.java#L341-L352)）评估 `conversationHistory` 是否接近窗口上限，超阈值就把早期对话压成摘要。

**真正决定下一轮 LLM input token 的是第 2 道**。触发时终端会打印 `📦 上下文接近窗口上限，已把早期对话压缩为摘要后继续。`

此外每轮开始还会 `pruneHistoricalImagePayloads()`（[Agent.java:354-371](../src/main/java/com/paicli/agent/Agent.java#L354-L371)）：把历史消息里的图片 base64 大块清掉，只在最近一轮保留图片，避免图片 payload 反复占满上下文。

---

## 七、流式渲染：StreamRenderer

LLM 的回复是流式下发的，而且服务端可能把 `reasoning_content`（思考）和 `content`（正文）分多段、甚至乱序下发。终端是线性的、无法回头改已写出的字，所以 `StreamRenderer`（[Agent.java:833-1116](../src/main/java/com/paicli/agent/Agent.java#L833-L1116)）用一套状态机处理：

1. content 出现前，reasoning 有实质内容就立刻流式打印在"🧠 思考过程"下，同一轮用户输入只打印一次标题；
2. 纯空白的 reasoning delta 先暂存，不触发标题（避免出现"空的思考过程"）；
3. content 一出现就收尾 reasoning 区，进入正文流式输出；
4. 如果 content 开始**之后**又收到 reasoning（服务端把思考追加在答案后），缓冲到 `lateReasoning`，最后用"🧠 补充思考"独立展示，不污染正文。

工具调用前会 `resetBetweenIterations()` 先 flush 当前流式缓冲（[Agent.java:213](../src/main/java/com/paicli/agent/Agent.java#L213)），避免 HITL 提示插进来时标题和内容错位。

---

## 八、与另两条执行路径的关系

ReAct 是默认路径，另两条是它的"上层编排"：

| 路径 | 入口 | 触发 | 与 ReAct 的关系 |
|------|------|------|----------------|
| **ReAct** | `Agent.java` | 普通输入 | 本文主体 |
| **Plan-and-Execute** | `PlanExecuteAgent.java` | `/plan` | 先规划 DAG，每个子任务内部仍是 ReAct 式的工具循环 |
| **Multi-Agent** | `AgentOrchestrator.java` | `/team` | 多个 Agent 协作，每个 Agent 各自跑 ReAct |

三条路径**共享** `ToolRegistry`、`MemoryManager`、`SnapshotService`，并行工具执行都走同一个 `executeTools()`，不手写 for-loop。

---

## 九、小结

PaiCLI 的 ReAct 实现可以归纳成几句话：

1. **一个 `while(true)` 循环**，靠 `hasToolCalls()` 决定"继续行动"还是"收尾返回"。
2. **退出权交给 LLM**，`AgentBudget` 只做 token / 停滞 / 硬轮数三道兜底。
3. **工具并行执行**，并发度上限 4，结果顺序严格对应请求顺序。
4. **每轮维护 conversationHistory**，工具结果沉淀其中形成"观察"，配合两道压缩控制上下文规模。
5. **流式渲染**用状态机分离思考与正文，应对服务端乱序下发。
