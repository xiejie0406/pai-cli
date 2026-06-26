# CLAUDE.md

本文件为 Claude Code（claude.ai/code）在此仓库中工作时提供指引。

> **首要参考文件是 `AGENTS.md`**，请在本文件之前先读它。信息优先级：代码实际行为 > `AGENTS.md` > `PAI.md` > `README.md` > 本文件。

---

## 一、沟通语言

- 日常沟通使用**中文**，直奔主题，优先说明结论、改动和验证结果。
- 技术报错、异常名、API、命令输出、库名、配置键、HTTP 状态码等**保留英文原文**，方便复制到搜索引擎。
- 出现错误时不要只翻译或概括，必须保留关键英文错误信息。
- 解释技术方案时中文为主，英文术语保留原名（如 ECharts、localStorage、setInterval、DOMContentLoaded）。
- 用户英文基础较弱，避免要求用户用英文补充需求；需要确认时用中文问一个关键问题即可。
- **所有回复、代码注释、文档内容必须使用中文。**

---

## 二、工作方式与用户偏好

- 以效率和结果为导向，不频繁确认，不把简单事项拆成多轮询问。
- 需求足够明确时直接执行；只有继续操作会带来明显风险或产生不可逆影响时才先询问。
- 中间反馈要短：正在做什么、发现了什么、下一步是什么。
- 不为了显得顺利而掩盖问题。无法完成、验证失败、环境缺失、网络失败都要真实说明。
- 不编造不存在的测试、构建结果、Git 远端、依赖版本或浏览器验证。

---

## 三、开发规范（最高优先级，必须遵守）

### 3.1 总原则

- **先理解，再动手**：接到任务后，先阅读相关代码和文档，明确需求后再开发。
- **需求不明确时主动提问**：不要猜测用户意图，有歧义直接问清楚再开始。
- **最小改动原则**：只改动任务要求的部分，不做额外"优化"或"顺手重构"。
- **改动前先读代码**：不要对没读过的代码提出修改建议或直接修改。

### 3.2 方案讨论规范

- 拿到需求后，**一次性**列出所有可选方案（含权衡），同时给出推荐项和理由，**不要逐步追问**。
- 讨论维度要完整：实现思路、改动范围（文件数）、风险点、兼容性、性能影响。
- 用户回复"执行"或"确认"后**立即开始编码**，无需再确认。
- **改动 ≤ 10 个文件**：在对话中直接给出方案，不写设计文档，直接编码。
- **改动 > 10 个文件**：先写设计文档（`docs/superpowers/specs/YYYY-MM-DD-<topic>-design.md`）并提交，用户确认后再编码。

### 3.3 技术栈

| 模块 | 技术 | 说明 |
|------|------|------|
| 主程序 | Java 17 + Maven | 交互式终端 Agent CLI |
| Runtime API | 内嵌 HTTP/SSE（Javalin） | 无头 HTTP 接口，端口 8080 |
| Demo 后端 | Spring Boot 3.2 | 示例 REST API，位于 `demo/` |
| 前端 | 纯静态 HTML/CSS/JS | 无 npm、无构建步骤 |
| 渲染层 | JLine 4 | TUI 终端交互 |
| 向量检索 | Ollama + nomic-embed-text | RAG 语义搜索（可选） |

### 3.4 测试规范

测试分三层，按场景选用：

**第一层：单元测试（`src/test/`，必须写的情况）**

| 场景 | 是否写 |
|------|--------|
| 纯逻辑类（解析、转换、策略判断） | 必须写 |
| 有外部依赖（网络、文件、进程） | 用 mock/in-memory 隔离后写 |
| 简单胶水代码 / 纯 CRUD | 不写 |
| 简单 bug 修复（已有测试覆盖场景） | 不写 |
| 纯文档 / 配置变更 | 不写 |

单元测试要求**零外部依赖**：用 in-memory transport、`cat`/`echo` 子进程、MockWebServer 等隔离，不依赖真实网络或真实进程。

**第二层：集成测试（可选，CI 默认不跑）**

用 `@EnabledIfEnvironmentVariable` 标记，只在有真实环境时手动触发。不强制写，但涉及外部系统（MCP server、LLM API）的核心路径建议保留入口。

**第三层：手测清单（涉及交互必须写）**

