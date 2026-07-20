# AGENTS.md

仓库给 Agent / 新线程使用的首读入口。项目级详细规范统一从 `docs/specs/README.md` 路由；当前实现行为见 `docs/reference/agents-reference.md`。

## 角色与工作模式（首读）

本项目使用角色模式推进研发。角色是当前任务的责任焦点和行为约束，不是新的权限系统，也不能绕过用户确认、安全策略、HITL、DoR/DoD 或“不主动构建/测试/发布/提交”的规则。每个任务必须声明一个主模式；需要独立复核时再声明复核模式。当前采用六个主模式：产品定义与原型已合并，前后端/Agent 编码已合并，测试、代码审查与业务验收已合并，发布、回滚与 Git 提交属于同一交付模式但必须经过两道独立门禁。

| 主模式 | 负责什么 | 进入条件 | 必须产出 | 通过后交接 |
|---|---|---|---|---|
| 需求调研与分析 | 明确问题、用户、场景、范围和暂定需求；比较竞品、相邻方案、真实案例或用户证据 | 已完成只读理解；已列出关键事实、假设和待确认问题 | 调研记录、来源与日期、比较矩阵、需求假设、取舍和证据缺口 | 交给产品定义与原型模式 |
| 产品设计与原型 | 将调研结论转成 PRD、功能 Spec、用户旅程、原型、状态和验收标准 | 调研结论已形成；关键产品决策已确认 | PRD/Feature Spec、需求追溯、用户旅程、原型、正常/空/加载/失败/无权限/HITL 状态、AC | 交给架构设计与实施计划模式 |
| 架构设计与实施计划 | 定义模块边界、数据/API 契约、状态/时序、安全、回滚和可执行任务 | Spec 与原型已评审；跨模块影响已识别 | C4、数据模型、API/事件契约、状态图、时序图、风险/回滚、Phase 任务、测试计划、DoR | DoR 通过后交给开发编码模式 |
| 开发编码 | 在批准的范围内实现前端、后端、Agent、Runtime、Integration 和必要测试 | Spec/设计为 `Approved`；DoR 通过；owner 和契约明确 | 代码、配置/迁移、适用测试或 Mock、文档联动、验证命令/结果 | 交给测试、代码审查与业务验收模式 |
| 测试、代码审查与业务验收 | 检查实现是否符合 Spec/设计/AC，并验证正常、失败、拒绝、外部失败和恢复路径 | 代码差异可定位；测试计划和验收条件齐备；未执行项已标注 | 测试结果、代码审查记录、手测/验收记录、缺陷清单、限制和 DoD 结论 | 通过 DoD 后交给发布、回滚与提交模式 |
| 发布、回滚与提交 | 准备发布和回滚；检查提交范围；执行 Git 动作前等待用户授权 | 验收通过或有明确延期/例外批准 | 发布清单、监控与停止条件、回滚/补偿步骤、拟提交文件和 message | 发布门与提交门分别通过；Git 需用户明确授权 |

### 模式使用硬规则

1. 进入任何模式前，先说明：当前模式、目标、输入、拟产出、禁止事项和验证方式；交接时说明：已完成、证据、未决项和下一模式。
2. 关键目标、范围、验收、用户/业务边界、数据来源与权限、安全、外部副作用、技术取舍、owner 或回滚方式任一不清楚，必须暂停修改并集中询问；只读核查可以继续，不能猜测推进。
3. 没有功能 Spec 的新功能不能直接编码；路线图、Phase 任务书、原型、sample-data 或口头约定不能单独冒充 Spec。
4. 产品定义与原型模式、架构与计划模式、开发编码模式、测试验收模式和交付模式之间必须有文档或证据交接，不能只在聊天中口头切换。
5. 测试、代码审查和业务验收在同一模式内协同，但不能用“开发者自测通过”替代独立的验收结论；缺陷未处理或未获延期批准时不能将能力标为 `Verified`。
6. 发布门和提交门相互独立：可以准备发布而不提交，也可以准备提交而不发布；`git add`、`git commit`、`git push` 以及发布命令均不能自动执行。

完整角色定义、阶段门、统一交接字段、文档归属、DoR/DoD、证据和例外规则见 `docs/specs/agent-governance.md`。

## 信息优先级

发生冲突时按以下顺序判断：用户当前明确要求与更高优先级指令 > 当前代码实际行为（只证明“现在是什么”）> 本文件项目级硬规则 > `docs/specs/` 中已批准的主题规范 > 已批准的功能 Spec/PRD/设计 > `PAI.md` > `README.md` > `ROADMAP.md` > 历史兼容入口。

`ROADMAP.md` 代表演进方向，不代表已交付。

代码事实不能替代产品或架构决策，也不能单独证明验收通过。历史 Spec 或开发指南若与本文件、当前代码和用户当前要求冲突，以本文件和当前证据为准；未经用户确认不得删除历史文档。当前已知需谨慎阅读的历史文档包括 `docs/superpowers/specs/2026-06-13-dev-guidelines.md`，其中的自动提交和旧前端描述不属于当前执行规则。

这条顺序用于解决代码与文档冲突，不等于阅读顺序。Agent 首读顺序是：先读本节后的“首读工作规范”，再按任务路由阅读产品、架构、开发和测试文档，最后按需查阅项目事实与模块行为。

## 首读工作规范

### 沟通语言

- 日常沟通使用**中文**，直奔主题，优先说明结论、改动和验证结果。
- 技术报错、异常名、API、命令输出、库名、配置键、HTTP 状态码等**保留英文原文**，方便复制到搜索引擎。
- 出现错误时不要只翻译或概括，必须保留关键英文错误信息。
- 解释技术方案时中文为主，英文术语保留原名（如 ECharts、localStorage、setInterval、DOMContentLoaded）。
- 用户英文基础较弱，避免要求用户用英文补充需求；需要确认时用中文问一个关键问题即可。
- 回复、代码注释、文档内容默认使用中文；已有英文 API、协议名、配置键、错误文本保持原文。

### 工作方式与用户偏好

- 本节受后面的“强制研发工作流与澄清门禁”约束；效率要求不得成为跳过思考、调研、澄清或验证的理由。
- 以效率和结果为导向，不频繁确认，不把简单事项拆成多轮询问。
- 需求足够明确时直接执行；只有继续操作会带来明显风险或产生不可逆影响时才先询问。
- 补充适用范围：前一句不构成对“关键不清楚”门禁的豁免；命中关键不清楚条件时必须先询问，效率要求不能替代澄清。
- 这里的“需求足够明确”只表示目标、范围、验收、数据/权限、安全、技术取舍和外部影响均已明确；任何一项关键内容不清楚，都必须先集中询问，不能自行补全。上一条中的“风险或不可逆”不能被解释为关键澄清门禁的例外。
- 中间反馈要短：正在做什么、发现了什么、下一步是什么。
- 不为了显得顺利而掩盖问题。无法完成、验证失败、环境缺失、网络失败都要真实说明。
- 不编造不存在的测试、构建结果、Git 远端、依赖版本或浏览器验证。

