# PaiCLI 工程开发手册

> 兼容入口（2026-07-19）：本文正文完整保留，未删除、未移动。前后端、Agent、Runtime 和集成实现的项目级规则正在统一收口到 `../specs/development-spec.md`（`Draft`）；本文暂作历史细节参考，冲突或授权问题按根 `AGENTS.md` 和新质量规范处理。

本文件是 PaiCLI 的工程开发手册，用于补充 `AGENTS.md` 中的项目级 AI 协作规则。

本手册只吸收通用工程规范：最小改动、分层职责、接口设计、RAG、SSE、TUI、MCP、安全、测试、文档维护和交付检查。外部项目模板中的业务名称、前端框架、数据库表设计和产品模块不适用于 PaiCLI，已剔除。

项目级优先级、当前进度、安全红线和命令入口以根目录 `AGENTS.md` 为准。若本文件与当前代码实际行为冲突，以当前代码为准，并在必要时同步修正文档。

## 1. 文件定位

### 1.1 适用范围

本文件适用于以下任务：

- 新增或修改 CLI 命令、无头入口、Runtime API。
- 新增或修改内置工具、MCP 工具桥接、HITL 审批策略。
- 修改 Agent / Plan / Multi-Agent 执行链路。
- 修改 Memory、RAG、代码检索、上下文压缩、prompt 分层。
- 修改 JLine inline TUI、renderer、输入补全、高亮、底部状态栏。
- 修改浏览器会话、图片输入、微信 iLink 通道。
- 调整错误处理、审计、安全校验、配置加载。
- 编写或调整测试、Mock、手测清单、开发文档。

### 1.2 与其他文档的关系

优先级：

```text
用户当前最新明确要求
  -> 当前代码实际行为
  -> AGENTS.md
  -> PAI.md
  -> README.md
  -> ROADMAP.md
  -> 本文件
  -> 历史资料和归档文档
```

本文件不重复维护项目定位、已交付期次、常用命令和安全红线，这些统一以 `AGENTS.md` 为准。

项目级规范统一从 `docs/specs/README.md` 路由：角色与交接见 `agent-governance.md`，产品见 `product-spec.md`，功能规格见 `feature-spec.md`，设计见 `architecture-spec.md`，实现见 `development-spec.md`，质量交付见 `quality-delivery-spec.md`。本手册正文作为兼容细节保留。

## 2. 总体开发原则

### 2.1 最小必要改动

默认优先做最小必要改动。

应该：

- 先理解现有代码。
- 保持现有目录和代码风格。
- 优先修复当前问题。
- 只抽象真实复用的逻辑。
- 只修改和任务强相关的文件。

不应该：

- 为了“更优雅”大范围重构。
- 为了统一风格修改无关文件。
- 主动升级依赖版本。
- 主动替换技术栈。
- 主动调整目录结构。
- 把实验性 Demo 或历史路线图内容误当成当前主线。

### 2.2 实现优先级

实现时优先考虑：

```text
正确性
  -> 安全性
  -> 可维护性
  -> 可读性
  -> 性能
  -> 抽象程度
```

不要为了抽象牺牲清晰度。

### 2.3 不猜测原则

遇到不确定信息时：

- 命令行为不确定：查看 `Main.java`、`CliCommandParser.java` 和对应测试。
- 工具行为不确定：查看 `ToolRegistry.java`、`HitlToolRegistry.java`、`ApprovalPolicy.java`。
- 模型接口不确定：查看对应 `llm/*Client.java` 和 `LlmClientFactory.java`。
- MCP 行为不确定：查看 `mcp/` 包和 `.paicli/mcp.json` 约定。
- RAG 行为不确定：查看 `rag/` 包和 `search_code` 工具实现。
- TUI 行为不确定：查看 `render/`、`cli/`、JLine 相关类和手测文档。
- 历史文档与现状冲突：以当前代码和 `AGENTS.md` 为准。

