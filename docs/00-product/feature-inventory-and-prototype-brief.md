# PaiCLI 功能清单与原型设计简报

本文档用于把 PaiCLI 当前功能整理成产品原型设计输入。目标是让 AI 设计工具或设计师能快速理解：这是一个什么产品、有哪些能力、应该设计哪些页面/状态、信息优先级如何安排。

> 状态说明：功能状态以当前代码与 `AGENTS.md` 为准。`ROADMAP.md` 中后续期次代表规划，不默认视为已交付。

## 1. 产品定位

PaiCLI 是一个面向商业使用的 Java Agent CLI 产品，对标 Claude Code。它从命令行出发，提供代码理解、文件编辑、工具调用、多模型切换、联网、浏览器控制、MCP 扩展、长期记忆、RAG 检索、任务管理、Runtime API、图片输入和微信远程通道。

核心用户：

- 开发者：在本地项目中让 Agent 读代码、改代码、执行命令、查资料。
- 技术团队：沉淀项目规则、长期记忆、审计、安全策略和标准开发流程。
- 高级用户 / 自动化用户：通过无头模式、Runtime API、后台任务、微信通道把 Agent 接入工作流。

设计基调：

- 专业、克制、工程感强。
- 更像“开发者控制台 / Agent 工作台”，不是营销落地页。
- 优先展示状态、上下文、权限、安全、任务进度和可追溯日志。
- 避免花哨动效和大面积装饰卡片；信息密度可以较高，但层级要清楚。

## 2. 已交付能力总览

### 2.1 Agent 执行模式

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| ReAct 默认模式 | 普通输入 | 思考、行动、观察循环，适合日常开发任务 |
| Plan-and-Execute | `/plan` | 先生成计划，再按依赖执行，适合复杂多步骤任务 |
| Multi-Agent | `/team` | 规划者、执行者、检查者多角色协作 |
| 并行工具调用 | 自动 | 同一轮多个工具可并行执行，结果按原始顺序回灌 |
| 上下文压缩 | 自动 / `/compact` | 对话过长时压缩历史，保留关键上下文 |
| 取消机制 | `/cancel` | 运行中取消能力已有部分链路，仍需持续完善实际中断体验 |

### 2.2 文件与代码工具

| 工具 | 说明 |
|------|------|
| `read_file` | 读取项目内文件，支持按行段读取 |
| `write_file` | 新建或整体覆盖文件 |
| `edit_file` | 精确字符串替换，修改已存在文件时优先使用 |
| `list_dir` | 列出目录内容 |
| `glob_files` | 按 glob 查找文件 |
| `grep_code` | 精确搜索符号或字符串，优先 ripgrep |
| `execute_command` | 执行 shell 命令，受超时、黑名单、HITL 约束 |
| `create_project` | 创建 Java / Python / Node 等基础项目 |
| `revert_turn` | 基于 Side-Git 快照回滚本轮修改 |

### 2.3 代码库理解与 RAG

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| 代码索引 | `/index` | 对项目代码建立索引 |
| 语义搜索 | `/search` / `search_code` | 用自然语言检索相关代码块 |
| 代码关系图谱 | `/graph` | 查询类继承、实现、调用、包含关系 |
| AST 分析 | 自动 | Java 代码结构分析 |
| 向量存储 | 内部 | SQLite + Embedding |
| 检索策略 | 自动 | 精确定位优先 glob/grep/read，模糊问题使用 RAG 辅助 |

### 2.4 Memory 与项目上下文

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| 短期记忆 | 自动 | 当前会话历史与工具结果 |
| 长期记忆 | `/save`、`/memory` | 跨会话保存稳定事实 |
| 项目记忆 | `PAI.md` | 启动时自动注入项目级规则 |
| 记忆管理 | `/memory list/search/delete/clear` | 长期记忆可审计、可删除 |
| 会话压缩 | 自动 / `/compact` | 防止上下文窗口超限 |
| 会话恢复 | `--continue` / `--resume` | 恢复最近或历史会话 |

### 2.5 多模型与 provider

