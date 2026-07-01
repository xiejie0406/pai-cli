# PaiCLI × Claude Code 对标差距分析

> 编写日期：2026-07-01  
> 基准版本：PaiCLI v16.1.0（已交付第 1–23 期）  
> 信息来源：代码实际行为 > `AGENTS.md` > `phase-24-all-commands-review.md` > `claude-code-benchmark-requirements.md`  
>
> 本文不重复 `claude-code-benchmark-requirements.md` 的细节，而是在其基础上做**横向竞品视角的完整扫描**，给出更清晰的「已做好 / 差距在哪 / 生产级还缺什么」三段结论。

---

## 一、结论先行

| 维度 | 结论 |
|------|------|
| **Agent 内核** | 完整对齐。ReAct / Plan-Execute / Multi-Agent 三条路径均具备 |
| **工具集** | 基本对齐。最大缺口是 `edit_file`（局部精确编辑）和后台长进程 |
| **体验主路径** | 明显差距。无头模式、会话恢复、权限持久化三个日常高频场景缺失 |
| **扩展机制** | 部分缺失。自定义命令/Subagent/Hooks 机制尚未实现 |
| **差异化优势** | 微信 iLink 通道、7 个国产大模型、审计 JSONL、代码关系图谱——这四点超出 Claude Code |
| **生产化成熟度** | 距离真正生产级还差：测试覆盖率低、观测能力弱、无优雅降级、无多会话隔离 |

---

## 二、已对齐——做好的地方

### 2.1 Agent 执行内核

| 能力 | PaiCLI 实现 | 对标状态 |
|------|-------------|---------|
| ReAct 思考-行动-观察循环 | `Agent.java` 默认路径 | ✅ |
| Plan-and-Execute + DAG 依赖 | `/plan` + `PlanExecuteAgent.java` + `ExecutionPlan.java` | ✅ |
| 多角色 Multi-Agent 协作 | `/team` + `AgentOrchestrator.java`（规划者/执行者/检查者） | ✅ |
| 并行工具调用（4 并发） | 统一 `executeTools()`，结果保序 | ✅ |
| 上下文自动压缩 | `ContextCompressor` 摘要 + 三档 short/balanced/long | ✅ |
| 长上下文管理（200k–1M） | `ContextProfile` + prompt cache + Token 预算动态调整 | ✅ |
| Agent token 预算限制 | `AgentBudget.java` | ✅ |

### 2.2 工具集

| 工具 | 说明 | 对标状态 |
|------|------|---------|
| `read_file` | 分段读，≤2000 行，行号展示 | ✅ |
| `write_file` | 整文件覆盖，5MB 上限，行内 diff 渲染 | ✅ |
| `list_dir` | 目录列举 | ✅ |
| `glob_files` | Glob 实时扫描，排除 target/ 等构建目录 | ✅ |
| `grep_code` | ripgrep 优先 → Java 回退，≤200 结果 | ✅ |
| `search_code` | RAG 语义检索，Ollama nomic-embed-text，SQLite 持久化 | ✅ |
| `execute_command` | 60s 超时，黑名单拦截，8KB 截断 | ✅ |
| `web_search` | Step/智谱/SerpAPI/SearXNG 四种 provider | ✅ |
| `web_fetch` | Jsoup readability 正文提取，Markdown 输出 | ✅ |
| `revert_turn` | Side-Git 批量文件回写，HITL + 审计 | ✅ |
| `create_project` | Java/Python/Node 脚手架生成 | ✅ |
| MCP 动态工具 | `mcp__{server}__{tool}` 命名，自动注册/注销 | ✅ |

### 2.3 记忆系统

| 层次 | 实现 | 对标状态 |
|------|------|---------|
| 短期记忆（当前对话） | `conversationHistory` + 自动压缩 | ✅ |
| 长期记忆（跨会话） | `~/.paicli/memory/long_term_memory.json`，中文分词检索 | ✅ |
| 项目记忆（团队共享） | `PAI.md` 五级优先级，支持 `@path` 导入 | ✅（对标 CLAUDE.md） |

### 2.4 MCP 协议

| 特性 | 对标状态 |
|------|---------|
| stdio 子进程 transport | ✅ |
| Streamable HTTP transport | ✅ |
| resources 虚拟工具 | ✅ |
| prompts 模板 | ✅ |
| `@server:proto://path` 输入展开 | ✅ |
| 被动推送通知（list_changed / updated） | ✅ |
| 配置热合并（用户级 + 项目级） | ✅ |
| `${VAR}` 环境变量展开 | ✅ |
| CLI 运维（restart/logs/disable/enable） | ✅ |