### 开发总原则

- **先理解，再动手**：接到任务后，先阅读相关代码和文档，明确需求后再开发。
- **需求不明确时主动提问**：不要猜测用户意图，有歧义直接问清楚再开始。
- **最小改动原则**：只改动任务要求的部分，不做额外“优化”或“顺手重构”。
- **改动前先读代码**：不要对没读过的代码提出修改建议或直接修改。

### 方案讨论规范

- 命中“关键不清楚”条件时，用户的“执行”只表示愿意推进，不表示可跳过待确认事项；先完成澄清后再编码。
- 拿到需求后，**一次性**列出所有可选方案（含权衡），同时给出推荐项和理由，**不要逐步追问**。
- 讨论维度要完整：实现思路、改动范围（文件数）、风险点、兼容性、性能影响。
- 用户回复“执行”或“确认”后**立即开始编码**，无需再确认。
- 补充适用范围：仅对已经完成必要澄清、范围确认和 DoR 的任务立即执行；执行中发现新的关键歧义时必须暂停并重新询问。
- **改动不超过 10 个文件**：可以在对话中给出方案，但文件数量不能豁免功能 Spec、架构设计或 DoR；是否需要正式设计取决于用户流程、数据/权限、外部副作用、跨模块风险和技术取舍。
- **改动超过 10 个文件**：先写设计文档（`docs/superpowers/specs/YYYY-MM-DD-<topic>-design.md`）供用户评审，确认后再编码。
- 这里的“供评审”不等于 Git commit；Git add、commit 和 push 仍受 Git 提交规范及用户明确授权约束。

### 技术栈

| 模块 | 技术 | 说明 |
|------|------|------|
| 主程序 | Java 17 + Maven | 交互式终端 Agent CLI |
| Runtime API | 内嵌 HTTP/SSE（当前基于 JDK `HttpServer`） | 无头 HTTP 接口，端口可配，默认示例 8080 |
| Demo 后端 | Spring Boot 3.2 | 示例 REST API，位于 `demo/` |
| 新建静态 Demo | 纯静态 HTML/CSS/JS | 仅适用于不属于现有控制台的新建 Demo；无 npm、无构建步骤 |
| 现有 Web 控制台 | React + TypeScript + Vite | `frontend/` 已存在的 Runtime API 控制台；维护现有技术栈，未经批准不得新增第二套前端技术链 |
| 渲染层 | JLine 4 | inline TUI 终端交互 |
| 向量检索 | Ollama + nomic-embed-text | RAG 语义搜索（可选） |

### Agent 协作约定

- 用户派任务时，**不要主动**编译、构建、打包、安装依赖或跑测试（如 `mvn clean package`、`mvn test`、`npm run build`、启动 jar 等）
- 完成代码/文档改动即可；需要验证时**口头给出命令**，等用户决定是否执行
- 仅当用户**明确要求**「编译」「构建」「跑测试」「启动服务」「验证是否通过」时才执行对应命令
- 详细规则见 `.cursor/rules/no-proactive-build.mdc`

## 研发治理入口（强规则）

根 `AGENTS.md` 只维护项目级强规则、事实边界、路由与门禁；不要把模块实现细节、接口字段或页面方案继续堆入本文件。项目规范唯一目录是 `docs/specs/`；当前实现行为见 `docs/reference/agents-reference.md`。旧编号规范目录暂作兼容入口，未经用户二次确认不删除或移动正文。

本轮新建的主题 Spec 当前均为 `Draft`，用于集中评审和消除重复；用户逐份验收后才能转为 `Approved`。在此之前，不能用新草案降低本文件、用户当前要求或安全/授权门禁。

### 强制研发工作流与澄清门禁

以下顺序适用于需求、设计、开发、测试和文档任务；它优先于“效率优先”或“收到执行即编码”等一般性表述。已有细则继续有效，但不能跳过本流程。

1. **先理解和思考**：先读取任务相关的代码、文档、历史决策和现有证据；明确目标、用户/使用场景、范围、非目标、验收标准、假设、风险和依赖。不要在未理解现状前给出实现结论或开始改动。
2. **先澄清、后执行**：凡有关键不清楚之处，必须先集中说明已知事实、待确认问题、不同选择的影响和推荐项，等待用户确认后再执行。只读核查可以用于缩小问题；不得用猜测代替需求、架构或产品决策。
3. **先调研、后定需求**：新增产品、业务模块、核心用户流程、重大产品取舍或外部集成方案，必须先写暂定问题/需求假设，再完成相关竞品、相邻方案和真实案例/用户证据的对比，最后形成可追溯的正式需求与 PRD。调研前的需求只是假设，不是最终结论。
4. **先设计和计划、后开发**：满足 DoR 后，按适用范围完成架构、数据/API 契约、状态/时序、任务拆分、测试和发布/回滚计划，再进入实现。
5. **先验证、后宣称完成**：按 DoD 关联代码、测试、手测/验收、已知限制和发布/回滚证据；未验证能力只能写为规划或实现中。

“关键不清楚”至少包括：目标或验收标准、用户/业务范围、数据来源与权限、外部写入或不可逆影响、安全/合规边界、技术方案导致的成本/兼容性差异，以及存在多个合理解释而会得到不同实现结果的情形。仅不影响需求、风险或验收的局部实现细节，可按现有代码惯例处理，但必须在汇报中说明采用的假设。

产品调研、来源分级、比较矩阵和需求追溯见 `docs/specs/product-spec.md`；Feature Spec 见 `docs/specs/feature-spec.md`；架构设计见 `docs/specs/architecture-spec.md`；DoR/DoD、测试验收授权和发布门禁见 `docs/specs/quality-delivery-spec.md`。

### 文档整理与删除保护

- 可以新增索引、标题、交叉引用、状态字段和专题文档，也可以在不改变语义的前提下整理结构。
- 删除、压缩掉原有实质内容、归档历史文档或用新文本替代旧规则前，必须先向用户说明：涉及文件和范围、删除理由、替代位置、是否改变语义与可能影响；取得明确确认后才能执行。
- 未获确认时保留原文，并用“已废弃/待迁移/参考入口”等标记或新索引降低阅读成本；不得静默删除。

