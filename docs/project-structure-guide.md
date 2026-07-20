# PaiCLI 项目文件结构说明

> 本文用于快速理解仓库目录、文件和各模块职责。
>
> 说明：
> - 本结构覆盖源码、文档、配置、前端、Demo、工具脚本等项目内容。
> - 不展开 `.git/`、`target/`、`frontend/node_modules/`：它们分别是 Git 内部数据、Maven 构建产物、前端依赖目录，不适合作为项目源码阅读入口。
> - 当前仓库中存在一些未提交的研究类文件，本文按当前工作区实际文件结构记录。

---

## 1. 顶层结构

```text
paicli-main/
├── .claude/                         Claude Code 本项目配置
├── .cursor/                         Cursor / Agent 规则
├── .idea/                           IntelliJ IDEA 项目配置
├── .playwright-mcp/                 Playwright MCP 调试产物
├── demo/                            Spring Boot 示例后端
├── docs/                            项目文档、设计文档、阶段文档、研究文档
├── frontend/                        Runtime API 的 React 前端 MVP
├── img/                             README / 演示截图素材
├── landing/                         静态落地页与海报图
├── poster/                          海报素材
├── ppt/                             静态演示页面 / PPT 风格页面
├── src/                             PaiCLI 主程序源码与测试
├── target/                          Maven 构建产物，生成目录，不纳入源码说明
├── tools/                           辅助脚本和实验工具
├── .cursorrules                     Cursor 旧规则入口
├── .env                             本机环境变量配置，不能提交真实密钥
├── .env.example                     环境变量示例
├── .frontend-3000.err.log           前端本地服务错误日志
├── .frontend-3000.out.log           前端本地服务输出日志
├── .gitignore                       Git 忽略规则
├── AGENTS.md                        Agent 必读规则入口
├── CLAUDE.md                        Claude 历史兼容说明
├── Dockerfile                       容器构建文件
├── news-2026-07-05.md               新闻类临时/研究文档
├── PAI.md                           PaiCLI 项目级记忆文件
├── pom.xml                          Maven 主工程配置
├── README.md                        项目 README
├── ROADMAP.md                       项目路线图
├── run.cmd                          Windows 快速运行脚本
├── todo-report.md                   待办/报告类文档
└── 今日热门新闻-2026-07-05.md       中文新闻类临时/研究文档
```

---

## 2. 顶层文件说明

| 文件 | 作用 |
|------|------|
| `AGENTS.md` | 本仓库给 Agent / 新线程使用的首读入口，包含协作规则、开发规范、运行命令、模块约束。 |
| `CLAUDE.md` | 历史兼容入口，很多规则已合并到 `AGENTS.md`。 |
| `PAI.md` | PaiCLI 项目级记忆文件，启动时会注入 system prompt，存放团队共享稳定规则。 |
| `README.md` | 面向用户和开发者的项目说明、功能介绍、使用方法。 |
| `ROADMAP.md` | 产品演进路线和阶段计划，不等同于已交付源码。 |
| `pom.xml` | Maven 主工程配置，定义 Java 版本、依赖、测试 profile、打包方式。 |
| `.env.example` | API Key、模型 provider、搜索、MCP 等环境变量示例。 |
| `.env` | 本机真实配置，可能含密钥，不应提交。 |
| `.gitignore` | Git 忽略规则。 |
| `.cursorrules` | Cursor 旧规则入口。 |
| `Dockerfile` | Docker 镜像构建配置。 |
| `run.cmd` | Windows 下快速运行命令脚本。 |
| `.frontend-3000.err.log` | 前端开发服务错误输出日志。 |
| `.frontend-3000.out.log` | 前端开发服务标准输出日志。 |
| `news-2026-07-05.md` | 新闻整理文档。 |
| `今日热门新闻-2026-07-05.md` | 中文新闻整理文档。 |
| `todo-report.md` | 待办或报告型文档。 |

---

## 3. 配置目录

```text
.claude/
├── launch.json
└── settings.local.json

.cursor/
└── rules/
    └── no-proactive-build.mdc

.idea/
├── .gitignore
├── compiler.xml
├── encodings.xml
├── jarRepositories.xml
├── misc.xml
├── vcs.xml
└── workspace.xml

.playwright-mcp/
├── console-2026-07-01T16-25-42-365Z.log
└── page-2026-07-01T16-25-42-920Z.yml
```

