# PaiCLI 高保真原型图设计文档

本文用于交给 AI 原型设计工具、UI 设计师或前端实现者，目标是基于 PaiCLI 当前功能设计一套高保真产品原型图。

## 1. 产品定位

PaiCLI 是一个面向开发者和工程团队的 Java Agent CLI 产品，对标 Claude Code，核心价值是让 AI 在本地代码仓库中完成代码理解、文件修改、命令执行、规划拆解、多 Agent 协作、联网检索、浏览器控制、MCP 扩展、安全审批、记忆管理和远程微信通道协作。

原型不应做成营销官网，而应做成真实可用的“AI 开发工作台”。第一屏就要呈现用户正在和 PaiCLI 协作完成工程任务的状态。

## 2. 目标用户

- 个人开发者：希望用 AI 阅读项目、修改代码、生成文档、定位问题。
- 工程团队：希望用统一规则、统一工具、统一审批机制管理 AI 协作。
- 高级用户：需要 MCP、Skill、RAG、Runtime API、微信远程通道等扩展能力。
- 运维或技术负责人：关注安全边界、命令审批、审计日志、任务可追踪性。

## 3. 核心功能清单

### 3.1 Agent 执行能力

- ReAct 默认执行模式：边思考、边调用工具、边产出结果。
- Plan-and-Execute 模式：通过 `/plan` 生成任务计划，用户审阅后执行。
- Multi-Agent 模式：通过 `/team` 分配多个子 Agent 协作。
- 并行工具执行：支持多个工具并发调用，结果保持顺序。
- 上下文压缩：支持自动压缩与 `/compact` 手动压缩。
- 会话取消：支持 `/cancel` 中止当前任务。

### 3.2 文件与代码工具

- `read_file`：读取文件。
- `write_file`：写入新文件或整体覆盖文件。
- `edit_file`：对已有文件做局部修改。
- `list_dir`：查看目录。
- `glob_files`：按通配符查找文件。
- `grep_code`：精确搜索符号、字符串和代码片段。
- `search_code`：RAG 语义检索。
- `execute_command`：执行命令。
- `create_project`：创建项目。
- `revert_turn`：回滚上一轮产生的改动。

### 3.3 代码库理解与 RAG

- `/index`：建立代码索引。
- `/search`：语义搜索代码。
- `/graph`：查看代码关系。
- 支持 AST 分析、代码分块、向量检索、SQLite 索引存储。
- 适合模糊需求、跨模块定位、巨型项目检索。

### 3.4 记忆与上下文

- `PAI.md`：团队共享项目记忆。
- `/save`：保存长期记忆。
- `/memory list/search/delete/clear`：管理长期记忆。
- short-term memory：当前会话内的短期工作记忆。
- conversation history compaction：防止上下文窗口超限。
- `--continue` / `--resume`：恢复历史会话。
- `/export`：导出当前会话为 Markdown。
- `/init`：初始化项目级记忆文件。

### 3.5 多模型与 Provider

- 支持 GLM、DeepSeek、StepFun、Kimi、FreeLLMAPI、讯飞星辰 MaaS、MiniMax。
- 支持 `/model` 切换模型。
- 支持流式输出、工具调用、provider 级差异处理。
- 支持 DeepSeek reasoning、Kimi thinking、MiniMax 长上下文等能力。

### 3.6 Web 与浏览器能力

- `web_search`：联网搜索。
- `web_fetch`：抓取指定 URL。
- Chrome DevTools MCP：浏览器页面读取、标签页管理、调试辅助。
- `/browser connect/status/tabs/disconnect`：管理浏览器会话。
- 敏感页面保护策略：避免误读隐私或高风险页面。

### 3.7 MCP 扩展生态

- 支持 stdio / HTTP MCP server。
- 动态工具命名格式：`mcp__{server}__{tool}`。
- 支持 MCP resources、prompts、notifications。
- 配置来源：用户级 `~/.paicli/mcp.json` 与项目级 `.paicli/mcp.json`。
- `/mcp`：查看和管理 MCP 状态。
- 启动时 MCP 不阻塞首屏，后台继续初始化。

### 3.8 Skill 系统

- SkillRegistry：加载和管理 Skill。
- SkillContextBuffer：把 Skill 内容注入下一轮上下文。
- `/skill`：查看、加载和管理技能。
- 支持把特定能力封装成可复用操作规范。