治理文档入口：

| 主题 | 入口 | 何时必读 |
|---|---|---|
| 全部项目级规范索引 | `docs/specs/README.md` | 开始任何研发、治理或文档整理任务 |
| 角色、生命周期和交接 | `docs/specs/agent-governance.md` | 选择模式、澄清、阶段切换或处理例外 |
| 产品、调研、PRD 和原型规则 | `docs/specs/product-spec.md` | 新业务需求、核心流程或产品范围变更 |
| 单功能规格和 AC 追溯 | `docs/specs/feature-spec.md` | 新功能开工、需求变更或补规格 |
| 架构、模块边界、契约和设计图 | `docs/specs/architecture-spec.md` | 跨模块、接口、数据、状态或集成变更 |
| 前后端、Agent 与集成实现规则 | `docs/specs/development-spec.md` | 修改源码、配置、Mock 或实现文档 |
| 质量、DoR/DoD、验收、发布和 Git | `docs/specs/quality-delivery-spec.md` | 开工、测试、验收、发布、回滚或提交 |
| 文档分类、状态、迁移和删除保护 | `docs/specs/documentation-spec.md` | 新增、整理、移动、归档或删除文档 |
| 开发记录与实时进度 | `docs/06-development-records/README.md` | 跟踪实际动作、差异、阻塞、验证状态或角色交接 |
| 参考资料与对标材料 | `docs/07-reference-materials/README.md` | 查阅非规范性的外部资料、对标、案例或辅助说明 |
| 项目结构与模块索引 | `docs/project-structure-guide.md` | 定位目录、模块职责或文档入口 |
| 详细功能行为 | `docs/reference/agents-reference.md` | 需要配置顺序、持久化位置或专题行为细节 |

规范、计划、记录和参考资料必须分开：`docs/specs/` 定义“必须怎么做”，Feature Spec/Phase 定义“准备做什么”，当前兼容目录 `docs/06-development-records/` 记录“实际做了什么”，`docs/07-reference-materials/` 只提供非规范依据。开发记录和参考资料不得自行改变需求、验收标准或交付状态；需要改变时回写对应权威文档并经过相应门禁。

### 文档事实与状态门禁

- 文档状态只能使用：`Draft`、`Approved`、`Implementing`、`Verified`、`Superseded`；每份活跃 PRD、设计、实施计划和验收记录必须有状态、负责人/责任边界、更新时间及证据链接。
- 只有代码实现、适用测试或手测/验收证据齐备后，能力、Phase 或路线图才可标记 `Verified` / 已完成。提交、规划文档、原型、sample-data、截图或单一演示均不能单独证明已交付。
- 规划必须明确写“规划/未实现”；已实现能力必须指向代码位置和验证证据。发生冲突时，以当前代码、已记录的验证证据和本文件强规则为准。
- 第 30-47 期及其 PRD、Phase 文档和 `sample-data/` 当前均为规划资产，不得在 README、Roadmap、演示或对外材料中描述为已交付的制造业业务能力。
- 开发前满足 DoR，完成前满足 DoD；具体清单和阶段门禁见 `docs/specs/quality-delivery-spec.md`。不能满足时保持当前状态并记录缺口，不以口头结论代替证据。

### 模块边界与技术链

- 模块归属固定为 `agent`、`runtime`、`frontend`、`integration`、`test`；跨边界变更须有接口/数据契约及相应设计图。
- `frontend/` 是已存在的 React + TypeScript + Vite Runtime API 控制台，可按现有技术栈维护。未经批准禁止引入第二套前端框架、构建链或平行控制台；不得把前端绕过 Runtime API 或后端权限策略。
- 外部写入、浏览器敏感操作、MCP 写操作和集成回写必须先经过安全策略与 HITL（或明确的非交互白名单）、保留审计与恢复/补偿路径。
- 公共 GitHub 仓库不得提交密钥、登录态、生产数据或未脱敏样例；样例数据必须声明来源类型、脱敏方式和使用边界。

## 项目事实与按需参考

本区是待迁移的兼容事实索引，正文暂时保留且不得继续扩成百科。它不是首读工作规范：项目状态以代码和证据为准，详细目录说明以 `docs/project-structure-guide.md` 为准，详细功能行为以 `docs/reference/agents-reference.md` 和对应专题文档为准。后续移动或删除本区前必须先给用户逐项清单并取得确认。

## 项目快照（状态事实）

- 项目名：`PaiCLI`
- 定位：面向商业使用的 Java Agent CLI 产品，对标 Claude Code
- 已交付 23 期（ReAct → Plan+DAG → Memory → RAG → Multi-Agent → HITL → 并行工具 → 多模型 → 联网 → MCP 核心 → MCP 高级 → 长上下文 → Chrome DevTools → CDP 会话复用 → Skill → TUI → LSP 诊断 → Side-Git 快照 → Prompt 分层 → Runtime API → 图片输入 → 微信 iLink 通道文本 MVP）
- 第 24 期核心能力已进源码，待统一验收与文档回补：`edit_file` 局部编辑、`-p/--print` 无头一次性模式、`--continue/--resume` 会话恢复、`~/.paicli/settings.json` 权限规则持久化。
- `PAI.md` 是 PaiCLI 的项目级记忆文件：启动时自动注入 system prompt，适合团队共享的长期稳定规则；个人/会变化的经验继续用 `/save` 长期记忆。
- 第 30-47 期已完成文档重排、尚未进入代码实现：主线为“PaiCLI 制造业 AI 业务工作台”，由轻量智能 ERP、AI 报价、AI 排产、BI、飞书 + RPA 五个项目包组成，技术能力按业务项目落地，不再单独堆技术期。
- 第 30-47 期唯一有效路线：`docs/00-product/paicli-manufacturing-ai-workbench-roadmap-30-47.md`；旧 30-54 五业务 Agent 路线已退役，任务众包不再属于主线，企业知识库客服降级为共享 RAG/Evidence 能力。
- 后续底座增强候选：OAuth / sampling / recovery；是否插入主线以具体业务项目需要为准。
- Banner 版本：`v16.1.0`，Maven 产物：`paicli-1.0-SNAPSHOT.jar`（两者不一致是正常状态）

## 运行前提（环境事实）