完成只读核查后仍存在会影响目标、范围、验收、数据/权限、安全、外部副作用或技术取舍的歧义时，必须停止修改，向用户一次性列出已知事实、待确认问题、选项影响和推荐项；得到确认后再进入设计或编码。执行过程中发现新的关键歧义，按同一规则暂停并重新确认。

禁止编造：

- 不存在的命令。
- 不存在的工具。
- 不存在的配置项。
- 不存在的测试结果。
- 不存在的构建结果。
- 不存在的浏览器验收结果。
- 不存在的 provider 能力。

## 3. Java 后端与 CLI 开发规范

### 3.0 模块边界

- `agent`：ReAct、Plan、多 Agent、prompt 与工具编排；不直接承担持久化或外部系统副作用。
- `runtime`：Runtime API、任务与 SSE 边界；不绕过 Agent、ToolRegistry、HITL 或策略层。
- `frontend`：`frontend/` React + TypeScript + Vite 控制台，只经 Runtime API 调用后端；不直接使用 provider 密钥或本地文件能力。
- `integration`：MCP、浏览器、飞书、微信及未来外部适配器，必须隔离 SDK/transport、提供 mock/fake 与幂等、审计、失败恢复边界。
- `test`：单元、集成与手测证据；外部依赖使用 mock/in-memory 作为自动化基线。

跨越两个及以上模块，或改变数据/API/状态/外部副作用时，开发前需链接相应架构设计与契约；不要只在实现中隐含接口约定。

### 3.1 包结构

PaiCLI 主代码位于：

```text
src/main/java/com/paicli/
```

新增代码优先放入已有职责包：

```text
agent/       Agent 执行链路
cli/         命令解析、启动入口、JLine 交互
tool/        内置工具和工具注册
hitl/        人工审批
policy/      路径、命令、安全策略和审计
mcp/         MCP 客户端、server 管理、transport、resources
llm/         模型 provider
rag/         代码索引、检索、向量存储
render/      Renderer、inline/plain 渲染
runtime/     Runtime API 和后台任务
wechat/      微信 iLink 通道
```

除非新增子系统职责明确，不要新建顶层包。

### 3.2 分层职责

#### CLI 层

负责：

- 解析用户命令。
- 初始化依赖。
- 连接 Renderer、Agent、ToolRegistry、MCP、Skill、Task、Wechat。
- 展示命令结果和状态。

不负责：

- 复杂业务逻辑。
- 直接实现工具副作用。
- 拼接大段 prompt。
- 绕过 HITL、PathGuard、CommandGuard。

#### Agent 层

负责：

- ReAct / Plan / Multi-Agent 执行流程。
- 管理对话历史、工具结果、上下文注入。
- 调用 LLM 和工具。

不负责：

- 直接读写任意路径。
- 直接启动外部 MCP server。
- 绕过 ToolRegistry 执行工具。

#### Tool 层

负责：

- 注册工具 schema。
- 执行工具逻辑。
- 统一处理输出截断、审计、安全钩子。

不负责：

- 让模型决定绕过策略。
- 在工具中写交互式 UI。
- 把危险操作藏在只读工具里。

#### Policy / HITL 层

负责：

- 在危险操作前拦截。
- 做路径围栏、命令快速拒绝、审计。
- 处理交互式和非交互式场景。

不负责：

- 替代真正的容器或 VM 沙箱。
- 放宽 PathGuard / CommandGuard 的硬边界。

### 3.3 命名规范

- 类名表达职责，避免 `Manager2`、`HelperNew`、`UtilsEx` 这类临时命名。
- CLI 命令类型统一维护在 `CliCommandParser.CommandType`。
- 工具名使用 snake_case，例如 `read_file`、`edit_file`、`web_search`。
- MCP 动态工具保持 `mcp__{server}__{tool}` 命名。
- 配置环境变量使用 `PAICLI_` 前缀，provider 专属配置沿用已有命名。