| 场景 | 要求 |
|------|------|
| TUI、终端渲染、交互式操作 | 必须写逐条手测步骤 |
| 每个 Day N 的验收 | 必须有"验收"一行，含具体操作和预期结果 |
| 手测结果 | 记录在 commit message 正文里 |

**不破坏现有测试**：改动涉及已有测试模块时，`mvn test` 必须全绿后才算完成。

### 3.5 编译规范

- **不主动执行** `mvn`、`java -jar` 等构建/启动命令。
- 完成改动后口头告知命令，由用户决定是否执行。
- 仅当用户**明确要求**「编译」「构建」「跑测试」「启动服务」「启动」时才执行对应命令。
- 用户明确说**「启动」**时，必须执行，且用 `cmd /k` 新开一个 CMD 窗口来运行，不在当前 shell 里阻塞。

**启动命令格式（新开 CMD 窗口）：**
```bash
# 编译
Start-Process cmd -ArgumentList '/k', 'mvn clean package -DskipTests'
# 启动主程序
Start-Process cmd -ArgumentList '/k', 'java -jar target/paicli-1.0-SNAPSHOT.jar'
# 启动 Demo 后端（在 demo/ 目录）
Start-Process cmd -ArgumentList '/k', 'mvn spring-boot:run'
```

**不主动执行的命令（用户未明确要求时禁止）：**
```bash
mvn clean / mvn package / mvn compile / mvn install
mvn test（含 -Pquick、-Pphase16-smoke、-Dtest=... 等）
java -jar target/paicli-1.0-SNAPSHOT.jar
mvn spring-boot:run（Demo 后端）
```

---

## 四、编码行为准则

### 4.1 编码前先思考

- 不妄下断言，不掩饰困惑，坦诚地权衡利弊。
- 实施前陈述假设；如有疑问提出。
- 存在多种解释时全部提出，不默默选择。
- 有更简单的方法时提出来，必要时要坚持己见。
- 不清楚就停下来，说出困惑，然后提问。

### 4.2 简单至上

- 用最少的代码解决问题，不进行任何推测。
- 没有超出要求的功能。
- 不为一次性代码进行抽象。
- 不提供未要求的"灵活性"或"可配置性"。
- 对不可能出现的情况不进行错误处理。
- 200 行能写成 50 行就重写。
- 自问"资深工程师会不会觉得这过于复杂"，是则简化。

### 4.3 手术式改动

- 只碰必须碰的东西，只收拾自己的烂摊子。
- 编辑现有代码时不"顺手"改进相邻代码、注释、格式。
- 不重构没问题的代码。
- 即使自己的做法不同，也要保持与现有风格一致。
- 发现无关死代码就指出而不是删除。
- 自己改动造成的孤立文件：删除因本次修改而不再使用的导入/变量/函数。
- 未经要求不删除已有无效代码。

### 4.4 目标驱动型执行

- 定义成功标准，循环直至验证通过。
- 多步骤任务简要说明计划：`1. [Step] → verify: [check]`
- 未经验证不要声称"已修复""已完成""测试通过"。

### 4.5 前端编码规范

- 所有文本文件使用 UTF-8 保存，尤其是中文页面。
- 修改中文乱码时，确认浏览器显示正常，并保留 `<meta charset="utf-8">`。
- 优先保持"单页面自包含"结构：CSS 和 JS 放在同一 HTML 中，除非文件明显过大。
- 不引入构建链路、框架、打包器（React、Vue、Vite、Tailwind、TypeScript），除非明确要求。
- JS 按职责分组：数据、DOM 查询、渲染函数、更新函数、事件或定时器。
- CSS 变量集中放在 `:root`；颜色、边框、阴影、间距尽量复用已有变量。
- 单 HTML 文件接近或超过约 800 行，应优先整理结构、删除重复样式，而不是继续堆叠。

---

## 五、安全红线

- 个人密码、大模型 API Key 不能硬编码。
- `.env` 等配置文件**不能提交**到仓库。
- 不引入真实业务密钥、真实用户数据或不可公开素材。
- `PathGuard` 限制文件访问在项目根内，不要绕过。

---

## 六、Git 提交规范

### 6.1 提交时机

**不主动提交，等用户明确说"提交"或"commit"后再执行。**