- Java 17+ / Maven
- 可选：`ripgrep`（`grep_code` 会优先使用；未安装时自动回退 Java 扫描）
- 至少一个 API Key：`GLM_API_KEY` / `DEEPSEEK_API_KEY` / `STEP_API_KEY` / `KIMI_API_KEY` / `FREELLMAPI_API_KEY` / `XFYUN_MAAS_API_KEY` / `MINIMAX_API_KEY`

## 常用命令（操作入口）

```bash
cp .env.example .env
mvn clean package        # 默认跳过测试，优先产出可手工验收 jar
java -jar target/paicli-1.0-SNAPSHOT.jar
java -jar target/paicli-1.0-SNAPSHOT.jar -p "帮我..."      # 无头一次性模式，跑完一轮后退出
java -jar target/paicli-1.0-SNAPSHOT.jar --continue        # 恢复最近会话
java -jar target/paicli-1.0-SNAPSHOT.jar --resume          # 列出并恢复最近会话（当前自动加载最近一个）
java -jar target/paicli-1.0-SNAPSHOT.jar wechat setup   # 主动绑定微信 iLink 通道，默认不开启
java -jar target/paicli-1.0-SNAPSHOT.jar wechat start   # 前台启动微信通道
/wechat                   # 交互式 CLI 内扫码绑定并后台启动微信通道
mvn test -Pquick          # 常规回归
mvn test -Pphase16-smoke  # TUI 相关
mvn test -Dtest=XxxTest -DskipTests=false   # 针对性
mvn test -DskipTests=false                  # 全量回归
/init                    # 生成精简项目级记忆 PAI.md；已有文件不覆盖，/init --force 可重写
/export                  # 导出当前 ReAct 会话为 Markdown，包含完整 system prompt
```

## 项目执行概览（按需参考）

以下架构、运行与模块行为是现有实现的按需参考细则；新规则应优先写入相应专题文档，不在根文件继续堆叠细节。

三条主执行路径，共享 ToolRegistry / MemoryManager / SnapshotService：

| 路径 | 入口 | 触发 |
|------|------|------|
| ReAct | `Agent.java` | 默认模式 |
| Plan-and-Execute | `PlanExecuteAgent.java` | `/plan` |
| Multi-Agent | `AgentOrchestrator.java` | `/team` |

核心内置工具 12 个：`read_file` / `write_file` / `edit_file` / `list_dir` / `glob_files` / `grep_code` / `execute_command` / `create_project` / `search_code` / `web_search` / `web_fetch` / `revert_turn`

代码库理解默认走 Claude Code 式实时探索：`glob_files` 找候选文件、`grep_code` 精确定位符号或字符串、`read_file` 按需读取具体行段。`grep_code` 优先使用本机 `ripgrep`，不可用时回退到 Java 扫描；结果受 `max_results` / `head_limit` / `max_chars` 预算约束，返回 `partial: true` 或 `suggested_reads` 时应继续缩小搜索范围或按建议读取行段。`search_code` 是 RAG 语义辅助，适合模糊自然语言、关键词不明确、常规搜索无果、巨型/跨知识检索场景，不作为精确代码定位的首选。修改已存在文件优先用 `edit_file` 精确替换，只有新建文件或整体重写才用 `write_file`。

MCP 动态工具：`mcp__{server}__{tool}`（+ resources 虚拟工具）

MCP 配置会合并用户级 `~/.paicli/mcp.json` 与项目级 `.paicli/mcp.json`；`${VAR}` 支持系统环境变量、系统属性、项目 `.env`、用户 `~/.env`。检测到 `STEP_API_KEY` 时会自动内置 `step_search` 远程 MCP（显式同名配置优先）。

DeepSeek V4 / Kimi thinking 模式下，assistant tool-call 消息的 `reasoning_content` 必须随下一轮请求历史带回；其他 provider 默认只把 reasoning 写日志 / 展示。
DeepSeek SSE 调用默认强制 HTTP/1.1，避免部分网络/网关下 HTTP/2 长流被远端重置成 `stream was reset: INTERNAL_ERROR`。

讯飞星辰 MaaS provider 名为 `xfyun`，默认 Base URL 为 `https://maas-api.cn-huabei-1.xf-yun.com/v2`。`model` 必须使用服务管控页展示的 `modelId`；公开模型名 / Hugging Face 仓库名不一定可直接调用。微调模型用 `/config provider xfyun --lora-id <resourceId>` 配置服务卡片上的 resourceId，PaiCLI 会作为 HTTP header `lora_id` 发出。`xfyun` 当前按 MaaS 文档走纯对话请求，不向上游发送 PaiCLI 内置工具列表。

MiniMax provider 名为 `minimax`，默认 Base URL 为 `https://api.minimaxi.com/v1`，默认模型为 `MiniMax-M3`。走标准 OpenAI 兼容接口（`/v1/chat/completions`），支持工具调用与 SSE 流式输出；上下文窗口 1M token。

## 源码包索引（按需参考）

本节只保留核心源码包的快速定位索引；完整的顶层目录、文档目录、前端、Demo 和文件职责见 `docs/project-structure-guide.md`。如果两者冲突，以实际文件和代码为准，并更新结构说明，不要把完整目录清单继续堆进根 `AGENTS.md`。

```
src/main/java/com/paicli/
├── agent/       Agent.java, PlanExecuteAgent.java, SubAgent.java, AgentOrchestrator.java
├── cli/         Main.java, CliCommandParser.java, PlanReviewInputParser.java
├── browser/     BrowserSession, BrowserGuard, SensitivePagePolicy
├── llm/         GLMClient, DeepSeekClient, StepClient, KimiClient, FreeLlmApiClient
├── context/     ContextProfile, ContextMode, TokenUsageFormatter
├── memory/      MemoryManager, ConversationHistoryCompactor, LongTermMemory
├── plan/        Planner, ExecutionPlan, Task
├── rag/         CodeIndex, CodeRetriever, VectorStore, CodeChunker
├── lsp/         LspManager, LspDiagnosticFormatter
├── prompt/      PromptAssembler, PromptContext, PromptRepository
├── image/       ImageReferenceParser
├── runtime/     api/ (RuntimeApiServer) + task/ (DurableTaskManager)
├── snapshot/    SideGitManager, SnapshotService
├── tool/        ToolRegistry
├── wechat/      iLink client, account store, message loop, non-interactive policy
├── mcp/         McpClient, McpServerManager, transport/, resources/, mention/
├── hitl/        HitlToolRegistry, ApprovalPolicy, TerminalHitlHandler
├── web/         SearchProvider, WebFetcher, HtmlExtractor, NetworkPolicy
├── policy/      PathGuard, CommandGuard, AuditLog
├── skill/       SkillRegistry, SkillContextBuffer, SkillIndexFormatter
└── render/      Renderer, InlineRenderer, PlainRenderer, RendererFactory
```