### 3.4 接口与命令设计原则

新增命令时必须考虑：

- 是否真需要斜杠命令，还是普通 Agent 输入即可。
- 是否需要 `Main.java` + `CliCommandParser.java` 联动。
- 是否需要补全、高亮、帮助文案。
- 是否需要测试和 README / AGENTS 更新。
- 未识别命令不能回退给 Agent。

新增 Runtime API 时必须考虑：

- 仅监听 localhost 或明确说明暴露边界。
- API Key 校验。
- SSE 事件可重放或至少可诊断。
- 错误返回可读，不暴露密钥、路径和内部 prompt。

### 3.5 前端 React/Vite 实施约定

`frontend/` 是当前唯一 Web 控制台，实际技术栈为 React 18、TypeScript、Vite、TanStack Query 和 Zustand。前端规范归并在本手册，不另建 `frontend-guide.md`：

- `src/components/` 只负责可复用展示和交互；Runtime API 请求集中在 `src/api/`，SSE/事件订阅集中在 `src/hooks/`，跨组件 UI 状态放 `src/store/`，协议类型放 `src/types/`。
- 浏览器只通过 Runtime API 访问 Agent，不持有 LLM provider key，不直接读写本地文件，不绕过后端认证、PathGuard、HITL 或审计。
- API 类型、事件类型和状态转换优先显式建模；未知事件必须保留可诊断信息，不得因新增 event type 让页面崩溃。
- 连接中、运行中、空态、失败、取消和重连都要有可观察反馈；请求失败后必须恢复可操作状态，不能永久禁用输入或 loading。
- CSS 和组件样式沿用现有 `frontend/src/styles.css` 与目录约定；新增页面要考虑窄屏、键盘焦点、表单标签、对比度和错误信息可读性。
- 当前前端没有独立自动化测试 runner，最低验证是 `npm run typecheck`、`npm run build` 和 `docs/04-testing/frontend-react-mvp-manual-test.md` 的逐条手测；不得声称存在未配置的 Vitest/Jest/Playwright 覆盖。

### 3.6 Demo 后端边界

`demo/` 是独立的 Spring Boot 示例，仅用于 REST/Agent 工具演示；它不是 PaiCLI 主业务后端，也不能替代 `src/main/java/com/paicli/runtime/` 的 Runtime API 契约。修改 demo 时保持其独立 Maven 配置和 smoke test，不把 demo 的接口或依赖反向写入主产品规范。

## 4. 工具开发规范

### 4.1 工具注册

新增内置工具必须：

- 在 `ToolRegistry` 注册 schema。
- 明确只读或有副作用。
- 有副作用时纳入 `ApprovalPolicy` 和审计。
- 路径相关工具必须走 `PathGuard.resolveSafe`。
- 命令相关工具必须走 `CommandGuard` 和超时限制。
- 更新 Agent / Plan / SubAgent prompt 或工具说明。
- 更新 `AGENTS.md`、`README.md`，必要时更新 `ROADMAP.md`。

### 4.2 文件编辑工具

- 修改已存在文件优先使用 `edit_file`。
- 新建文件或整体重写才使用 `write_file`。
- 大文件改动避免整文件覆盖。
- `old_string` 不唯一时应扩大上下文，而不是盲目替换。
- 文件写入后应保留 LSP post-edit hook 和 diff 渲染链路。

### 4.3 命令执行工具

`execute_command` 必须遵守：

- 默认 60 秒超时。
- 输出截断。
- 危险命令快速拒绝。
- 高危操作走 HITL。
- 不主动跑构建、测试、启动，除非用户明确要求。

### 4.4 非交互式工具策略

无头模式、微信通道、后台任务等非交互场景不能弹审批面板，必须使用明确策略：