- 完成改动后口头告知"可以提交了"，由用户决定何时提交
- 用户说"提交"时，一次性提交本次所有相关改动，不拆分成多个小提交

### 6.2 提交消息规范

格式：`<类型>(<范围>): <描述>`（使用中文描述）

| 类型 | 含义 |
|------|------|
| `feat` | 新功能 |
| `fix` | Bug 修复 |
| `docs` | 文档变更 |
| `style` | 调整视觉样式，不改变行为 |
| `refactor` | 重构（不影响功能） |
| `test` | 测试相关 |
| `chore` | 构建/配置/规范等杂项 |

示例：
```
feat(tool): 新增 edit_file str-replace 工具
fix(hitl): 修复 TerminalHitlHandler 重复输入不拒绝的问题
docs(spec): 更新开发规范，补充 Git 提交规则
```

### 6.3 提交命令格式

```bash
git add <具体文件>           # 指定文件，禁止 git add -A 或 git add .
git commit -m "类型(范围): 描述"
```

**禁止：**
- `git add -A` 或 `git add .`（可能误提交 `.env`、`target/` 等）
- `--amend`（除非用户明确要求）
- `--no-verify`（跳过 hooks）
- 强制推送 main/master

### 6.4 不提交的内容

- `.env` 及任何含真实 API Key 的文件
- `target/` 目录下的构建产物
- 临时文件、IDE 配置文件（`.idea/`、`*.iml` 等）

---

## 七、文档编写规范

### 7.1 何时写设计文档

| 条件 | 是否写设计文档 |
|------|--------------|
| 改动文件 **≤ 10 个** | 不写，直接开发 |
| 改动文件 **> 10 个** | 写设计文档 |
| 用户明确要求写文档 | 写 |
| 简单 bug 修复 | 不写 |
| 跨模块重构 / 新增子系统 | 写 |

### 7.2 文档位置

| 文档类型 | 位置 |
|----------|------|
| 开发任务说明书（phase 文档） | `docs/phase-NN-<主题>.md` |
| 设计文档（大型功能） | `docs/superpowers/specs/YYYY-MM-DD-<主题>.md` |
| 实现计划 | `docs/superpowers/plans/YYYY-MM-DD-<功能>.md` |
| 用户手册 / 命令说明 | `AGENTS.md` 或 `README.md` |

### 7.3 开发任务说明书（Phase 文档）格式规范

**所有 `docs/phase-NN-*.md` 文档必须遵循以下格式，这是本项目的标准开发文档模板。**

---

**文档结构模板：**

```markdown
# 第 NN 期开发任务：<标题>

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. 仓库根的 `AGENTS.md`（仓库规则、文档联动硬规则）
> 2. 上一期文档（确认前置依赖已完成）
> 3. 本期涉及的核心源文件（列出 2-4 个最相关的类）
>
> **执行原则**：
> - 严格按 Day 1 → Day N 顺序推进，每日全绿才进入下一日
> - 范围严格守住「明确不做」清单，越界请求回到上游确认
> - 提交按 AGENTS.md 的硬规则联动文档；commit 前不要擅自 push
> - 改动行为时同步更新 `AGENTS.md` / `README.md` / `ROADMAP.md`

---

## 1. 目标与产出物

<一句话说明本期核心目标>

最终交付：
- <具体可验收的交付物，逐条列出>
- ...

**明确不做**（拆给后续期次或永远不做）：
- <范围边界，明确排除项>
- ...

---

## 2. 关键技术决策

### 2.1 <决策点名称>

**为什么选 <方案 A>**：
- <理由 1>
- <理由 2>

**备选方案及放弃原因：**
| 方案 | 放弃原因 |
|------|---------|
| 方案 B | ... |
| 方案 C | ... |

---

## 3. 模块拆分

<目录树 + 每个文件/类的单行职责说明>

```
src/main/java/com/paicli/<包名>/
├── Foo.java        职责说明
├── Bar.java        职责说明
└── sub/
    └── Baz.java    职责说明