| 路径 | 作用 |
|------|------|
| `.claude/` | Claude Code 在当前项目里的配置。 |
| `.cursor/rules/no-proactive-build.mdc` | 禁止 Agent 主动构建、测试、启动的规则文件。 |
| `.idea/` | IntelliJ IDEA 项目配置。 |
| `.playwright-mcp/` | Playwright MCP 的调试日志、页面快照等本地产物。 |

---

## 4. Demo 后端

```text
demo/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/example/demo/
    │   │   ├── DemoApplication.java
    │   │   └── controller/HelloController.java
    │   └── resources/application.properties
    └── test/java/com/example/demo/DemoApplicationTests.java
```

| 文件/目录 | 作用 |
|-----------|------|
| `demo/pom.xml` | Demo 子工程 Maven 配置。 |
| `DemoApplication.java` | Spring Boot Demo 应用入口。 |
| `HelloController.java` | 示例 REST Controller。 |
| `application.properties` | Demo 后端配置。 |
| `DemoApplicationTests.java` | Demo 应用测试入口。 |

---

## 5. docs 文档目录

```text
docs/
├── specs/                           项目级规范唯一目录与路由入口
├── 00-product/
├── 01-design/                       设计、架构、契约和原型约束入口
├── 02-specs/                        功能规格与实施验收模板
├── 03-development/
├── 04-testing/                      测试策略、质量门禁和交付证据
├── 05-phases/                       阶段实现文档与阶段教程
│   ├── 01-09-foundation/
│   ├── 10-24-platform/
│   ├── 25-29-capabilities/
│   └── 30-47-manufacturing/
├── 06-development-records/          实际开发过程、实时进度、差异和交接证据
├── 07-reference-materials/           非规范性的背景、对标、外部案例和辅助资料
├── analysis/                         差距分析、对标和评测要求
├── reference/                        Agent、MCP、浏览器和实现参考
├── research/
├── superpowers/
│   ├── plans/
│   └── specs/
├── website/
├── project-structure-guide.md
└── README / 索引文件（如有）
```

`docs/specs/` 是当前已建立的项目级规范目录；`docs/product/`、`docs/designs/`、`docs/phases/`、`docs/development-records/` 和 `docs/reference-materials/` 是目标产物目录，目前尚未完成迁移。旧编号目录继续作为兼容路径，迁移、移动或删除必须逐文件取得用户确认。

### 5.1 产品文档

```text
docs/00-product/
├── agent_vertical_router_prd.md
├── agent_vertical_router_prototype.html
├── agent_vertical_router_prototype_v2.html
├── agent_vertical_router_workspace_v3.html
├── feature-inventory-and-prototype-brief.md
├── paicli-high-fidelity-prototype-prompt.md
├── paicli-vertical-agent-market-research-prd.md
├── research-product-agent-market-prd.md
└── research-product-agent-product-prd.md
```

| 文件 | 作用 |
|------|------|
| `agent_vertical_router_prd.md` | 垂直 Agent 路由产品需求。 |
| `agent_vertical_router_prototype*.html` | 垂直 Agent 路由原型页面。 |
| `feature-inventory-and-prototype-brief.md` | 功能盘点与原型说明。 |
| `paicli-high-fidelity-prototype-prompt.md` | 高保真原型生成提示词。 |
| `paicli-vertical-agent-market-research-prd.md` | 垂直 Agent 市场研究 PRD。 |
| `research-product-agent-market-prd.md` | 研究型产品 Agent 市场 PRD。 |
| `research-product-agent-product-prd.md` | 研究型产品 Agent 产品 PRD。 |

### 5.2 开发规范

```text
docs/03-development/
├── development-guide.md
└── local-dev-startup.md
```

| 文件 | 作用 |
|------|------|
| `development-guide.md` | 工程开发细则，补充 `AGENTS.md` 中的开发约束。 |

### 5.3 研究材料

```text
docs/research/
├── README.md
├── 2026-07-05-boss-ai-agent-jobs/
│   ├── README.md
│   ├── samples.json
│   ├── samples.md
│   └── sources.md
├── 2026-07-05-research-channel-feasibility/
│   └── README.md
└── 2026-07-05-research-product-agent/
    ├── README.md
    └── sources.md
```

| 路径 | 作用 |
|------|------|
| `docs/research/README.md` | 研究目录说明。 |
| `2026-07-05-boss-ai-agent-jobs/` | AI Agent 岗位样本研究。 |
| `samples.json` / `samples.md` | 岗位样本原始/整理数据。 |
| `sources.md` | 研究来源记录。 |
| `2026-07-05-research-channel-feasibility/` | 研究渠道可行性材料。 |
| `2026-07-05-research-product-agent/` | 研究型产品 Agent 材料。 |