### 3.9 TUI 与交互体验

- JLine inline 交互。
- 首屏 Banner、模型状态、MCP 状态、Skill 状态。
- 底部 dock：展示模型、phase、上下文占用、token、cost、elapsed、cwd。
- 输入提示符：`* `。
- 提交回显提示符：`>`。
- 实时输入高亮：slash 命令、`@path`、`@image`、敏感词、危险命令。
- 自动补全：模型、MCP、Skill、Task、Browser、本地路径、MCP resource。
- Markdown 表格按终端宽度渲染。

### 3.10 安全、审批与审计

- HITL 人工审批：高风险命令、写文件、MCP 调用等需要用户确认。
- PathGuard：限制文件访问边界。
- CommandGuard：拦截危险命令。
- ApprovalPolicy：管理审批策略。
- PermissionStore：记录权限偏好。
- AuditLog：记录关键操作。
- Side-Git Snapshot：为 AI 改动建立快照，支持回滚。

### 3.11 Runtime API 与后台任务

- RuntimeApiServer：提供 API 化任务入口。
- DurableTaskManager：管理后台任务。
- 支持 headless 模式：`-p` / `--print`。
- 支持非交互式审批策略。
- 适合自动化、脚本集成、远程触发。

### 3.12 图片输入

- 支持 `@image:` 引用本地图片。
- 支持 `@clipboard` 读取剪贴板图片。
- ImageReferenceParser 解析图片引用。
- 用于 UI 截图分析、错误截图理解、设计稿解释。

### 3.13 微信 iLink 通道

- `wechat setup`：绑定微信 iLink 通道。
- `wechat start`：前台启动微信通道。
- `/wechat`：交互式扫码绑定并后台启动。
- 支持远程通过微信发送任务。
- 非交互式默认拒绝高风险工具。
- 使用 channel lock 防止同一微信账号多进程抢消息。
- 支持 autostart 常驻 daemon。

## 4. 原型信息架构

建议把原型设计为桌面优先的工程工作台，包含以下一级区域：

1. Workbench：主工作台，对话流、工具调用、文件 diff、底部状态栏。
2. Plan：任务计划审阅、DAG 步骤、执行状态、用户补充意见。
3. Tools & MCP：内置工具、MCP server、resources、远程工具状态。
4. Memory & Context：PAI.md、长期记忆、短期记忆、上下文预算。
5. Safety & Audit：审批队列、权限策略、审计日志、快照回滚。
6. Runtime Tasks：后台任务、headless 执行、API 调用记录。
7. Channels：微信 iLink、浏览器会话、图片输入、外部通道状态。

## 5. 必须设计的高保真页面

### 5.1 主工作台

核心画面：

- 左侧窄导航：Workbench、Plan、Tools、Memory、Safety、Tasks、Channels。
- 中间主区域：AI 对话流、reasoning 摘要、工具调用卡片、结果输出。
- 右侧上下文面板：当前模型、当前仓库、MCP 状态、Skill 状态、最近文件。
- 底部 dock：phase、ctx、token、cost、elapsed、cwd。

必须体现：

- 正在执行一个真实工程任务。
- AI 调用了 `grep_code`、`read_file`、`edit_file`。
- 页面能看到文件 diff 或修改摘要。
- 不是聊天软件，而是工程协作工作台。

### 5.2 Plan 审阅页

核心画面：

- 任务目标卡片。
- DAG 任务步骤列表。
- 每个步骤展示状态：pending、running、done、blocked。
- 快捷操作：执行、展开、取消、补充说明重规划。
- 风险提示：哪些步骤会写文件、执行命令、访问网络。

### 5.3 HITL 审批弹窗

核心画面：

- 高风险命令或文件写入请求。
- 展示工具名、参数、影响范围、风险级别。
- 展示允许、拒绝、仅本次允许、记住此选择。
- 展示策略说明：哪些是用户可批准，哪些是策略层直接拒绝。

### 5.4 MCP 管理页

核心画面：

- MCP server 列表：running、starting、failed、disabled。
- 每个 server 展示 tools、resources、prompts。
- 展示启动超时、后台初始化状态。
- 支持查看 server 详情、工具调用记录、最近错误。

### 5.5 Memory 与上下文页

核心画面：