```

---

## 4. 实现步骤

### Day 1：<阶段名称>

**目标**：<本日要达成的具体状态>

1. <步骤 1>
2. <步骤 2>
3. ...

**验收**：`<验证命令或操作>` → 预期结果

---

### Day 2：<阶段名称>

...（同上结构）

---

## 5. 测试方案

### 5.1 单元测试

<列出需要新增/追加的测试类，格式：`XxxTest`：≥ N 个用例，覆盖 <场景描述>>

### 5.2 手测清单

<逐条列出操作步骤 + 预期结果，所有涉及 TUI / 终端交互 / 外部进程的场景必须在此列出>

1. <操作> → 预期：<结果>
2. ...

**完成标准**：`mvn test` 全绿 + 手测清单逐条通过，结果记录在 commit message 正文。

---

## 6. 文档联动

本期完成后必须同步更新：
- [ ] `AGENTS.md`：<具体要更新的章节/内容>
- [ ] `README.md`：<具体要更新的章节/内容>
- [ ] `ROADMAP.md`：标记第 NN 期为已完成
- [ ] `.env.example`：<如有新配置项>
```

---

**写文档的核心原则：**
- 只写**有决策价值的内容**：为什么这样设计、模块间接口约定、不显而易见的约束。
- 不写：代码已能表达的实现细节、罗列文件名/类名（读代码就能知道）、空泛的架构概述。
- 每个 Day 必须有**可执行的验收标准**，不能是"功能正常"这类模糊描述。
- 「明确不做」清单必须写，防止范围蔓延。

---

## 八、构建与测试命令参考（仅供用户执行）

```bash
cp .env.example .env          # 首次初始化，至少填写一个 API Key
mvn clean package             # 构建 target/paicli-1.0-SNAPSHOT.jar（默认跳过测试）
java -jar target/paicli-1.0-SNAPSHOT.jar

# 测试 profile
mvn test -Pquick                                    # 常规回归
mvn test -Pphase16-smoke                            # TUI / 终端相关测试
mvn test -Dtest=XxxTest -DskipTests=false           # 针对单个测试类
mvn test -DskipTests=false                          # 全量回归
```

按模块运行测试：

| 模块 | 命令 |
|------|------|
| 代码搜索工具 | `mvn test -Dtest=ToolRegistryTest,CodeSearchGoldenSetTest,ApprovalPolicyTest` |
| 命令解析 | `mvn test -Dtest=CliCommandParserTest,PlanReviewInputParserTest,MainInputNormalizationTest` |
| DAG / Plan | `mvn test -Dtest=ExecutionPlanTest` |
| Multi-Agent | `mvn test -Dtest=AgentRoleTest,AgentMessageTest,AgentOrchestratorTest` |
| RAG | `mvn test -Dtest=CodeChunkerTest,CodeAnalyzerTest,VectorStoreTest,CodeIndexTest` |

本地启动参考：

| 模块 | 启动方式 |
|------|---------|
| PaiCLI 主程序 | IDEA 运行 `Main.java`，或 `java -jar target/paicli-1.0-SNAPSHOT.jar` |
| Demo 后端 | IDEA 运行 `demo/` 模块，或 `mvn spring-boot:run`（在 `demo/` 目录） |
| 前端静态页 | `python -m http.server 3000`（在 `docs/website/` 目录） |

---

## 九、架构概览

**三条执行路径**，共享 `ToolRegistry`、`MemoryManager`、`SnapshotService`：

| 路径 | 入口类 | 触发方式 |
|------|--------|---------|
| ReAct（默认） | `Agent.java` | 普通输入 |
| Plan-and-Execute | `PlanExecuteAgent.java` | `/plan` |
| Multi-Agent | `AgentOrchestrator.java` | `/team` |

**11 个内置工具：** `read_file`、`write_file`、`list_dir`、`glob_files`、`grep_code`、`execute_command`、`create_project`、`search_code`、`web_search`、`web_fetch`、`revert_turn`

**动态 MCP 工具**命名格式为 `mcp__{server}__{tool}`。配置合并用户级 `~/.paicli/mcp.json` 与项目级 `.paicli/mcp.json`；支持 `${VAR}` 展开（环境变量 / 系统属性 / `.env`）。

**代码搜索策略：** `glob_files` 找候选文件 → `grep_code` 精确定位符号（优先用 `ripgrep`，不可用时回退 Java 扫描）→ `read_file` 按需读取具体行段。`search_code` 是 RAG 语义辅助，仅在关键词搜索无果或检索范围模糊时使用。

---

## 十、关键源码位置