### 5.4 分析与参考

```text
docs/analysis/
├── 2026-07-01-claude-code-gap-analysis.md
└── claude-code-benchmark-requirements.md

docs/reference/
├── agents-reference.md
├── browser-use-claude-code-integration.md
└── mcp-implementation.md
```

分析文档用于差距、对标和评测；参考文档用于实现行为、外部集成和底层说明。它们不是新的产品需求或开发规范入口。

#### 5.4.1 开发记录与参考资料

```text
docs/06-development-records/
├── README.md
└── YYYY-MM-DD-<topic>.md

docs/07-reference-materials/
└── README.md
```

- `docs/06-development-records/` 只记录实际发生的工作、时间线、差异、验证状态、阻塞和角色交接，不复制开发规范或 Phase 任务书。
- `docs/07-reference-materials/` 保存非规范性的背景、对标、案例和外部资料；资料不能覆盖当前代码、已批准 Spec 或专题规范。
- 现有 `docs/analysis/`、`docs/codex-modes/` 和 `docs/reference/` 暂不移动；待用户确认迁移映射后再处理旧路径和交叉引用。

### 5.5 规范入口

项目级规范统一从 `docs/specs/README.md` 进入。旧编号目录中的规范正文暂时保留为兼容入口；未获用户二次确认前不删除、不移动，也不在新旧位置双写规则。

| 新入口 | 唯一职责 |
|---|---|
| `docs/specs/agent-governance.md` | 六个角色模式、澄清门禁、生命周期和交接 |
| `docs/specs/product-spec.md` | 调研、竞品/案例、PRD、旅程、原型和产品评审 |
| `docs/specs/feature-spec.md` | Canonical Feature Spec、字段、`AC-*` 和追溯 |
| `docs/specs/architecture-spec.md` | C4、数据、API/事件、状态、时序、安全和回滚设计 |
| `docs/specs/development-spec.md` | 前后端、Agent、Runtime、工具、MCP、RAG、TUI 和集成实现 |
| `docs/specs/quality-delivery-spec.md` | 测试/验收授权、DoR/DoD、证据、发布、回滚和 Git 门禁 |
| `docs/specs/documentation-spec.md` | 文档分类、状态、记录、参考资料、迁移和删除保护 |

`frontend-guide.md`、`backend-guide.md`、`prd-template.md`、`acceptance-template.md` 和 `design-system.md` 不作为独立规范入口；前后端编码在同一个开发规范中，产品与原型在同一个产品规范中，避免同一规则维护多份。

### 5.6 superpowers 计划与设计

```text
docs/superpowers/
├── plans/
│   ├── 2026-06-13-phase24-edit-session-headless-permissions.md
│   └── 2026-07-05-frontend-react-mvp.md
└── specs/
    ├── 2026-06-13-dev-guidelines.md
    └── 2026-07-05-frontend-mvp-design.md
```

| 路径 | 作用 |
|------|------|
| `plans/` | 具体实现计划。 |
| `specs/` | 大型功能或规范的设计文档。 |

### 5.7 website 静态站点

```text
docs/website/
├── chat.html
├── index.html
├── script.js
└── styles.css
```

| 文件 | 作用 |
|------|------|
| `index.html` | 静态网站首页。 |
| `chat.html` | 静态聊天页面。 |
| `script.js` | 页面交互逻辑。 |
| `styles.css` | 页面样式。 |

### 5.8 阶段实现文档

阶段任务书、验收说明和早期教程统一归档在 `docs/05-phases/`，按阶段范围分组；目录入口和归档规则见 [`docs/05-phases/README.md`](05-phases/README.md)。

```text
docs/05-phases/
├── 01-09-foundation/       第 1-9 期：Agent 基础能力
├── 10-24-platform/         第 10-24 期：平台与交互能力
├── 25-29-capabilities/     第 25-29 期：业务能力扩展
└── 30-47-manufacturing/    第 30-47 期：制造业 AI 工作台主线
```

### 5.9 其他专题文档