### 2.5 安全与审计

| 特性 | 对标状态 |
|------|---------|
| HITL 三级危险 + 五种决策 | ✅ |
| PathGuard 路径围栏 | ✅ |
| CommandGuard 黑名单 | ✅ |
| `AuditLog` JSONL 按天，含脱敏 | ✅（**超出** Claude Code） |
| 非交互通道独立策略（微信白名单） | ✅ |

### 2.6 多模型支持

支持 7 个 provider：GLM、DeepSeek（HTTP/1.1 SSE + reasoning 续带）、StepFun（内置 StepSearch）、Kimi（thinking 续带）、FreeLLMAPI、讯飞星辰 MaaS（支持 LoRA）、MiniMax。运行时 `/model` 热切换，配置持久化。**在国产模型覆盖面上远超 Claude Code。**

### 2.7 TUI 与交互体验

| 特性 | 对标状态 |
|------|---------|
| JLine inline 流式 TUI（Claude Code 风格） | ✅ |
| Lanterna 全屏三栏 TUI | ✅（差异化，Claude Code 无） |
| Tab 补全（命令 + 文件 + MCP @ 引用） | ✅ |
| 实时语法高亮输入 | ✅ |
| 底部 dock（model/ctx/token/cost/cwd） | ✅ |
| 代码块语法高亮渲染 | ✅ |

### 2.8 差异化优势（超出 Claude Code）

| 特性 | 说明 |
|------|------|
| 微信 iLink 通道 | 第 23 期；扫码绑定，微信私聊触发 Agent 任务 |
| 审计日志 JSONL | 结构化记录每次工具调用结果，Claude Code 无内置审计 |
| 代码关系图谱 `/graph` | JavaParser AST，extends/implements/calls/contains 四维关系 |
| Runtime HTTP/SSE API | OpenAI Assistants 兼容；可被其他客户端调用 |
| 国产模型优先支持 | 七个 provider，覆盖国内主流大模型 |

---

## 三、差距——还没有对齐的地方

### 3.1 P0：核心体验缺口（每天都会踩到）

#### ❌ edit_file（局部精确编辑）

**现状**：只有 `write_file`，大文件每次改动都要整文件重写。  
**影响**：① 浪费大量 token；② Agent 容易误改未触及的代码；③ diff 展示为整文件而非局部变化，HITL 审核负担大。  
**Claude Code 做法**：`Edit` 工具，参数 `(file_path, old_string, new_string)`，`old_string` 唯一性校验，失败时提示"加上下文"，`replace_all` 支持全量替换。

**最小实现路径**：
```java
// ToolRegistry 新增
edit_file(path, old_string, new_string, replace_all=false)
// 复用：PathGuard.resolveSafe + 5MB 限制 + diff 渲染 + LSP hook + HITL（展示局部 diff）
```

---

#### ❌ 无头一次性模式 `-p / --print`

**现状**：`runHeadlessTask` 基础设施已存在，但 `main()` 没有 `-p` 入口，无法在 CI/脚本中使用。  
**影响**：无法集成到 CI 流水线、shell 脚本、定时任务；竞品（Claude Code、Aider、Continue）都有此入口。  
**最小实现**：
```bash
java -jar paicli.jar -p "帮我写单元测试" 
java -jar paicli.jar -p -   # 从 stdin 读 prompt
echo "生成 ChangeLog" | java -jar paicli.jar -p -
```
HITL 走非交互策略（只读放行，写入类默认拒绝）。

---

#### ❌ 会话恢复 `--continue / --resume`

**现状**：`ConversationSnapshot` 已存在但只被 Lanterna TUI 使用，默认 inline 模式关终端即丢上下文。  
**影响**：长任务中途断开无法续接，用户体验倒退严重。  
**最小实现**：
- 每轮结束写 `~/.paicli/history/session_<id>.jsonl`
- `--continue` 加载最近会话
- `--resume` 列出选择

---

#### ❌ 权限规则持久化 `settings.json`

**现状**：HITL「全部放行」仅会话内有效，重启后又要逐一审批。  
**影响**：高频操作（如 `mvn test`）每次都要审批，极大降低效率，用户最终直接关掉 HITL。  
**最小实现**：
- `~/.paicli/settings.json` 持久化 allow/deny 规则
- HITL 弹窗新增「永久放行 / 永久拒绝」选项
- 格式参考：`{"allow": ["Bash(mvn test:*)", "mcp__chrome-devtools__*"], "deny": ["Bash(rm:*"]}`
- **不放宽** PathGuard/CommandGuard 硬围栏