- PAI.md 项目记忆。
- 长期记忆列表。
- 短期记忆摘要。
- conversation history token 占用图。
- `/compact` 后的压缩摘要。
- 可搜索、删除、清空记忆。

### 5.6 Safety 与审计页

核心画面：

- 审批历史。
- 命令拦截记录。
- PathGuard 拒绝记录。
- AuditLog 时间线。
- Side-Git 快照列表。
- 可查看某次任务产生了哪些文件改动。

### 5.7 Runtime Tasks 页

核心画面：

- headless 任务列表。
- 任务状态：queued、running、completed、failed。
- 展示输入 prompt、模型、耗时、token、输出摘要。
- 支持查看任务日志和恢复会话。

### 5.8 Channels 页

核心画面：

- 微信 iLink 绑定状态。
- daemon 运行状态。
- 命令白名单和 MCP 白名单。
- 浏览器连接状态和 tabs。
- 图片输入引用历史。

## 6. 视觉风格要求

- 风格：专业、克制、工程感、现代 CLI 工作台。
- 不要做成官网、营销落地页、卡片堆砌的 SaaS 首页。
- 主色建议：深色背景 + 高对比代码色 + 少量绿色/青色/琥珀色状态色。
- 字体：代码区域使用等宽字体，UI 文本使用清晰的无衬线字体。
- 信息密度：偏高，但必须有清晰层级。
- 组件：侧边栏、顶部状态条、底部 dock、面板、表格、diff viewer、审批 modal、命令面板、状态 badge。
- 图标：使用常见工程图标，如 terminal、file-code、git-branch、shield、database、plug、brain、globe、message-circle。
- 状态色：
  - running：青色或蓝色。
  - success：绿色。
  - warning：琥珀色。
  - danger：红色。
  - idle：灰色。

## 7. 高保真原型图总提示词

下面这段可以直接复制给 AI 原型图工具：

```text
请为一个名为 PaiCLI 的 AI 开发工作台设计一套高保真桌面端产品原型图。

PaiCLI 是一个面向开发者和工程团队的 Java Agent CLI 产品，对标 Claude Code。它不是聊天机器人官网，也不是营销落地页，而是一个真实可用的工程协作工作台。用户可以在本地代码仓库中让 AI 阅读代码、搜索符号、修改文件、执行命令、生成计划、多 Agent 协作、调用 MCP 工具、联网检索、控制浏览器、管理记忆、审批高风险操作、查看审计日志，并通过微信 iLink 远程发送任务。

请采用专业、克制、现代工程工具风格。整体为桌面优先布局，深色主题，信息密度较高但层级清晰。避免大面积渐变背景、营销 hero、空泛插画和过度装饰。界面要像开发者每天会长时间使用的工具。

请至少设计 8 个高保真页面：
1. 主工作台 Workbench：左侧导航，中间 AI 对话流和工具调用记录，右侧上下文面板，底部 dock。画面中要体现 AI 正在执行一个代码修改任务，并调用 grep_code、read_file、edit_file，展示文件 diff 或修改摘要。
2. Plan 审阅页：展示用户任务目标、DAG 计划步骤、步骤状态、风险提示，以及执行、展开、取消、补充说明重规划等操作。
3. HITL 审批弹窗：展示高风险工具调用，如 execute_command 或文件写入，包含工具名、参数、影响范围、风险级别、允许、拒绝、仅本次允许、记住选择。
4. MCP 管理页：展示 MCP server 列表，状态包括 running、starting、failed、disabled；展示 tools、resources、prompts、最近调用记录和错误信息。
5. Memory 与 Context 页：展示 PAI.md 项目记忆、长期记忆、短期记忆、上下文 token 使用、conversation compact 摘要，以及搜索、删除、清空操作。
6. Safety 与 Audit 页：展示审批历史、命令拦截、PathGuard 拒绝记录、AuditLog 时间线、Side-Git 快照和回滚入口。
7. Runtime Tasks 页：展示 headless 任务队列，状态包括 queued、running、completed、failed；展示 prompt、模型、耗时、token、输出摘要和恢复会话入口。
8. Channels 页：展示微信 iLink 绑定状态、daemon 状态、命令白名单、MCP 白名单、浏览器连接状态、tabs、图片输入引用历史。

主工作台必须包含这些具体信息：
- 产品名 PaiCLI。
- 当前仓库：paicli-main。
- 当前模型：MiniMax-M3 或 DeepSeek。
- 当前 phase：thinking / tool / idle。
- 上下文占用 ctx 百分比。
- token、cost、elapsed、cwd。
- 工具调用卡片：grep_code、read_file、edit_file、web_search、mcp tool。
- 文件 diff 区域。
- 底部输入行，提示符为 *。
- 用户提交后的历史回显提示符为 >。

视觉组件要求：
- 使用左侧窄导航栏。
- 使用底部状态 dock。
- 使用代码 diff viewer。
- 使用表格展示 MCP server、任务、审计日志。
- 使用 modal 展示审批。
- 使用状态 badge 展示 running、success、warning、danger、idle。
- 使用 terminal、file-code、git-branch、shield、database、plug、brain、globe、message-circle 等工程图标。

请输出高保真 UI，不要输出线框图。界面需要有真实业务数据、真实状态、真实工具名、真实命令和真实文件路径。整体质感应接近 Raycast、Warp、Linear、GitHub Desktop、JetBrains 工具窗口的结合，但保持 PaiCLI 自己的工程产品气质。
```