| 文件 | 作用 |
|------|------|
| `docs/00-product/nd-vertical-agent-requirements.md` | 垂直 Agent 需求说明。 |
| `docs/01-design/nd-paicli-architecture.md` | PaiCLI 架构说明。 |
| `docs/01-design/react-design.md` | ReAct 设计说明。 |
| `docs/01-design/技术栈总览.md` | 技术栈总览。 |
| `docs/02-specs/prompt-analysis-template.md` | Prompt 分析模板。 |
| `docs/04-testing/frontend-react-mvp-manual-test.md` | 前端 MVP 手测说明。 |
| `docs/04-testing/code-search-golden-set.md` | 代码检索黄金集说明。 |
| `docs/05-phases/10-24-platform/inline-tui-*` | inline TUI 设计与手测资料。 |
| `project-structure-guide.md` | 本文件，项目结构说明。 |

---

## 6. frontend 前端目录

```text
frontend/
├── deploy.sh
├── index.html
├── package.json
├── package-lock.json
├── tsconfig.json
├── vite.config.ts
└── src/
    ├── api/runtime.ts
    ├── App.tsx
    ├── components/
    │   ├── ChatView.tsx
    │   ├── ConnectPanel.tsx
    │   ├── EventTimeline.tsx
    │   ├── MessageBubble.tsx
    │   ├── Sidebar.tsx
    │   └── StatusBar.tsx
    ├── hooks/useRuntimeEvents.ts
    ├── main.tsx
    ├── store/ui.ts
    ├── styles.css
    ├── types/runtime.ts
    └── vite-env.d.ts
```

| 文件/目录 | 作用 |
|-----------|------|
| `package.json` | 前端 npm 依赖和脚本配置。 |
| `package-lock.json` | 依赖锁定文件。 |
| `vite.config.ts` | Vite 构建/开发服务配置。 |
| `tsconfig.json` | TypeScript 编译配置。 |
| `index.html` | 前端入口 HTML。 |
| `deploy.sh` | 前端部署脚本。 |
| `src/main.tsx` | React 应用入口。 |
| `src/App.tsx` | 前端应用根组件。 |
| `src/api/runtime.ts` | 调用 PaiCLI Runtime API 的封装。 |
| `src/components/` | React UI 组件。 |
| `ChatView.tsx` | 对话主视图。 |
| `ConnectPanel.tsx` | Runtime 连接配置/状态面板。 |
| `EventTimeline.tsx` | Runtime 事件时间线。 |
| `MessageBubble.tsx` | 消息气泡组件。 |
| `Sidebar.tsx` | 侧边栏。 |
| `StatusBar.tsx` | 状态栏。 |
| `src/hooks/useRuntimeEvents.ts` | Runtime SSE / 事件流 Hook。 |
| `src/store/ui.ts` | 前端 UI 状态存储。 |
| `src/types/runtime.ts` | Runtime API 类型定义。 |
| `src/styles.css` | 全局样式。 |
| `vite-env.d.ts` | Vite 类型声明。 |
| `node_modules/` | npm 依赖目录，不纳入源码结构展开。 |

---

## 7. 静态素材与展示页面

```text
img/
├── demo-input.txt
├── demo-output.txt
├── demo-output-utf8.txt
├── paicli-demo.png
└── paicli-demo-window.png

landing/
├── index.html
├── paicli-poster-1200x1600.png
└── paicli-poster-600x800.png

poster/
└── assets/paicli-qr.png

ppt/
├── assets/motion.min.js
└── index.html
```

| 路径 | 作用 |
|------|------|
| `img/` | README、演示、截图等素材。 |
| `landing/` | 静态落地页和海报图片。 |
| `poster/` | 海报相关素材，当前包含二维码图。 |
| `ppt/` | 静态演示页面，`motion.min.js` 提供动效能力。 |

---

## 8. 主源码目录 src/main/java

```text
src/main/java/
├── com/example/Demo.java
└── com/paicli/
    ├── agent/
    ├── browser/
    ├── cli/
    ├── config/
    ├── context/
    ├── hitl/
    ├── image/
    ├── llm/
    ├── lsp/
    ├── mcp/
    ├── memory/
    ├── plan/
    ├── policy/
    ├── prompt/
    ├── rag/
    ├── render/
    ├── runtime/
    ├── skill/
    ├── snapshot/
    ├── tool/
    ├── tui/
    ├── util/
    ├── web/
    └── wechat/
```

### 8.1 `com.example`

| 文件 | 作用 |
|------|------|
| `Demo.java` | 示例类，与主业务关系较弱。 |

### 8.2 `agent/`

ReAct、Plan-and-Execute、Multi-Agent 的核心执行器。