| Provider | 说明 |
|----------|------|
| GLM | 默认主力模型之一，支持 GLM-5.1 / GLM-5V |
| DeepSeek | 支持 thinking / reasoning 内容续带，SSE 默认 HTTP/1.1 |
| StepFun | 支持 Step 模型，检测 API Key 时可自动接入 StepSearch MCP |
| Kimi | 支持 thinking 模式 reasoning 续带 |
| FreeLLMAPI | 统一代理类 provider |
| 讯飞星辰 MaaS | provider 名 `xfyun`，支持 LoRA header |
| MiniMax | provider 名 `minimax`，默认 MiniMax-M3，上下文窗口 1M |

用户入口：

- `/model` 查看或切换模型。
- `.env`、`~/.paicli/config.json`、环境变量配置 API Key 和模型。

### 2.6 Web 与浏览器能力

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| 联网搜索 | `web_search` | StepSearch / 智谱 / SerpAPI / SearXNG |
| 网页抓取 | `web_fetch` | 抓取 URL，提取 Markdown 正文 |
| Chrome DevTools MCP | MCP 工具 | 控制浏览器，处理 JS 渲染、表单、截图 |
| 浏览器登录态复用 | `/browser connect` | 复用调试 Chrome 的登录态 |
| 浏览器状态 | `/browser status/tabs/disconnect` | 查看和切换 browser session |
| 敏感页面保护 | 自动 | 改写型浏览器工具进入单步审批 |

### 2.7 MCP 扩展生态

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| stdio MCP | 配置文件 | 启动本地 MCP server |
| Streamable HTTP MCP | 配置文件 | 接入远程 MCP server |
| 动态工具注册 | 自动 | 工具名格式 `mcp__{server}__{tool}` |
| MCP resources | `/mcp resources` / `@server:uri` | 支持资源列举、读取、输入前展开 |
| MCP prompts | `/mcp prompts` | 查看 server 暴露的 prompt 模板 |
| MCP 运维 | `/mcp restart/logs/disable/enable` | 管理 server |
| 被动通知 | 自动 | tools/resources list_changed 等通知处理 |

### 2.8 Skill 系统

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| Skill 加载 | 自动 / `load_skill` | 按场景加载专家手册 |
| Skill 管理 | `/skill list/show/on/off/reload` | 查看、启用、禁用、重载 |
| 三层覆盖 | 内置 / 用户级 / 项目级 | jar 内置 < `~/.paicli/skills` < 项目 `.paicli/skills` |
| web-access Skill | 内置 | 指导 web_search、web_fetch、浏览器 MCP 的选择 |

### 2.9 TUI 与交互体验

| 能力 | 说明 |
|------|------|
| inline 流式 TUI | 默认形态，Claude Code / Qoder 风格 |
| Lanterna 全屏 TUI | 可通过环境变量切换，保留三栏界面 |
| plain 模式 | 无 ANSI / 无状态栏兜底 |
| JLine 输入 | 支持编辑、历史、补全、高亮 |
| 底部 dock | 展示模式、MCP、Skill、model、ctx、token、cost、cwd |
| live thinking 区 | 固定高度展示 reasoning 预览 |
| 行内工具块 | 可折叠工具调用摘要 |
| 行内 diff | 文件修改可展示差异 |
| Markdown 渲染 | 标题、列表、表格、代码块适配终端宽度 |

### 2.10 安全、审批与审计

| 能力 | 说明 |
|------|------|
| HITL 人工审批 | 危险操作可批准、拒绝、跳过、修改参数、全部放行 |
| PathGuard | 文件访问强制限定项目根内 |
| CommandGuard | 危险 shell 命令快速拒绝 |
| AuditLog | 危险工具 JSONL 审计，敏感字段脱敏 |
| PermissionStore | `~/.paicli/settings.json` 持久化 allow / deny 规则 |
| 非交互策略 | 微信、无头模式等不能弹窗的场景使用默认拒绝或白名单 |
| Side-Git 快照 | 每轮前后快照，可恢复 |