- 只读工具默认允许。
- 写文件类工具仍受 PathGuard 限制。
- Shell、MCP、浏览器会话切换等高风险能力默认拒绝或必须命中白名单。
- 策略拒绝不能让用户通过普通审批绕过。

## 5. RAG 与代码检索规范

### 5.1 检索优先级

精确定位代码时：

```text
glob_files
  -> grep_code
  -> read_file
```

自然语言模糊检索时使用 `search_code` 作为辅助。

### 5.2 RAG 入库与索引

涉及 `CodeIndex`、`VectorStore`、`CodeRetriever` 时必须注意：

- 索引失败不能破坏主流程。
- 单文件解析失败应可跳过并记录。
- Embedding provider 配置缺失时要有可读提示。
- 代码分块和关系图谱变更要补测试。
- 不把 RAG 当作精确代码定位的唯一来源。

### 5.3 回答规则

当回答来自检索结果时：

- 明确区分“代码中已确认”和“基于文档推断”。
- 不编造不存在的类、方法、配置。
- 对不确定内容回到 `grep_code` / `read_file` 核对。

## 6. Runtime API 与 SSE 规范

### 6.1 Runtime API

Runtime API 修改必须考虑：

- 线程、turn、event 的持久化边界。
- API Key 校验失败的返回。
- SSE 断开、客户端重连、任务取消。
- 后台任务恢复时的状态修正。
- 不暴露完整 system prompt、API Key、内部路径。

### 6.2 SSE 事件

SSE 事件应保持稳定、可解析、可扩展。推荐至少区分：

```text
message
tool_call
error
done
```

可选：

```text
thinking
usage
metadata
```

流式过程中发生错误时，应发送可读 `error`，并确保客户端不会永久停留在 loading 状态。

## 7. TUI 与前端式交互规范

### 7.1 inline TUI

修改 inline TUI 时必须遵守：

- 交互期输出优先走 `Renderer.stream()`。
- 输入行正在读取时，完整行输出优先用 `LineReader#printAbove`。
- 不在主交互路径新增裸 `System.out.println`。
- live thinking 区只能清理自己打印的行，不能覆盖 transcript。
- 表格要按终端宽度分配列宽，长内容在单元格内部换行。
- 底部 dock 的 ctx 与 in/out/cache 不要混用。

### 7.2 交互状态

必须处理：

- idle
- thinking
- tool running
- compacting
- plan review
- HITL prompt
- MCP starting
- task running
- error

不要让 UI 永久停留在运行态。

### 7.3 手测要求

涉及以下内容必须写手测清单：

- JLine 输入、补全、高亮。
- Plan Review raw mode。
- HITL 单字符审批。
- 底部状态栏。
- 微信通道扫码和消息循环。
- 浏览器 shared / isolated 切换。

## 8. MCP 开发规范

### 8.1 MCP 配置

MCP 配置合并规则以 `AGENTS.md` 为准：

- 用户级 `~/.paicli/mcp.json`。
- 项目级 `.paicli/mcp.json`。
- 项目级按 server 名覆盖用户级。
- `${VAR}` 支持环境变量、系统属性、项目 `.env`、用户 `~/.env`。

### 8.2 MCP 工具安全

- 所有 MCP 工具默认进入 HITL 和审计。
- Browser MCP 改写型工具在敏感页面必须单步审批。
- shared 浏览器模式不得误关用户已有 tab。
- 不主动 health ping 可能按量计费的 server。
- 已知 URL 优先 `web_fetch`，SPA/防爬墙再 fallback 到浏览器 MCP。

## 9. 权限与安全规范

### 9.1 文件安全

文件类操作必须校验：

- 是否在项目根内。
- 是否路径穿越。
- 是否符号链接逃逸。
- 是否超过大小限制。
- 是否会覆盖现有内容。

禁止直接信任模型给出的路径。

### 9.2 AI 安全

AI 输入输出必须注意：