| 代表文件 | 作用 |
|----------|------|
| `Agent.java` | 默认 ReAct Agent 主循环。 |
| `PlanExecuteAgent.java` | Plan-and-Execute 执行路径。 |
| `SubAgent.java` | 子 Agent 执行单元。 |
| `AgentOrchestrator.java` | Multi-Agent 编排器。 |
| `AgentMessage.java` | Agent 消息结构。 |
| `AgentBudget.java` | Agent 执行预算。 |
| `AgentRole.java` | Agent 角色定义。 |

### 8.3 `browser/`

浏览器会话、连接、安全策略相关。

| 代表文件 | 作用 |
|----------|------|
| `BrowserSession.java` | 浏览器会话信息。 |
| `BrowserConnector.java` | 浏览器连接逻辑。 |
| `BrowserGuard.java` | 浏览器操作安全守卫。 |
| `SensitivePagePolicy.java` | 敏感页面策略。 |
| `BrowserConnectivityCheck.java` | 浏览器可用性检查。 |

### 8.4 `cli/`

命令行入口、斜杠命令、补全、高亮、历史、会话恢复。

| 代表文件 | 作用 |
|----------|------|
| `Main.java` | CLI 主入口。 |
| `CliCommandParser.java` | 命令行参数解析。 |
| `PlanReviewInputParser.java` | Plan 审阅输入解析。 |
| `PaiCliCompleter.java` | JLine 补全。 |
| `PaiCliHighlighter.java` | 输入高亮。 |
| `PaiCliHistory.java` | 输入历史持久化。 |
| `LocalPathMentionExpander.java` | 本地 `@path` 展开。 |
| `SessionStore.java` | 会话保存/恢复。 |
| `SkillCommandHandler.java` | `/skill` 命令处理。 |
| `ProjectMemoryInitializer.java` | `/init` 项目记忆生成。 |

### 8.5 `config/`

| 文件 | 作用 |
|------|------|
| `PaiCliConfig.java` | PaiCLI 配置读取和统一访问。 |

### 8.6 `context/`

上下文窗口、token 使用展示相关。

| 文件 | 作用 |
|------|------|
| `ContextProfile.java` | 上下文配置画像。 |
| `TokenUsageFormatter.java` | token / cost / cache 等使用量格式化。 |

### 8.7 `hitl/`

Human-in-the-loop 审批、权限策略、交互式/非交互式审批处理。

| 代表文件 | 作用 |
|----------|------|
| `HitlToolRegistry.java` | 工具调用审批包装。 |
| `ApprovalPolicy.java` | 审批策略。 |
| `ApprovalRequest.java` / `ApprovalResult.java` | 审批请求与结果。 |
| `TerminalHitlHandler.java` | 终端审批处理。 |
| `RendererHitlHandler.java` | 渲染层审批处理。 |
| `NonInteractiveHitlHandler.java` | 非交互模式默认拒绝/允许策略。 |
| `PermissionStore.java` | 权限规则持久化。 |

### 8.8 `image/`

图片输入和剪贴板图片处理。

| 文件 | 作用 |
|------|------|
| `ImageReferenceParser.java` | 解析 `@image:` 等图片引用。 |
| `ImageProcessor.java` | 图片处理。 |
| `ClipboardImage.java` | 剪贴板图片读取。 |

### 8.9 `llm/`

大模型 provider 客户端。

| 代表文件 | 作用 |
|----------|------|
| `LlmClient.java` | LLM 客户端接口。 |
| `LlmClientFactory.java` | 根据 provider 创建客户端。 |
| `AbstractOpenAiCompatibleClient.java` | OpenAI 兼容协议基类。 |
| `GLMClient.java` | 智谱 GLM 客户端。 |
| `DeepSeekClient.java` | DeepSeek 客户端。 |
| `StepClient.java` | 阶跃 Step 客户端。 |
| `KimiClient.java` | Kimi 客户端。 |
| `MiniMaxClient.java` | MiniMax 客户端。 |
| `XfyunMaaSClient.java` | 讯飞 MaaS 客户端。 |
| `FreeLlmApiClient.java` | FreeLLM API 客户端。 |
| `LlmTraceLogger.java` | LLM 请求/响应日志。 |

### 8.10 `lsp/`

LSP 诊断集成。

| 文件 | 作用 |
|------|------|
| `LspManager.java` | LSP 管理器。 |
| `LspDiagnostic*.java` | 诊断模型、报告、格式化。 |

### 8.11 `mcp/`