---

### 3.2 P1：重要功能缺口（影响使用舒适度）

#### ❌ 自定义斜杠命令 `.paicli/commands/*.md`

**现状**：无。所有命令硬编码在 `CliCommandParser`。  
**Claude Code 做法**：`.claude/commands/` 目录下放 Markdown，第一行是命令名，正文是 prompt 模板，支持 `$ARGUMENTS`。  
**价值**：用户可把项目特定工作流（"运行测试并修复" / "提交前检查"）封装成命令。

---

#### ❌ 自定义 Subagent `.paicli/agents/`

**现状**：Multi-Agent 角色（规划者/执行者/检查者）硬编码在 `AgentRole.java`，用户无法定义新角色。  
**Claude Code 做法**：`.claude/agents/` 目录下放 Markdown 定义角色名称、描述、工具白名单、system prompt。  
**价值**：用户可定义"代码审查者"、"文档撰写者"等专用角色，无需修改主代码。

---

#### ❌ Hooks 系统（PreToolUse / PostToolUse）

**现状**：无外部脚本钩子，第 17 期 LSP post-edit hook 仅内置 LSP 诊断。  
**Claude Code 做法**：`settings.json` 里配置 `hooks`，PreToolUse 可阻断，PostToolUse 仅记录。  
**价值**：用户可接入 lint / formatter / 自定义校验，无需修改 PaiCLI 代码。  
**注意**：需防止 Hooks 成为绕过 PathGuard/CommandGuard 的后门，必须走审计。

---

#### ❌ TodoWrite / 任务清单可视化

**现状**：有 `DurableTaskManager` 和 `/task` 命令，但没有 Agent 自主维护的任务清单，无法展示当前进度。  
**Claude Code 做法**：Agent 主动调用 `TodoWrite` 写入任务清单，用户实时看到「正在进行中 / 已完成 / 待处理」。  
**价值**：长任务中用户清楚知道 Agent 在做什么，大幅提升可信度。

---

#### ⚠️ `/cancel` 真正中断 LLM 流

**现状**：`/cancel` 命令在 CLI 层只打印"当前没有正在运行的任务"，实际不中断 LLM 调用。  
**影响**：Agent 跑偏时用户无法及时打断，必须等当前轮结束。  
**最小修复**：`Agent.java` 增加 `cancelRequested` 原子标志，`/cancel` 写入该标志；SSE 读取循环检测到标志后关闭连接。

---

#### ⚠️ LSP 覆盖不完整

**现状**：第 17 期 LSP 诊断在 `write_file` 后触发，但缺少：
- **符号跳转**（跳到定义 / 找引用）——Claude Code 有 `go_to_definition` 工具
- **重命名**（跨文件安全重命名）
- **多语言**（现在主要覆盖 Java，Python/TypeScript 等未验证）  

---

#### ❌ 后台长进程（run_in_background）

**现状**：`execute_command` 固定 60s 超时，不支持长时间 dev server。  
**Claude Code 做法**：`Bash` 工具支持 `run_in_background=true`，返回进程 ID，可用后续命令检查状态。

---

### 3.3 P2：体验提升项（可延后）

| 缺口 | 影响 | 说明 |
|------|------|------|
| Git 原生工具（diff/log/blame） | 中 | 目前要走 `execute_command git ...`，不如内置工具干净；`git diff` 输出未格式化 |
| 多会话 / 工作区隔离 | 中 | 单进程，两个项目只能开两个终端，无原生 workspace 切换 |
| 真实 `/cancel` 响应时间 <200ms | 中 | 见上；目前最快也要等当前 HTTP chunk 收完 |
| 成本每轮展示（精确到分） | 低 | dock 已显示 token 数，但未换算成人民币/美元估算 |
| PaiCLI 自身作为 MCP Server | 低 | 当前是 MCP 客户端；成为 server 后可被 IDE 接入 |
| IDE 扩展（VS Code / JetBrains） | 低 | Claude Code 有原生 IDE 扩展，PaiCLI 当前纯 CLI |
| 桌面通知 / 响铃 | 低 | 长任务完成后系统级通知 |

---

## 四、生产级 Agent 还需要什么