- 用户输入长度限制。
- Prompt 注入风险。
- 不暴露 system prompt、密钥和配置。
- 不允许 AI 直接执行危险操作。
- 高风险工具默认审批或拒绝。
- AI 输出涉及真实副作用时，需要用户确认或命中非交互策略白名单。

### 9.3 审计

以下操作必须考虑审计：

- 文件写入或编辑。
- Shell 命令。
- 项目创建。
- Side-Git 回滚。
- MCP 动态工具。
- 浏览器敏感页面改写。
- 微信通道非交互执行。

## 10. 测试与验证规范

### 10.1 单元测试

适合写单元测试：

- 命令解析。
- 参数解析。
- 策略判断。
- 权限规则匹配。
- RAG 分块和检索排序。
- MCP schema 清洗。
- PathGuard / CommandGuard。
- SessionStore / PermissionStore。

### 10.2 集成测试

涉及外部系统时，用条件测试或 mock：

- MCP server。
- LLM API。
- 浏览器进程。
- 网络搜索。
- 微信 iLink。

没有真实环境时，不要声称已通过端到端验证。

### 10.3 验证命令

常用验证命令以 `AGENTS.md` 的“验证路径”为准。用户未明确要求时，Agent 不主动执行，只在最终说明建议命令。

### 10.4 测试数据

测试数据不能包含：

- 真实 API Key。
- 真实用户隐私。
- 真实生产数据。
- 不可公开的企业敏感信息。
- 可复用的登录态 token。

样例数据进入公共仓库前必须记录来源类型（合成、公开许可或已脱敏）、脱敏方法、允许用途和禁止用途。`sample-data/` 不得被描述为生产事实或已实现业务能力的证明。

## 10.5 实施期最低证据

- 代码变更关联需求/Phase、设计/契约和提交或差异链接。
- 纯逻辑、解析、状态转换、策略或计算变更提供单元测试；外部集成提供 mock/fake 自动化入口；交互界面提供逐条手测记录。
- 失败、降级、审批拒绝和恢复路径与正常路径同等需要证据。
- 未经用户明确要求，不主动执行构建、测试、启动或发布；在验收记录中标明未执行原因与待执行命令，不能把“未执行”写成“通过”。

## 11. 文档维护规范

### 11.1 文档分层建议

长期建议按以下层次维护：

```text
AGENTS.md                 项目级 AI 协作总入口
PAI.md                    项目级长期稳定记忆
README.md                 用户安装、使用、能力说明
ROADMAP.md                期次状态表与后续规划
docs/00-product/          产品流程、调研、PRD、原型和路线
docs/01-design/           架构、契约、设计图和交互约束
docs/02-specs/            功能规格、实施与验收模板
docs/03-development/      工程开发规范
docs/04-testing/          测试策略、质量门禁和交付证据
docs/05-phases/           各期开发任务书与阶段教程
docs/research/            调研证据与研究档案
docs/superpowers/         具体设计记录和实施计划
docs/analysis/            差距分析、命令审查、竞品对标
docs/reference/           深入实现参考
```

不要求一次性移动所有历史文档；先通过索引和状态说明降低混乱。

### 11.2 文档更新时机

以下情况需要考虑更新文档：

- 新增核心模块。
- 调整 CLI 命令。
- 调整工具集。
- 调整 provider。
- 调整 RAG 流程。
- 调整 MCP 行为。
- 调整 Runtime API / SSE 协议。
- 调整权限、安全、审计模型。
- 改变开发命令或验证方式。
- 发现文档与代码明显不一致。

### 11.3 文档写作要求

文档应写：

- 设计原因。
- 行为边界。
- 接口约定。
- 状态流转。
- 异常处理。
- 不做什么。
- 验证方式。

文档不应堆砌：

- 代码已经能表达的细节。
- 无决策价值的背景。
- 过期路线图当成已交付能力。
- 与 PaiCLI 当前主线无关的外部项目内容。