MCP 客户端、服务管理、协议、transport、resources、mention。

```text
mcp/
├── config/          MCP 配置文件加载
├── jsonrpc/         JSON-RPC 通信
├── mention/         @server:uri 资源提及解析/补全/展开
├── notifications/   MCP 通知路由
├── protocol/        MCP 协议 DTO 和 schema 处理
├── resources/       MCP resources 缓存、描述、工具化
└── transport/       stdio / Streamable HTTP transport
```

| 代表文件 | 作用 |
|----------|------|
| `McpClient.java` | MCP 客户端。 |
| `McpServerManager.java` | MCP server 生命周期管理。 |
| `McpServer.java` / `McpServerStatus.java` | MCP server 状态模型。 |
| `McpConfigLoader.java` | 用户级/项目级 MCP 配置合并加载。 |
| `StdioTransport.java` | stdio MCP transport。 |
| `StreamableHttpTransport.java` | Streamable HTTP MCP transport。 |

### 8.12 `memory/`

短期记忆、长期记忆、上下文压缩、检索。

| 代表文件 | 作用 |
|----------|------|
| `MemoryManager.java` | 记忆管理入口。 |
| `LongTermMemory.java` | 长期记忆。 |
| `ConversationHistoryCompactor.java` | conversationHistory 压缩。 |
| `ContextCompressor.java` | 上下文压缩。 |
| `TokenBudget.java` | token 预算。 |
| `MemoryRetriever.java` | 记忆检索。 |

### 8.13 `plan/`

Plan-and-Execute 的计划模型和规划器。

| 文件 | 作用 |
|------|------|
| `Planner.java` | 生成执行计划。 |
| `ExecutionPlan.java` | 执行计划模型。 |
| `Task.java` | 计划任务节点。 |

### 8.14 `policy/`

路径、命令、安全审计。

| 文件 | 作用 |
|------|------|
| `PathGuard.java` | 限制文件访问在项目根内。 |
| `CommandGuard.java` | 命令安全辅助黑名单。 |
| `AuditLog.java` | 安全审计日志。 |
| `PolicyException.java` | 策略异常。 |

### 8.15 `prompt/`

系统提示词组装和项目记忆加载。

| 文件 | 作用 |
|------|------|
| `PromptAssembler.java` | 组装 system prompt。 |
| `PromptContext.java` | prompt 上下文对象。 |
| `PromptRepository.java` | prompts 资源读取。 |
| `PromptMode.java` | prompt 模式。 |
| `ProjectMemoryLoader.java` | 加载 `PAI.md` 等项目记忆。 |

### 8.16 `rag/`

代码索引、chunk、向量存储、语义检索。

| 代表文件 | 作用 |
|----------|------|
| `CodeIndex.java` | 代码索引入口。 |
| `CodeChunker.java` | 代码切片。 |
| `CodeRetriever.java` | 代码语义检索。 |
| `VectorStore.java` | 向量存储。 |
| `EmbeddingClient.java` | embedding 客户端。 |
| `SearchResultFormatter.java` | 检索结果格式化。 |

### 8.17 `render/`

渲染层，包含 plain 和 inline TUI 渲染。

```text
render/
├── Renderer.java
├── PlainRenderer.java
├── RendererFactory.java
├── StatusInfo.java
└── inline/
```

| 代表文件 | 作用 |
|----------|------|
| `Renderer.java` | 渲染接口。 |
| `PlainRenderer.java` | 普通文本渲染。 |
| `RendererFactory.java` | 渲染器创建。 |
| `inline/InlineRenderer.java` | JLine inline 渲染核心。 |
| `inline/BottomStatusBar.java` | 底部状态栏。 |
| `inline/InlineActivityDisplay.java` | live thinking / activity 展示。 |
| `inline/InlineApprovalPrompter.java` | inline 审批提示。 |
| `inline/InlineDiffRenderer.java` | diff 渲染。 |
| `inline/SlashPalette.java` | slash 命令面板。 |

### 8.18 `runtime/`

无头 Runtime API、取消机制、durable task。

```text
runtime/
├── api/
├── task/
├── CancellationContext.java
└── CancellationToken.java
```

| 代表文件 | 作用 |
|----------|------|
| `api/RuntimeApiServer.java` | 内嵌 HTTP/SSE Runtime API server。 |
| `api/RuntimeEvent.java` | Runtime 事件模型。 |
| `api/RuntimeThreadStore.java` | Runtime 线程/任务存储。 |
| `task/DurableTaskManager.java` | 持久任务管理。 |
| `task/TaskRunner.java` | 任务运行器。 |
| `task/TaskStatus.java` | 任务状态枚举。 |