### 2.11 Runtime API 与后台任务

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| 后台任务队列 | `/task` | SQLite 持久化任务队列 |
| 添加任务 | `/task add <prompt>` | 后台执行 Agent 任务 |
| 任务管理 | `/task list/cancel/log` | 查看、取消、看日志 |
| Runtime API | `serve --http --port 8080` | localhost HTTP/SSE API |
| Threads API | `/v1/threads` | 创建线程 |
| Turns API | `/v1/threads/{id}/turns` | 发起一轮 Agent 交互 |
| Events SSE | `/v1/threads/{id}/events` | 流式事件 |
| 无头模式 | `-p/--print` | 命令行跑完一轮后退出 |

### 2.12 图片输入

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| 本地图片引用 | `@image:/path.png` | 压缩 / 缩放后作为图片块发送 |
| file URL 图片 | `@image:file:///abs/path.png` | 支持 file URL |
| MCP image 回灌 | 自动 | 浏览器截图等 image content 可追加到下一轮 |
| 多模态模型 | `/model glm-5v-turbo` | 可切换到支持图片的模型 |
| 历史图片省略 | 自动 | 避免旧图片 payload 重复进入上下文 |

### 2.13 微信 iLink 通道

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| 绑定微信 | `wechat setup` / `/wechat setup` | 扫码绑定 |
| 启动通道 | `wechat start` / `/wechat` | long-poll 收消息 |
| daemon 管理 | `wechat daemon start/stop/restart/status/logs` | 常驻进程 |
| 通道状态 | `/wechat status` | 查看状态 |
| 队列控制 | `/pause`、`/resume`、`/stop` | 微信侧控制任务 |
| 单实例锁 | 自动 | `~/.paicli/wechat/channel.lock` |
| 非交互安全 | 自动 | 命令和 MCP 白名单，默认拒绝高风险 |

### 2.14 项目初始化、导出与配置

| 能力 | 用户入口 | 说明 |
|------|----------|------|
| 项目记忆初始化 | `/init` / `/init --force` | 生成 `PAI.md` |
| 会话导出 | `/export` | 导出 ReAct 会话 Markdown |
| 配置面板 | `/config` | 管理 provider 等配置 |
| 输入历史 | `PaiCliHistory` / `/history clear` | 持久化本机输入历史 |
| 上下文状态 | `/context` | 查看窗口、预算、cache、RAG topK |
| 策略状态 | `/policy` | 查看安全策略 |
| 审计查看 | `/audit [N]` | 查看最近审计日志 |

## 3. 原型应覆盖的核心页面 / 视图

虽然 PaiCLI 是 CLI 产品，但如果要设计“原型图”，建议按“开发者工作台”来设计，而不是传统网站。

### 3.1 首屏工作台

目标：一眼看到当前 Agent 是否可用、接入了哪些能力。

关键元素：

- Logo / 产品名 / 版本。
- 当前模型和 provider。
- 当前模式：ReAct / Plan / Team。
- MCP server 就绪数和工具数。
- Skill 启用数。
- HITL / YOLO / 权限状态。
- 当前项目路径。
- 快捷提示：输入任务、`/` 命令、`@path`、`@image`。

### 3.2 主对话流

目标：展示用户输入、模型回答、reasoning、工具调用和结果。

关键元素：

- 用户消息块。
- Assistant 正文。
- Thinking / reasoning 折叠区。
- 工具调用摘要：读文件、编辑文件、执行命令、web_fetch、MCP。
- 工具结果可展开。
- 文件 diff 可查看。
- 错误和重试提示。

### 3.3 底部状态栏 / dock

目标：持续反馈运行状态和成本。

关键元素：

- phase：idle / thinking / tool / compacting / task running。
- model / provider。
- ctx 百分比和 token。
- in / out / cache。
- cost / elapsed。
- cwd。
- MCP / Skill 摘要。

### 3.4 命令面板

目标：让用户快速发现和执行 `/xxx` 命令。

建议分组：

- 会话：`/clear`、`/compact`、`/export`、`/history clear`。
- 模式：`/plan`、`/team`、`/model`。
- 记忆：`/memory`、`/save`。
- 代码理解：`/index`、`/search`、`/graph`。
- 安全：`/hitl`、`/policy`、`/audit`。
- 快照：`/snapshot`、`/restore`。
- MCP：`/mcp`、resources、prompts、logs。
- 浏览器：`/browser status/connect/tabs/disconnect`。
- Skill：`/skill list/show/on/off/reload`。
- 后台任务：`/task list/add/cancel/log`。
- 微信：`/wechat setup/status/stop`。