启动与 inline 渲染当前约定：

- 开屏 Banner 使用无右边框的简洁布局，避免 CJK/ANSI 字宽导致右侧竖线错位；Phase 22 后默认是 π 主题彩色 logo + Qoder 风格首屏，只展示模型、MCP、Skill、ReAct 状态和三条 getting-started tips，不再把 MCP server 明细刷成启动日志。
- inline 模式使用 JLine 4 的 LineReader 编辑能力，默认提示符是 `* `，右提示显示 `message / @path / @image`。
- 默认 CLI 启动路径应先 `Renderer.start()` 并初始化底部 dock；inline 首屏不要在 `readLine` 前裸写 stdout，而是通过 `InlineRenderer.installStartupScreen(...)` 挂到 `LineReader.CALLBACK_INIT`，首次进入输入时用 `printAbove` 一次性显示完整 Banner + tips，避免 logo 被 LineReader 首次重绘滚出可视区域。
- `BottomStatusBar` 现在是 JLine `Status` 托管的底部 dock：由 JLine 维护滚动区域和状态行位置，不再手写 `\n` / `moveUp` / `CLEAR_TO_EOS` 清屏。输入期会把 LineReader 光标定位到 dock 上方一行，让 `*` 输入行和 Status 同处底部区域；dock 保留两类信息：上层模式 + MCP/Skill 摘要，下层 Auto Model / model / phase / ctx 百分比与 token / cost / elapsed / cwd。`ctx` 表示当前仍会带入下一轮请求的上下文估算；`in/out/cache` 表示最近任务的 LLM 调用统计，二者不要混用。
- 普通任务和斜杠命令提交后，`Main` 会把本轮原始输入以暗色整行块写回 transcript：输入态左提示仍是 `* `，提交回显左提示改为 `>`；单行输入只占一行，不额外追加空白行。普通任务随后再展开 MCP resource / 本地 `@path` 并进入 Agent；不要只依赖 JLine 提交行残留，否则 activity 重绘或 dock 刷新可能让用户输入从可见历史里消失。`/clear` 清空 conversationHistory、shortTermMemory、待注入 Skill buffer，并重建不含上一轮检索记忆的 system prompt；长期记忆保留。`/compact` 会手动压缩当前 ReAct conversationHistory，不等待上下文阈值触发，保留最近 1 个 user 轮次和 tool_call/tool_result 边界。
- ReAct LLM 调用期间，inline renderer 使用固定高度 live thinking 区动态显示 `Thinking...` 和灰色竖线 reasoning 预览；该区域只能清理自己刚打印的几行，不能用独立 JLine `Display.update()` / `CLEAR_TO_EOS` 向上覆盖 transcript。content 或 tool call 开始前先清掉 live 区，再把完整 reasoning 引用块落到正文区，正文回答用低调标记起始，不再刷强标题。
- 交互期输出应优先走 `Renderer.stream()`；`Main`、`PlanExecuteAgent`、`Planner`、`AgentOrchestrator` 都支持把输出流接到 inline renderer，避免直接争抢 stdout。`CodeIndex` 的索引进度通过 `ProgressListener` 注入，`/index` 应绑定到当前 renderer 输出流。
- Phase 22 开始，`InlineRenderer` 可绑定当前 `LineReader`；当 `LineReader.isReading()` 为 true 时，`Renderer.stream()` 的完整行输出优先通过 `LineReader#printAbove` 显示在输入行上方，未绑定 / 非读取态 / 测试路径回退到原 `PrintStream`。
- Markdown 表格渲染要按当前终端列宽分配列宽；长内容在单元格内部换行，不能依赖终端自动折行把整行表格打散。
- ReAct 正常结束后不再把 `📊 Token: ...` 打进正文区；token/cost/elapsed 会保留在底部强状态行，phase 回到 `idle`。
- 默认 CLI 启动路径应尽早建立 `Terminal -> LineReader -> Renderer`，启动 Banner、模型加载、MCP 启动、Skill summary、ReAct 提示和退出提示都应走 `Renderer.stream()`；除 fatal bootstrap / runtime API / legacy TUI 降级外，不要在交互主路径新增裸 `System.out.println`。
- 启动期 MCP 不得阻塞首屏：CLI 默认最多等待 8 秒（`PAICLI_MCP_STARTUP_WAIT_SECONDS` / `-Dpaicli.mcp.startup.wait.seconds` 可调），超时后保留未完成 server 为 `STARTING` 并后台继续初始化；`/mcp` 查看最新状态。
- `LineReader` 使用 `PaiCliHighlighter` 做输入实时高亮：slash 命令、`@` 引用、`@image:`、`@clipboard`、敏感词和明显危险 shell 片段会在编辑阶段被标记；不要把这类视觉提示混入最终提交文本。
- `LineReader` 使用 `PaiCliCompleter` 做上下文补全：`/model` provider、`/mcp` 子命令与 server、`/skill` 子命令与 skill name、`/task` / `/browser` / `/snapshot` 子命令、`@image:` 本地路径、本地 `@path` 和 MCP resource `@server:uri` 引用都应从同一个 completer 出口维护。
- 普通用户输入进入 Agent 前会先展开 MCP resource mention，再由 `LocalPathMentionExpander` 展开本地 `@path`：文件会内联为 `<file>` 块，目录会内联为 `<directory>` 列表；绝对路径或符号链接逃逸项目根时保持原文不展开。
- `LineReader` 使用 `PaiCliHistory` 持久化输入历史到 `~/.paicli/history/input.history`；如果 `paicli.history.file` / `PAICLI_HISTORY_FILE` 指向目录，也会自动使用该目录下的 `input.history`，避免把目录当文件读；默认忽略空白、重复、明显密钥/Bearer、base64 图片和超长输入，用户可用 `/history clear` 清空本机输入历史。
- 启动期会加载 `~/.paicli/PAI.md`、项目根 `PAI.md`、项目根 `.paicli/PAI.md`、`PAI.local.md`、`.paicli/PAI.local.md`，按此顺序注入 Project Context；`@relative/path.md` 可导入项目根内文件，总注入内容有字符预算，避免项目记忆变成 token 噪音。
- `/init` 会根据当前项目生成短 `PAI.md`，只放 commands / project positioning / architecture / pitfalls / don'ts；默认不覆盖已有文件。
- `/export` 导出当前 ReAct `conversationHistory` 为 Markdown 到 `~/.paicli/exports/session-*.md`；只支持无参数命令，包含完整 system prompt，便于检查 LLM 实际接收前的指令。
- JLine 交互升级计划记录在 `docs/05-phases/10-24-platform/phase-22-jline-interaction-upgrade.md`。