### 8.19 `skill/`

Skill 注册、加载、索引、上下文缓冲。

| 文件 | 作用 |
|------|------|
| `SkillRegistry.java` | Skill 注册和查询。 |
| `Skill.java` | Skill 模型。 |
| `SkillFrontmatterParser.java` | 解析 Skill frontmatter。 |
| `SkillIndexFormatter.java` | system prompt 中 Skill 索引格式化。 |
| `SkillContextBuffer.java` | load_skill 后的上下文缓冲。 |
| `SkillStateStore.java` | Skill 状态持久化。 |
| `SkillBuiltinExtractor.java` | 内置 Skill 提取。 |

### 8.20 `snapshot/`

Side-Git 快照和恢复。

| 文件 | 作用 |
|------|------|
| `SnapshotService.java` | 快照服务入口。 |
| `SideGitManager.java` | side git 管理。 |
| `TurnSnapshot.java` | 单轮快照模型。 |
| `RestoreResult.java` | 恢复结果。 |
| `SnapshotConfig.java` / `SnapshotPhase.java` | 快照配置和阶段。 |

### 8.21 `tool/`

内置工具注册和代码搜索工具。

| 文件 | 作用 |
|------|------|
| `ToolRegistry.java` | 内置工具注册和执行。 |
| `ToolOutput.java` | 工具输出模型。 |
| `CodeSearchEngine.java` | 代码搜索接口。 |
| `RipgrepCodeSearchEngine.java` | rg 搜索实现。 |
| `JavaCodeSearchEngine.java` | Java fallback 搜索实现。 |

### 8.22 `tui/`

Lanterna 旧 TUI 组件。

| 路径 | 作用 |
|------|------|
| `TuiBootstrap.java` | TUI 启动。 |
| `LanternaRenderer.java` | Lanterna 渲染器。 |
| `pane/` | TUI 面板组件。 |
| `highlight/` | 代码高亮。 |
| `history/` | TUI 会话快照。 |
| `hitl/` | TUI 审批处理。 |
| `config/` | TUI 配置面板。 |

### 8.23 `util/`

通用工具。

| 文件 | 作用 |
|------|------|
| `AnsiStyle.java` | ANSI 样式。 |
| `TerminalMarkdownRenderer.java` | 终端 Markdown 渲染。 |
| `JiebaSegmenterFactory.java` | Jieba 分词工厂。 |

### 8.24 `web/`

联网搜索、网页抓取、HTML 提取。

| 代表文件 | 作用 |
|----------|------|
| `SearchProvider.java` | 搜索 provider 接口。 |
| `SearchProviderFactory.java` | 搜索 provider 创建。 |
| `ZhipuSearchProvider.java` | 智谱搜索。 |
| `SerpApiSearchProvider.java` | SerpApi 搜索。 |
| `SearxngSearchProvider.java` | SearxNG 搜索。 |
| `WebFetcher.java` | 网页 fetch。 |
| `HtmlExtractor.java` | HTML 正文提取。 |
| `NetworkPolicy.java` | 网络访问策略。 |

### 8.25 `wechat/`

微信 iLink 通道。

| 代表文件 | 作用 |
|----------|------|
| `WechatCommandMain.java` | 微信命令入口。 |
| `WechatQrLogin.java` | 二维码登录。 |
| `IlinkClient.java` | iLink 客户端。 |
| `WechatMessageLoop.java` | 消息轮询循环。 |
| `WechatAgentSession.java` | 微信通道 Agent 会话。 |
| `WechatPolicyDecider.java` | 微信通道权限策略。 |
| `WechatChannelLock.java` | 单实例文件锁。 |
| `WechatToolRegistry.java` | 微信通道工具注册。 |

---

## 9. src/main/resources

```text
src/main/resources/
├── logback.xml
├── prompts/
│   ├── approvals/
│   ├── context/
│   ├── modes/
│   ├── personalities/
│   ├── base.md
│   └── handoff.md
└── skills/
    ├── research-source/
    │   └── SKILL.md
    └── web-access/
        ├── SKILL.md
        └── references/
            ├── cdp-cheatsheet.md
            └── site-patterns/
```