### 3.5 HITL 审批弹窗

目标：高风险操作前让用户看懂风险并快速决策。

关键元素：

- 工具名和危险等级。
- 参数摘要。
- 文件 diff 或命令文本。
- 策略提示：PathGuard / CommandGuard 是否命中。
- 操作按钮：批准、拒绝、跳过、修改参数、全部放行、永久允许、永久拒绝。
- 审计状态。

### 3.6 Plan 审阅视图

目标：执行前让用户理解计划。

关键元素：

- 任务 DAG。
- 每个任务状态：pending / running / completed / failed / skipped。
- 依赖关系。
- 展开任务详情。
- 操作：Enter 执行、Ctrl+O 展开、I 补充重规划、ESC 取消。

### 3.7 MCP 管理页 / 面板

目标：管理 MCP server 和动态工具。

关键元素：

- server 列表：ready / starting / error / disabled。
- transport：stdio / Streamable HTTP。
- 工具数量。
- resources / prompts。
- 日志入口。
- restart / enable / disable。
- 默认 chrome-devtools 配置提示。

### 3.8 浏览器会话面板

目标：管理 isolated / shared 浏览器状态。

关键元素：

- 当前模式：isolated / shared。
- 连接地址。
- tab 列表。
- 敏感页面命中提示。
- connect / disconnect。
- 最近浏览器工具调用。

### 3.9 记忆与上下文面板

目标：让用户看到 Agent 记住了什么、当前上下文还剩多少。

关键元素：

- 长期记忆列表。
- 搜索、删除、清空。
- 项目记忆 `PAI.md` 状态。
- context window、预算、压缩状态。
- prompt cache 状态。
- RAG topK。

### 3.10 后台任务与 Runtime API 面板

目标：管理长任务和外部接入。

关键元素：

- task list：id、状态、耗时、创建时间。
- task log。
- cancel。
- Runtime API 状态：监听地址、API Key 是否配置。
- SSE events 预览。

### 3.11 微信通道面板

目标：配置和观察远程微信入口。

关键元素：

- 绑定状态。
- 二维码区域。
- daemon 状态。
- channel lock 状态。
- 白名单策略。
- 最近消息队列。
- pause / resume / stop。

## 4. 原型图信息架构建议

建议原型分为 7 个一级区域：

```text
1. Workbench 工作台
2. Commands 命令面板
3. Tools & MCP 工具与 MCP
4. Memory & Context 记忆与上下文
5. Safety & Audit 安全与审计
6. Tasks & Runtime 后台任务与 API
7. Channels 通道（Browser / WeChat）
```

如果是 CLI 风格原型，可以把这些区域设计成：

- 左侧窄导航。
- 中间对话流。
- 右侧 inspector 面板。
- 底部状态栏。
- 浮层命令面板。
- modal 审批弹窗。

如果是 Web 控制台风格原型，可以把这些区域设计成：

- 顶部项目 / 模型 / 权限状态条。
- 左侧模块导航。
- 中间主工作区。
- 右侧运行详情。
- 底部事件流或日志抽屉。

## 5. 关键用户流程

### 5.1 日常代码修改流程

```text
打开项目
  -> 查看模型 / MCP / Skill 状态
  -> 输入需求
  -> Agent grep/read 定位代码
  -> Agent 用 edit_file 修改
  -> 展示 diff
  -> LSP 诊断注入
  -> 用户确认结果
```

### 5.2 复杂任务 Plan 流程

```text
输入 /plan + 任务
  -> 生成计划
  -> 展示 DAG
  -> 用户确认 / 补充 / 取消
  -> 分批执行
  -> 展示任务状态
  -> 汇总结果和失败项
```

### 5.3 高风险操作审批流程

```text
Agent 请求危险工具
  -> HITL 弹窗
  -> 展示风险和参数
  -> 用户批准 / 拒绝 / 修改 / 永久规则
  -> 写审计日志
  -> 工具执行或停止
```

### 5.4 Web / Browser 检索流程