## 项目级安全与执行边界（Agent 必读）

本节保留安全、权限、外部副作用和执行链路的项目级边界；涉及具体模块时再按路由阅读 `docs/specs/development-spec.md`、`docs/reference/agents-reference.md` 和相关手测文档。UI 排版、provider 参数和实现细节不应仅靠本节作为唯一事实源。

### Memory

- 长期记忆只通过 `/save` 或用户明确要求保存；不要自动提取事实
- `PAI.md` 管团队共享的项目规则，长期记忆管个人或项目作用域的稳定事实；不要把一次性协作经验写进 `PAI.md`
- 长期记忆只保存跨会话稳定事实，不保存临时指令；默认项目级作用域，跨项目通用偏好才用 global
- 长期记忆必须可审计和可删除：`/memory list` / `/memory search <关键词>` / `/memory delete <id>` / `/memory clear`
- 两道压缩不要混淆：shortTermMemory 压缩 vs conversationHistory 压缩（后者是防 window 超限的关键）
- 自动压缩阈值按 Claude Code 风格预留摘要输出和安全缓冲：大窗口使用 `window - 20k - 13k`，例如 200k 窗口约 167k 触发、1M 窗口约 967k 触发；小窗口按比例缩小预留。

### HITL + 策略层

- 拦截顺序：HitlToolRegistry → ToolRegistry → PathGuard/CommandGuard
- 用户无法批准策略拒绝的请求
- PathGuard 强制路径限定在项目根内
- CommandGuard 是辅助黑名单，不是主防线
- 微信 iLink 通道没有人工审批面板，必须走非交互式默认拒绝策略：只读工具默认允许，`execute_command` 必须精确命中命令白名单，`mcp__*` 必须命中 MCP 白名单，`revert_turn` 和浏览器会话切换默认拒绝，文件写入仍由 PathGuard 限定在绑定 workspace 内。命令白名单与 MCP 白名单在 `wechat setup`（或 `/wechat setup`）扫码绑定后交互输入，持久化到账号文件 `~/.paicli/wechat/accounts/latest.json`；留空表示全部拒绝。
- 微信通道单实例：同一微信号同一时间只能由一个进程收消息。收消息前必须抢 `~/.paicli/wechat/channel.lock` 文件锁（`WechatChannelLock`），抢不到直接放弃 long-poll 并提示——避免多进程用同一 token 并发 getupdates 抢消息。`/wechat`（进程内）与 `wechat start`（daemon）共用这把锁。
- 微信通道 autostart：环境变量 `PAICLI_WECHAT_AUTOSTART=true`（或系统属性 `paicli.wechat.autostart`）且已绑定账号时，PaiCLI 主程序启动会自动拉起常驻 daemon（独立进程，不占用 REPL 终端，已在运行则跳过）。daemon 常驻，停止用 `paicli wechat daemon stop`。

### Plan 审阅交互

- `Enter` 执行 / `Ctrl+O` 展开 / `ESC` 取消 / `I` 补充重规划
- 方向键不应被误判为 ESC
- 涉及改动要连 raw mode 和回退路径一起看

### 并行工具

- 三条路径都走 `executeTools()`，不手写 for-loop
- 默认最多 4 个并发，结果保持原始顺序

### Web + Browser

- 每轮 system prompt 会注入当前日期/时区，用于相对日期理解；联网搜索不再由 prompt 的 Freshness Policy 强制，是否调用 `web_search` 交给模型基于工具 schema 和用户目标自主决定。
- “当前项目/当前 README/当前文件/当前代码”等表达属于本地上下文任务，通常应由模型选择 `glob_files` / `grep_code` / `read_file`，而不是联网工具。
- 当前模型为 `step-3.7-flash*` 且自动/显式 `step_search` MCP 的 `web_search` / `web_fetch` 已就绪时，内置 `web_search` / `web_fetch` 会优先转调 StepSearch MCP；未就绪或调用失败时回退到原 SearchProvider / WebFetcher。
- 已知 URL 先 `web_fetch`，SPA/防爬墙 fallback 到 Chrome DevTools MCP
- 浏览器读取优先 `take_snapshot`，不默认 `take_screenshot`
- 公开页面不要提前切 shared 模式

### Skill

- system prompt 索引段注入三处提示词，上限 20 个 / 4KB
- `load_skill` → SkillContextBuffer → 下一轮 user message 前置注入

## 工程交付细则（历史兼容，待确认迁移）

> 本节原文暂时保留，未删除、未移动。角色与生命周期、工程实现、质量交付和文档规则分别以 `docs/specs/agent-governance.md`、`docs/specs/development-spec.md`、`docs/specs/quality-delivery-spec.md`、`docs/specs/documentation-spec.md` 的当前草案为统一收口方向。执行授权和事实边界以本文件前部硬规则为准；本节出现冲突、重复或旧路径时，不得据此绕过澄清、测试/验收授权、失败停止、前端技术链或 Git 门禁。待用户验收新规范后，再提交本节逐段删除/迁移清单。

### 测试规范

测试分三层，按场景选用。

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
| 每个 Day N 的验收 | 必须有“验收”一行，含具体操作和预期结果 |
| 手测结果 | 先记录在独立测试/验收或开发记录中；commit 实际存在时只引用证据 |

**不破坏现有测试**：改动涉及已有测试模块时，适用测试经用户授权执行并通过后，才可作为 `Verified` 证据。未获授权时只口头给出测试范围和命令，状态保持“已实现未验证”/`Implementing`，不得自行执行。

### 编译与启动规范

- **不主动执行** `mvn`、`java -jar` 等构建/启动命令。
- 完成改动后口头告知命令，由用户决定是否执行。
- 仅当用户**明确要求**「编译」「构建」「跑测试」「启动服务」「启动」时才执行对应命令。
- 用户明确说**「启动」**时，必须执行；Windows 下需要新开窗口时，用 `Start-Process cmd -ArgumentList '/k', '<命令>'`，避免阻塞当前协作 shell。

**启动命令格式（Windows 新开 CMD 窗口）：**

```bash
Start-Process cmd -ArgumentList '/k', 'mvn clean package -DskipTests'
Start-Process cmd -ArgumentList '/k', 'java -jar target/paicli-1.0-SNAPSHOT.jar'
Start-Process cmd -ArgumentList '/k', 'mvn spring-boot:run'
```