## 12. 开发完成 Checklist

完成任务后，至少自查：

```text
[ ] 是否只修改了必要文件？
[ ] 是否误动了用户已有改动？
[ ] 是否符合 PaiCLI 当前主线？
[ ] 是否保持现有代码风格？
[ ] 是否补齐必要参数校验？
[ ] 是否考虑权限边界？
[ ] 是否考虑错误状态？
[ ] 是否需要更新 prompt / skill / docs？
[ ] 是否需要更新 AGENTS.md / README.md / ROADMAP.md？
[ ] 是否需要运行编译、测试或构建？
[ ] 是否明确说明未验证原因？
[ ] 是否没有引入真实密钥？
[ ] 是否没有提交构建产物和缓存文件？
```

涉及 RAG 时额外检查：

```text
[ ] 是否优先使用实时 grep/read 做精确定位？
[ ] 是否处理索引缺失或 embedding 配置缺失？
[ ] 是否避免编造不存在的代码符号？
[ ] 是否保留必要来源信息？
```

涉及 SSE / Runtime API 时额外检查：

```text
[ ] 是否有 message 或等价增量事件？
[ ] 是否有 error 事件？
[ ] 是否有 done 事件？
[ ] 客户端是否能结束 loading？
[ ] 网络异常是否有提示？
```

涉及文件操作时额外检查：

```text
[ ] 是否限制文件大小？
[ ] 是否走 PathGuard？
[ ] 是否防止路径穿越？
[ ] 是否避免整文件误覆盖？
[ ] 是否保留审计和 LSP hook？
```

## 13. 常见反模式

### 13.1 Java / CLI 反模式

避免：

- `Main.java` 继续无限膨胀但不抽取清晰 handler。
- 命令入口只改 `Main.java`，忘记 `CliCommandParser`、补全、测试和文档。
- Controller/handler 式代码里塞复杂业务逻辑。
- 工具返回不可解析的大段噪音。
- 异常统一吞掉，只返回“系统错误”。
- 日志没有工具名、turn、任务 ID，无法排查。

### 13.2 TUI 反模式

避免：

- 交互期裸写 stdout。
- 用全屏清理覆盖 transcript。
- 状态栏和正文区互相抢光标。
- loading / thinking 永不结束。
- Markdown 表格靠终端自动折行。
- HITL 和 Plan Review raw mode 互相干扰。

### 13.3 AI 协作反模式

避免：

- 不看文件直接改。
- 不看错误直接猜。
- 未经要求大重构。
- 编造测试通过。
- 编造浏览器验收。
- 改完不说明风险。
- 发现密钥还继续扩散。
- 把历史路线图当成当前已交付能力。

## 14. 推荐开发顺序

推进复杂任务时建议：

```text
1. 读 AGENTS.md 和相关 phase / reference 文档
2. 读当前代码实际实现
3. 列出最小改动范围
4. 修改核心逻辑
5. 补必要测试或手测清单
6. 更新联动文档
7. 总结验证、风险和后续建议
```

补充执行门禁：在上述步骤前，先区分已确认事实、暂定假设、风险和待确认问题；有关键歧义时先询问并等待确认，再列出最小改动范围、设计和验证方式。执行中发现新的关键歧义时暂停并重新确认。

每一步都应保证当前功能可验证，不要一次性堆太多不可验证改动。

## 15. 给 AI 编程助手的执行提醒

开始任务前：

```text
先读 AGENTS.md
再读本文件
再读任务相关 phase / analysis / reference 文档
最后读相关代码
```

执行任务时：

```text
先定位
再修改
再验证
再总结
```

汇报时：

```text
说明改了什么
说明为什么这样改
说明怎么验证
说明还有什么风险
```

不要：

```text
不要猜
不要编造
不要乱重构
不要忽略安全边界
不要把没验证说成已验证
不要把外部项目模板内容照搬进 PaiCLI
```