```text
用户问当前信息或给 URL
  -> web_search / web_fetch
  -> 如果 SPA / 防爬失败，fallback 到 browser MCP
  -> take_snapshot 优先
  -> 必要时 shared browser 复用登录态
  -> 输出带来源的回答
```

### 5.5 微信远程任务流程

```text
扫码绑定
  -> 启动微信通道
  -> 私聊发送任务
  -> 队列执行 Agent
  -> 微信分片返回正文
  -> 高风险工具按非交互策略拒绝或白名单执行
```

## 6. 原型设计提示词

可以把下面这段交给 AI 原型工具：

```text
请为 PaiCLI 设计一套高保真产品原型。

产品定位：
PaiCLI 是一个面向商业使用的 Java Agent CLI / Agent 工作台产品，对标 Claude Code。它支持 ReAct、Plan-and-Execute、Multi-Agent、文件编辑、代码检索、RAG、MCP、浏览器控制、多模型、长期记忆、HITL 审批、审计、后台任务、Runtime API、图片输入和微信远程通道。

设计风格：
- 专业、克制、工程感强。
- 类似开发者控制台 / Agent 工作台。
- 不做营销落地页，不要大面积装饰图。
- 信息密度适中偏高，但层级清晰。
- 重点表现状态、权限、安全、上下文、工具调用、任务进度和审计。

请设计以下核心界面：
1. 工作台首屏：显示当前模型、模式、MCP、Skill、HITL、上下文、项目路径。
2. 主对话流：用户输入、Assistant 输出、Thinking 折叠、工具调用折叠、文件 diff。
3. 命令面板：按会话、模式、记忆、代码理解、安全、MCP、浏览器、Skill、任务、微信分组。
4. HITL 审批弹窗：展示工具名、危险等级、参数、diff/命令、批准/拒绝/修改/永久允许/永久拒绝。
5. Plan 审阅视图：展示任务 DAG、任务状态、执行/补充/取消操作。
6. MCP 管理面板：server 状态、transport、工具数、resources、prompts、logs、enable/disable/restart。
7. 记忆与上下文面板：长期记忆、PAI.md、上下文窗口、token、prompt cache、RAG topK。
8. 后台任务与 Runtime API 面板：任务队列、状态、日志、取消、API/SSE 状态。
9. 浏览器与微信通道面板：浏览器 shared/isolated、tab、敏感页面提示；微信绑定、daemon、白名单、消息队列。

布局建议：
- 桌面端使用左侧导航 + 中间对话工作区 + 右侧 inspector + 底部状态栏。
- 命令面板和 HITL 使用浮层。
- 移动端可以只保留对话流、状态摘要、底部命令入口。

视觉要求：
- 使用深色或浅色均可，但要适合开发者长时间使用。
- 使用状态色区分 ready / starting / error / disabled / dangerous。
- 工具调用、diff、审计日志要有清晰的代码/终端质感。
- 所有按钮、标签、状态文案使用中文。
```

## 7. 可先出的原型页面清单

第一轮原型建议只做 8 张：

1. 工作台首页。
2. 主对话流 + 工具调用。
3. `edit_file` 文件 diff 视图。
4. HITL 审批弹窗。
5. Plan DAG 审阅页。
6. MCP 管理页。
7. Memory / Context 页。
8. 微信通道配置页。

第二轮再补：

1. Runtime API / Task Manager。
2. Browser 会话管理。
3. Skill 管理。
4. Audit 日志。
5. Model provider 配置。
6. Snapshot 回滚。

## 8. 原型验收标准

一套合格的 PaiCLI 原型至少应满足：

- 新用户能一眼看懂当前 Agent 是否可用。
- 开发者能看懂 Agent 正在读什么、改什么、执行什么。
- 高风险操作的审批信息足够清楚。
- Plan 模式的任务进度和依赖关系可见。
- MCP、Skill、Browser、WeChat 这些扩展能力不会淹没主对话流。
- 记忆、上下文、token、成本状态可见但不抢主流程。
- 审计和回滚能力在危险操作附近可被发现。
- 原型能表达 CLI 产品的“终端感”，但不牺牲可读性。