## 8. 单页补充提示词

### 8.1 主工作台单页提示词

```text
设计 PaiCLI 的主工作台高保真界面。左侧是 64px 宽的图标导航栏，中间是 AI 协作 transcript，右侧是上下文状态面板，底部是 CLI dock。当前任务是“检查微信 iLink 通道消息循环并补充文档”。transcript 中展示用户输入、AI reasoning 摘要、grep_code/read_file/edit_file 工具调用卡片、一个 Java 文件的 diff。右侧展示模型、MCP、Skill、Memory、当前仓库和最近打开文件。底部 dock 展示 phase=tool、ctx=42%、in/out/cache token、cost、elapsed、cwd。深色专业工程风格，高保真，真实产品界面。
```

### 8.2 Plan 审阅单页提示词

```text
设计 PaiCLI 的 Plan 审阅高保真界面。页面展示一个复杂工程任务被拆成 DAG 步骤：阅读 AGENTS.md、定位 ToolRegistry、修改 edit_file 文档、更新 README、等待用户审批、生成总结。每个步骤有状态、依赖关系、风险级别和预计工具调用。顶部有任务目标，底部有执行、展开、取消、补充说明重规划按钮。整体为开发者工具风格，不要营销化。
```

### 8.3 HITL 审批弹窗单页提示词

```text
设计 PaiCLI 的 HITL 审批弹窗。背景是主工作台，前景 modal 展示一次 execute_command 请求：mvn test -Dtest=ToolRegistryTest。弹窗展示命令、工作目录、风险说明、预计影响、策略来源、审计记录开关。操作按钮包括拒绝、仅本次允许、允许并记住。风险等级用琥珀色强调，整体克制专业。
```

### 8.4 MCP 管理页单页提示词

```text
设计 PaiCLI 的 MCP 管理页高保真界面。左侧仍为产品导航，主区域为 MCP server 表格，包含 server 名称、transport、状态、tools 数量、resources 数量、启动耗时、最近错误。右侧详情面板展示某个 server 的工具列表和最近调用日志。状态包括 running、starting、failed、disabled。深色工程控制台风格。
```

## 9. 原型验收标准

- 第一眼能看出这是 AI 开发工作台，不是普通聊天应用。
- 能看出 PaiCLI 的核心能力：Agent、工具调用、Plan、MCP、Memory、HITL、Runtime、微信通道。
- 页面信息是真实工程语境，不是占位符。
- 高保真程度足够支持后续前端实现。
- 主工作台必须可作为产品第一屏。
- 风险审批、安全边界和审计能力必须可见。
- 底部 dock、工具调用卡片、diff viewer 是核心视觉识别点。
- 不使用营销 hero、不使用空泛插画、不使用大段功能说明文字占据主屏。

## 10. 推荐交付顺序

1. 先出主工作台。
2. 再出 Plan 审阅和 HITL 审批。
3. 再出 MCP、Memory、Safety 三个管理页。
4. 最后补 Runtime Tasks 和 Channels。

第一版原型只要把主工作台、Plan、HITL 三个页面做准，就能确认产品方向；后续页面可以沿用同一套组件体系扩展。