**用户未明确要求时禁止主动执行的命令：**

```bash
mvn clean / mvn package / mvn compile / mvn install
mvn test（含 -Pquick、-Pphase16-smoke、-Dtest=... 等）
java -jar target/paicli-1.0-SNAPSHOT.jar
mvn spring-boot:run（Demo 后端）
```

### 编码前先思考

- 不妄下断言，不掩饰困惑，坦诚地权衡利弊。
- 实施前陈述假设；如有疑问提出。
- 存在多种解释时全部提出，不默默选择。
- 有更简单的方法时提出来，必要时要坚持己见。
- 不清楚就停下来，说出困惑，然后提问。

### 简单至上

- 用最少的代码解决问题，不进行任何推测。
- 没有超出要求的功能。
- 不为一次性代码进行抽象。
- 不提供未要求的“灵活性”或“可配置性”。
- 对不可能出现的情况不进行错误处理。
- 200 行能写成 50 行就重写。
- 自问“资深工程师会不会觉得这过于复杂”，是则简化。

### 手术式改动

- 只碰必须碰的东西，只收拾自己的改动带来的影响。
- 编辑现有代码时不“顺手”改进相邻代码、注释、格式。
- 不重构没问题的代码。
- 即使自己的做法不同，也要保持与现有风格一致。
- 发现无关死代码就指出而不是删除。
- 自己改动造成的孤立文件：删除因本次修改而不再使用的导入/变量/函数。
- 未经要求不删除已有无效代码。

### 目标驱动型执行

- 定义成功标准并按已授权范围验证；首次失败后停止并完整汇报，重跑、扩大范围或更换方式须重新取得授权。
- 多步骤任务简要说明计划：`1. [Step] → verify: [check]`
- 未经验证不要声称“已修复”“已完成”“测试通过”。

### 前端编码规范

- 所有文本文件使用 UTF-8 保存，尤其是中文页面。
- 修改中文乱码时，确认浏览器显示正常，并保留 `<meta charset="utf-8">`。
- 优先保持“单页面自包含”结构：CSS 和 JS 放在同一 HTML 中，除非文件明显过大。
- 不引入构建链路、框架、打包器（React、Vue、Vite、Tailwind、TypeScript），除非明确要求。
- 补充适用范围：上述两条适用于新建静态 Demo；仓库已有 `frontend/` React + TypeScript + Vite 控制台按现有工程维护，不得新增第二套前端链路，且前端只通过 Runtime API 访问能力，不绕过后端权限策略。
- JS 按职责分组：数据、DOM 查询、渲染函数、更新函数、事件或定时器。
- CSS 变量集中放在 `:root`；颜色、边框、阴影、间距尽量复用已有变量。
- 单 HTML 文件接近或超过约 800 行，应优先整理结构、删除重复样式，而不是继续堆叠。

### 安全红线

- 个人密码、大模型 API Key 不能硬编码。
- `.env` 等配置文件**不能提交**到仓库。
- 不引入真实业务密钥、真实用户数据或不可公开素材。
- `PathGuard` 限制文件访问在项目根内，不要绕过。

### Git 提交规范

**不主动提交，等用户明确说“提交”或“commit”后再执行。**

- 完成改动后口头告知“可以提交了”，由用户决定何时提交。
- 用户说“提交”后，先说明拟提交文件、排除的无关改动和 message；只提交用户批准的精确范围，提交粒度服从本次范围和用户要求。

提交消息格式：`<类型>(<范围>): <描述>`（使用中文描述）。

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

```bash
feat(tool): 新增 edit_file str-replace 工具
fix(hitl): 修复 TerminalHitlHandler 重复输入不拒绝的问题
docs(spec): 更新开发规范，补充 Git 提交规则
```

提交命令格式：

```bash
git add <具体文件>
git commit -m "类型(范围): 描述"
```

**禁止：**

- `git add -A` 或 `git add .`（可能误提交 `.env`、`target/` 等）
- `--amend`（除非用户明确要求）
- `--no-verify`（跳过 hooks）
- 强制推送 main/master

**不提交的内容：**

- `.env` 及任何含真实 API Key 的文件
- `target/` 目录下的构建产物
- 临时文件、IDE 配置文件（`.idea/`、`*.iml` 等）

### 文档编写规范

| 条件 | 是否写设计文档 |
|------|--------------|
| 改动文件不超过 10 个 | 可轻量表达方案；仍按产品、跨模块、数据/权限、外部副作用和技术取舍判断是否必须写 Spec/设计 |
| 改动文件超过 10 个 | 先写设计文档并评审；文件数不能替代 DoR |
| 用户明确要求写文档 | 写 |
| 简单 bug 修复 | 不写 |
| 跨模块重构 / 新增子系统 | 写 |

| 文档类型 | 位置 |
|----------|------|
| 开发任务说明书（phase 文档） | `docs/05-phases/<阶段组>/phase-NN-<主题>.md` |
| 设计文档（大型功能） | `docs/superpowers/specs/YYYY-MM-DD-<主题>.md` |
| 实现计划 | `docs/superpowers/plans/YYYY-MM-DD-<功能>.md` |
| 用户手册 / 命令说明 | `AGENTS.md` 或 `README.md` |

### Phase 文档格式规范

所有 `docs/05-phases/<阶段组>/phase-NN-*.md` 文档必须遵循以下格式，这是本项目的标准开发文档模板。

````markdown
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
> - 补充适用范围：实际执行构建/测试仍须遵守用户授权；未授权时记录未执行原因和待运行命令，不得把未执行写成通过
> - 范围严格守住「明确不做」清单，越界请求回到上游确认
> - 提交按 AGENTS.md 的硬规则联动文档；commit 前不要擅自 push
> - 改动行为时同步更新 `AGENTS.md` / `README.md` / `ROADMAP.md`
> - 补充适用范围：普通实现细节应更新对应权威专题文档；只有项目级强规则、路由或门禁变化时才扩展根 `AGENTS.md`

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