| 路径 | 作用 |
|------|------|
| `logback.xml` | 日志配置。 |
| `prompts/base.md` | 基础 system prompt。 |
| `prompts/handoff.md` | handoff 提示词。 |
| `prompts/approvals/` | 审批模式提示词。 |
| `prompts/context/context-management.md` | 上下文管理提示词。 |
| `prompts/modes/` | agent、planner、team 等模式提示词。 |
| `prompts/personalities/calm.md` | 个性提示词。 |
| `skills/web-access/SKILL.md` | 内置联网访问 Skill。 |
| `skills/web-access/references/cdp-cheatsheet.md` | CDP 速查。 |
| `skills/web-access/references/site-patterns/` | GitHub、知乎、小红书等站点访问模式。 |
| `skills/research-source/SKILL.md` | 研究来源类 Skill。 |

---

## 10. src/test

```text
src/test/
├── java/com/paicli/
│   ├── agent/
│   ├── browser/
│   ├── cli/
│   ├── context/
│   ├── hitl/
│   ├── image/
│   ├── llm/
│   ├── lsp/
│   ├── mcp/
│   ├── memory/
│   ├── plan/
│   ├── policy/
│   ├── prompt/
│   ├── rag/
│   ├── render/
│   ├── runtime/
│   ├── skill/
│   ├── snapshot/
│   ├── tool/
│   ├── tui/
│   ├── util/
│   ├── web/
│   └── wechat/
└── resources/
    ├── code-search/golden-set.json
    └── rag/SampleService.java
```

测试目录基本按 `src/main/java/com/paicli/` 的包结构镜像组织。

| 路径 | 作用 |
|------|------|
| `agent/` | ReAct、Plan、Multi-Agent 测试。 |
| `browser/` | 浏览器连接和策略测试。 |
| `cli/` | CLI 参数、命令、补全、高亮、会话测试。 |
| `hitl/` | 人工审批和权限测试。 |
| `mcp/` | MCP client/server/transport/resource 测试。 |
| `memory/` | 长短期记忆、压缩、token 预算测试。 |
| `rag/` | 代码索引、检索、向量存储测试。 |
| `render/` | Plain/inline 渲染测试。 |
| `runtime/` | Runtime API 和 durable task 测试。 |
| `skill/` | Skill 解析、注册、加载测试。 |
| `tool/` | 内置工具和 edit_file 测试。 |
| `wechat/` | 微信通道登录、消息、权限、锁测试。 |
| `resources/code-search/golden-set.json` | 代码搜索黄金集测试数据。 |
| `resources/rag/SampleService.java` | RAG 测试样例源码。 |

---

## 11. tools 工具目录

```text
tools/
├── redfox-dashboard/
│   └── generate_ai_dashboard.py
└── research-channel-probe.ps1
```

| 文件 | 作用 |
|------|------|
| `redfox-dashboard/generate_ai_dashboard.py` | 生成 AI dashboard 的实验脚本。 |
| `research-channel-probe.ps1` | 研究渠道探测脚本。 |

---

## 12. 阅读入口建议

如果是新 Agent 或新开发者，建议按顺序阅读：

```text
1. AGENTS.md
2. docs/specs/README.md
3. docs/specs/agent-governance.md
4. 按任务读取 docs/specs/ 下对应主题规范
5. 对应 PRD / Feature Spec / 设计 / Phase / 开发记录
6. README.md
7. 相关源码、测试与 docs/reference/ 实现参考
8. docs/project-structure-guide.md
```

如果是查具体能力：

```text
CLI 命令：src/main/java/com/paicli/cli/
Agent 主循环：src/main/java/com/paicli/agent/
工具系统：src/main/java/com/paicli/tool/
MCP：src/main/java/com/paicli/mcp/
Memory：src/main/java/com/paicli/memory/
RAG：src/main/java/com/paicli/rag/
渲染/TUI：src/main/java/com/paicli/render/ 和 tui/
Runtime API：src/main/java/com/paicli/runtime/
Skill：src/main/java/com/paicli/skill/ 和 src/main/resources/skills/
微信通道：src/main/java/com/paicli/wechat/
```

如果是继续一个正在进行的任务，建议按以下顺序阅读：

```text
1. AGENTS.md
2. docs/specs/README.md 及当前模式对应的主题规范
3. 对应 PRD / Feature Spec / 设计 / Phase
4. docs/06-development-records/ 下对应日期和主题的开发记录
5. 相关代码差异和 docs/reference/ 实现参考
6. docs/07-reference-materials/（仅在需要背景或对标资料时）
```