上面的差距是「对标 Claude Code」视角。如果目标是**真正的生产级 Agent**，还需要额外做以下几件事。这部分与竞品无关，是工程化成熟度要求。

### 4.1 可观测性（Observability）——当前最薄弱

**现状**：有 `LlmTraceLogger` 写 reasoning，有 `AuditLog` JSONL，但缺乏：
- 每次 tool_call 的延迟/成功率统计
- LLM API 失败率监控
- 跨轮次的 token 消耗趋势

**建议**：
- 最低限：每轮写一条结构化日志 `{turn, model, input_tokens, output_tokens, latency_ms, tool_calls: [{name, duration_ms, success}]}`
- 进阶：OpenTelemetry span（trace_id 贯穿整个 ReAct 循环）
- 不需要引入 Prometheus；直接写 JSONL 文件 + `/stats` 命令读取即可保持零框架原则

---

### 4.2 重试与优雅降级

**现状**：LLM API 失败直接抛异常，Agent 循环中断，用户需手动重发。

**建议**：
- LLM 调用失败：指数退避重试 3 次（OkHttp interceptor 层）
- API Key 失效（401/403）：立即停止重试，提示用户
- Rate Limit（429）：等待 `Retry-After` 头指定时间
- 全部 provider 不可用：降级到"我当前无法连接模型，请检查网络或 API Key"

---

### 4.3 测试覆盖率

**现状**：45 个命令中只有 `/init` 有 3 个专门单元测试；其余均为"隐式"覆盖（被其他路径间接触达）。核心 `Agent.java` 无直接测试。

**生产级要求**：
- `Agent.java` 的 ReAct 循环至少有 mock LLM 下的 10 个骨干用例
- `edit_file` 上线时必须有：唯一性校验、replace_all、大文件边界、安全链路测试
- `-p` 无头模式上线时必须有：正常输出、HITL 非交互拒绝、exit code 测试
- `mvn test -Pquick` 必须全绿才能合并

---

### 4.4 配置与初始化体验

**现状**：首次使用需要手动 `cp .env.example .env`，填写 API Key，容易掉步骤。

**建议**：
- `java -jar paicli.jar` 首次运行检测到无配置时，进入交互式初始化向导
- 引导用户选择 provider → 输入 API Key → 验证连通性 → 写入 `~/.paicli/config.json`
- 这是让新用户 "0→1" 的最关键体验

---

### 4.5 错误信息质量

**现状**：部分错误只有技术栈 trace，无操作指引。

**生产级要求**：每个可预期的错误（API Key 缺失、网络超时、文件权限、MCP 启动失败）都应有：
1. 用中文说明出了什么问题
2. 给出用户可以执行的下一步操作

---

### 4.6 文档与 onboarding

**现状**：`AGENTS.md` 详细但过长（约 200 行），新用户难以快速上手。

**建议**：
- `README.md` 控制在「30 秒能看懂能运行」的密度
- 补充「5 分钟上手指南」：安装 → 配置 → 第一个任务
- 命令帮助 `/help` 按类别分组展示（而不是平铺 45 条）

---

## 五、优先级路线图

```
P0（建议本月内完成，影响日常使用）：
  1. edit_file str-replace 工具
  2. -p / --print 无头一次性模式
  3. --continue / --resume 会话恢复
  4. settings.json 权限规则持久化

P1（建议下一个月完成，提升舒适度）：
  5. /cancel 真正中断 LLM 流
  6. TodoWrite 任务清单可视化
  7. 自定义斜杠命令 .paicli/commands/
  8. 自定义 Subagent .paicli/agents/
  9. Hooks 系统 PreToolUse/PostToolUse
  10. 结构化可观测日志（每轮 latency + tool 耗时）

P2（季度内根据需求推进）：
  11. 后台长进程 run_in_background
  12. Git 原生工具（diff/log/blame）
  13. LSP 符号跳转 + 多语言
  14. LLM API 重试 + 优雅降级
  15. 首次运行向导（onboarding）
```

---

## 六、一句话总结

**PaiCLI 的 Agent 内核、工具集、MCP、记忆、安全机制已经达到 Claude Code 的 80% 能力面，且在国产模型覆盖、微信通道、审计日志、代码关系图谱上形成差异化优势。真正的差距集中在「日常使用体验」这条主路径的四个 P0 点（局部编辑、无头模式、会话恢复、权限持久化），以及工程化成熟度（可观测性、重试、测试覆盖率）。把这些补齐，PaiCLI 就可以被认为是一个真正的生产级 Agent CLI。**