```text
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

<列出需要新增/追加的测试类，格式：`XxxTest`：不少于 N 个用例，覆盖 <场景描述>>

### 5.2 手测清单

<逐条列出操作步骤 + 预期结果，所有涉及 TUI / 终端交互 / 外部进程的场景必须在此列出>

1. <操作> → 预期：<结果>
2. ...

**完成标准**：适用测试与手测均在用户分别授权后逐条通过，正式结果进入测试/验收或开发记录；commit 可选且只引用证据。

---

## 6. 文档联动

本期完成后必须同步更新：
- [ ] `AGENTS.md`：<具体要更新的章节/内容>
- [ ] `README.md`：<具体要更新的章节/内容>
- [ ] `ROADMAP.md`：标记第 NN 期为已完成
- [ ] `.env.example`：<如有新配置项>
````

写文档的核心原则：

- 只写**有决策价值的内容**：为什么这样设计、模块间接口约定、不显而易见的约束。
- 不写：代码已能表达的实现细节、罗列文件名/类名（读代码就能知道）、空泛的架构概述。
- 每个 Day 必须有**可执行的验收标准**，不能是“功能正常”这类模糊描述。
- “明确不做”清单必须写，防止范围蔓延。

## 工程开发手册入口

本文件负责项目级 AI 协作规则、产品主线、优先级、安全边界和常用命令。更细的工程开发规范统一维护在：

研发生命周期、产品、Feature、架构、实现、质量和文档规范统一由 `docs/specs/` 下对应主题 Spec 维护；旧编号路径暂作兼容入口。

```text
docs/specs/development-spec.md
```

当任务涉及以下内容时，必须阅读 `docs/specs/development-spec.md`；需要历史实现细节时再查兼容入口 `docs/03-development/development-guide.md`：

- 新增或修改 CLI 命令、无头入口、Runtime API。
- 新增或修改内置工具、MCP 工具桥接、HITL 审批策略。
- 修改 Agent / Plan / Multi-Agent 执行链路。
- 修改 Memory、RAG、代码检索、上下文压缩、prompt 分层。
- 修改 JLine inline TUI、renderer、输入补全、高亮、底部状态栏。
- 修改浏览器会话、图片输入、微信 iLink 通道。
- 调整错误处理、审计、安全校验、配置加载。
- 编写或调整测试、Mock、手测清单、开发文档。

### AGENTS.md 与 development-guide.md 的关系

- `AGENTS.md` 是项目级 AI 协作总规则，解决“做什么、不做什么、优先级是什么”。
- `docs/specs/development-spec.md` 是当前统一工程实现规范；`development-guide.md` 暂存历史细节和兼容说明。
- 如果二者冲突，以 `AGENTS.md` 为准。
- 如果 `development-guide.md` 与当前代码实际行为冲突，优先以当前代码为准，并在必要时同步更新文档。

### 默认开发完成检查

每次完成开发或文档修改后，汇报时至少说明：

- 修改了哪些文件。
- 解决了什么问题。
- 是否运行了编译、测试、构建或代码级自验。
- 如果没有运行验证，要说明原因。
- 是否存在风险、遗留问题或后续建议。

如涉及接口、RAG、SSE、权限、安全、部署配置，需要额外说明兼容性和回滚风险。

## 修改时的硬规则

### 1. 改行为 → 同步文档

`AGENTS.md` / `README.md` / `ROADMAP.md`（仅状态变化时）

补充适用范围：同步时以对应权威文档为准；只有项目级强规则、路由或门禁变化时扩展 `AGENTS.md`，普通实现细节不应继续堆入根文件。

### 2. 改命令入口 → 联动

`Main.java` + `CliCommandParser.java` + 测试 + `README.md` + `AGENTS.md`

未识别的 `/xxx` 在 CLI 层直接报"未知命令"，不回退给 Agent。

### 3. 改 Plan 审阅交互 → 联动

`Main.java` + `PlanReviewInputParser.java` + 测试 + 手工验证

### 4. 改工具集 → 联动

`ToolRegistry.java` + Agent/PlanExecuteAgent/SubAgent 提示词 + 可能 Planner 提示词 + 文档

### 5. 改模型/接口 → 联动

对应 Client + `LlmClientFactory.java` + `.env.example` + 文档

### 5.1 改 Embedding → `EmbeddingClient` + `VectorStore` + `.env.example` + 文档

### 5.2 改 Web/搜索 → `web/` 相关 + ToolRegistry + `.env.example` + 文档 + 测试

### 5.3 改 Memory → `MemoryManager` + `LongTermMemory` + `TokenBudget` + 测试 + 文档

### 5.4 改 HITL/策略 → `policy/` + ToolRegistry + HitlToolRegistry + 提示词 + `.env.example` + 文档 + 测试

### 5.5 改 MCP → `mcp/` + ToolRegistry + HITL + AuditLog + 提示词 + 文档 + 测试

### 6. 不提交 `.env` / 真实 API Key / `target/` 产物

### 7. 保持代码可读性，不过度抽象

## 验证路径（仅供制定计划，执行前按质量规范另行确认）

| 场景 | 命令 |
|------|------|
| 代码搜索工具 | `mvn test -Dtest=ToolRegistryTest,CodeSearchGoldenSetTest,ApprovalPolicyTest` |
| 命令解析 | `mvn test -Dtest=CliCommandParserTest,PlanReviewInputParserTest,MainInputNormalizationTest` |
| DAG/Plan | `mvn test -Dtest=ExecutionPlanTest` |
| Multi-Agent | `mvn test -Dtest=AgentRoleTest,AgentMessageTest,AgentOrchestratorTest` |
| TUI/终端 | `mvn test -Pphase16-smoke` |
| RAG | `mvn test -Dtest=CodeChunkerTest,CodeAnalyzerTest,VectorStoreTest,CodeIndexTest` |
| 常规回归 | `mvn test -Pquick` |

## 给新线程的导航

1. 先看本文件 → 2. `README.md` → 3. `Main.java` → 4. 按任务进入对应模块

| 任务类型 | 先看 |
|----------|------|
| CLI 命令 | Main.java + CliCommandParser.java |
| 规划/DAG | PlanExecuteAgent.java + Planner.java + ExecutionPlan.java |
| 工具调用 | ToolRegistry.java + Agent.java |
| 代码搜索 | ToolRegistry.java (`glob_files` / `grep_code` / `read_file`) |
| 模型/API | llm/*Client.java + LlmClientFactory.java |
| RAG 语义辅助 | CodeRetriever.java + CodeIndex.java + VectorStore.java |
| Multi-Agent | AgentOrchestrator.java + SubAgent.java |
| MCP | McpServerManager.java + McpClient.java |
| TUI/渲染 | render/Renderer.java + RendererFactory.java |

## 当前已知边界

以下在路线图但未交付：容器/VM 沙箱 / MCP OAuth + sampling + server 自动重启

不要把 `ROADMAP.md` 中"将来要做"误读成"现在已有"。

## 持续维护约定

形成稳定协作规则时直接补进本文件，不要只留在聊天记录里。详细实现细节补到 `docs/reference/agents-reference.md`。