```
src/main/java/com/paicli/
├── agent/     Agent.java, PlanExecuteAgent.java, SubAgent.java, AgentOrchestrator.java
├── cli/       Main.java, CliCommandParser.java, PlanReviewInputParser.java
├── llm/       *Client.java, LlmClientFactory.java  (GLM/DeepSeek/Step/Kimi/FreeLlmApi/Xfyun)
├── tool/      ToolRegistry.java
├── mcp/       McpClient.java, McpServerManager.java
├── memory/    MemoryManager.java, LongTermMemory.java, ConversationHistoryCompactor.java
├── hitl/      HitlToolRegistry.java, ApprovalPolicy.java
├── policy/    PathGuard.java, CommandGuard.java
├── render/    Renderer.java, InlineRenderer.java, RendererFactory.java
├── rag/       CodeIndex.java, CodeRetriever.java, VectorStore.java
├── prompt/    PromptAssembler.java, PromptRepository.java
├── plan/      Planner.java, ExecutionPlan.java
└── snapshot/  SideGitManager.java, SnapshotService.java
```

按任务导航：

| 任务 | 先看 |
|------|------|
| CLI 命令 | `Main.java` + `CliCommandParser.java` |
| 规划 / DAG | `PlanExecuteAgent.java` + `Planner.java` + `ExecutionPlan.java` |
| 工具调用 | `ToolRegistry.java` + `Agent.java` |
| 模型 / API | `llm/*Client.java` + `LlmClientFactory.java` |
| MCP | `McpServerManager.java` + `McpClient.java` |
| TUI / 渲染 | `render/Renderer.java` + `RendererFactory.java` |

---

## 十一、改动联动规则

修改某处时需同步更新：

| 改动类型 | 需同步更新 |
|----------|-----------|
| CLI 命令入口 | `Main.java` + `CliCommandParser.java` + 测试 + `README.md` + `AGENTS.md` |
| 工具集 | `ToolRegistry.java` + agent/plan 提示词模板 + 文档 |
| 模型 / provider | 对应 `*Client.java` + `LlmClientFactory.java` + `.env.example` + 文档 |
| HITL / 策略 | `policy/` + `ToolRegistry` + `HitlToolRegistry` + 提示词 + `.env.example` + 文档 + 测试 |
| MCP | `mcp/` + `ToolRegistry` + HITL + `AuditLog` + 提示词 + 文档 + 测试 |
| 行为变更 | 同步 `AGENTS.md` / `README.md` / `ROADMAP.md` |

---

## 十二、Agent 行为约束

- **不主动编译 / 构建 / 测试**（`mvn clean package`、`mvn test`、启动 jar 等）。完成代码或文档改动后口头给出命令，等用户决定是否执行。
- **长期记忆**只通过 `/save` 或用户明确要求保存，不自动提取事实。
- **HITL 拦截顺序：** `HitlToolRegistry` → `ToolRegistry` → `PathGuard`/`CommandGuard`。用户无法批准策略拒绝的请求；`PathGuard` 强制所有文件操作限定在项目根内。
- **并行工具：** 三条路径均走 `executeTools()`，不手写 for-loop。默认最多 4 个并发，结果保持原始顺序。
- 未识别的 `/xxx` 命令在 CLI 层直接报"未知命令"，不回退给 Agent。

---

## 十三、Provider 特殊说明

- **DeepSeek V4 / Kimi thinking：** assistant tool-call 消息中的 `reasoning_content` 必须随下一轮请求历史一并带回。
- **DeepSeek SSE：** 强制 HTTP/1.1，避免部分网关下 HTTP/2 长流被重置（`INTERNAL_ERROR`）。
- **讯飞星辰 MaaS（`xfyun`）：** Base URL 为 `https://maas-api.cn-huabei-1.xf-yun.com/v2`；`model` 必须使用服务管控页的 `modelId`，不能用公开模型名。微调模型需 `/config provider xfyun --lora-id <resourceId>`。
- **StepSearch MCP：** 设置 `STEP_API_KEY` 后自动启用；当模型为 `step-3.7-flash*` 时，`web_search`/`web_fetch` 优先经此路由。

---

## 十四、不提交到仓库

`.env`、真实 API Key、`target/` 构建产物、`.idea/`、`*.iml` 等 IDE 配置文件。
