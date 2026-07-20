# 第 25 期开发任务：研究报告 / 产品调研 Agent

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. 仓库根的 `AGENTS.md`（仓库规则、文档联动硬规则）
> 2. `docs/00-product/research-product-agent-product-prd.md`
> 3. `docs/00-product/research-product-agent-market-prd.md`
> 4. `docs/00-product/paicli-vertical-agent-market-research-prd.md`
> 5. 本期涉及的核心源文件：
>    - `frontend/src/App.tsx`
>    - `frontend/src/api/runtime.ts`
>    - `src/main/java/com/paicli/runtime/api/RuntimeApiServer.java`
>    - `src/main/java/com/paicli/cli/Main.java`
>
> **执行原则**：
> - 严格按 Day 1 → Day N 顺序推进，每日全绿才进入下一日
> - 范围严格守住「明确不做」清单，越界请求回到上游确认
> - 提交按 AGENTS.md 的硬规则联动文档；commit 前不要擅自 push
> - 改动行为时同步更新 `AGENTS.md` / `README.md` / `ROADMAP.md`

---

## 1. 目标与产出物

本期目标是把 PaiCLI 从“能聊天的编程 Agent Web Console”推进到第一个可验证的垂直领域产品：**研究报告 / 产品调研 Agent**。

核心不是做一个更漂亮的聊天页，而是把“给一个产品方向 → 多源调研 → 资料沉淀 → 竞品矩阵 → ND → PRD → phase 执行文档”的过程做成稳定工作流。

最终交付：

- 本地研究资料库目录规范：`docs/research/<date-topic>/`
- 每次研究自动沉淀资料索引、来源列表、原始摘录和最终交付物
- 结构化研究任务 prompt，支持用户输入研究主题、目标用户、已知竞品、本地资料路径、输出深度
- 多源调研要求：搜索引擎、官网、定价页、文档页、博客、榜单、评测、公开社区内容
- 来源可信度分级：S / A / B / C / D
- 内置 `research-source` skill，固化资料源探测、来源分级、本地沉淀和交付物生成约束
- 竞品清单和功能矩阵
- ND（Needs Document）需求文档
- PRD 产品需求文档
- 可继续执行的 phase 文档
- Web 前端提供最小 Research Pack 入口，用来提交研究任务和预览交付物
- 手测清单文档补充

**明确不做**：

- 不做账号登录、多人协作、权限系统
- 不做数据库持久化，第一版只落 Markdown 文件
- 不做复杂报告编辑器
- 不做自动定时监控和竞品变化订阅
- 不接 CRM、工单、飞书、企业微信等真实外部系统
- 不接付费市场情报数据源
- 不保证每个垂直领域都能一次性研究很深
- 不把所有行业 Agent 同时落地，本期只验证“产品调研 Agent”这一个垂直方向

---

## 2. 关键技术决策

### 2.1 先做本地研究资料库，而不是先做复杂 UI

**为什么选本地研究资料库**：

- 用户真正需要复用的是研究资料、来源、判断依据和交付文档。
- 本地 Markdown 文件可读、可 diff、可提交，符合 PaiCLI 当前仓库工作流。
- 后续做客服、销售、合同等垂直 Agent，也都需要类似的 evidence folder。

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|---------|
| 先做漂亮前端 | 没有稳定资料结构时，UI 只能展示一次性聊天结果 |
| 先接数据库 | 第一版过重，且不利于用户直接审阅和提交 |
| 只输出一份报告 | 资料无法复用，也不利于后续继续迭代 |

### 2.2 第一版用 Markdown 交付物

**为什么选 Markdown**：

- 和仓库文档体系一致。
- 易读、易改、易版本管理。
- PaiCLI 已有文件写入能力，不需要引入新后端。
- ND / PRD / phase 文档都天然适合 Markdown。

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|---------|
| HTML artifact | 适合预览，不适合作为主交付格式 |
| PDF | 排版链路复杂，第一版没有必要 |
| 在线文档 | 需要账号和权限系统，增加外部依赖 |

### 2.3 第一版用 prompt workflow 驱动

**为什么选 prompt workflow**：

- 不需要立刻改后端 Agent 核心。
- 能快速验证用户是否愿意用这个方式做产品研究。
- 后续可以沉淀为 Skill / Workflow / Pack 配置。

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|---------|
| 新增 Java ResearchAgent 类 | 形态还没验证，过早固化 |
| 新增独立后端服务 | 当前 Runtime API 已够承载 MVP |
| 直接做多个领域 Agent | 范围过宽，难以把一个方向做扎实 |

### 2.4 来源必须可审计

**为什么做来源分级**：

- 产品调研最怕“看起来很完整，但依据不可靠”。
- 用户需要核对竞品、功能和市场判断。
- 来源分级可以让 Agent 的结论更可追责。

**来源等级**：

| 等级 | 含义 |
|------|------|
| S | 官方文档、官网、定价页、API 文档、公告 |
| A | 权威媒体、研究机构、应用市场、GitHub、公开榜单 |
| B | 用户评测、社区讨论、博客、访谈 |
| C | 二手转载、低可信聚合页 |
| D | 无法确认、疑似广告或内容农场 |

---

## 3. 模块拆分

```text
docs/
├── 00-product/
│   ├── research-product-agent-product-prd.md       产品 PRD 与调研结论
│   ├── research-product-agent-market-prd.md        竞品调研与功能矩阵
│   └── paicli-vertical-agent-market-research-prd.md 垂直 Agent 总方向调研
├── research/
│   └── <date-topic>/
│       ├── README.md                               本次研究说明和目录索引
│       ├── ND.md                                   需求文档
│       ├── PRD.md                                  产品需求文档
│       ├── competitors.md                          竞品清单
│       ├── feature-matrix.md                       功能矩阵
│       ├── roadmap.md                              版本路线图
│       ├── phase.md                                可执行 phase 文档
│       ├── sources.md                              来源列表和可信度分级
│       ├── raw/                                    原始摘录
│       └── assets/screenshots/                     后续可选截图
└── phase-25-research-product-agent.md              本期执行文档（归档于本目录）

frontend/src/
├── App.tsx                                         Research Pack 入口挂载
├── components/
│   ├── ResearchPackPanel.tsx                       研究任务表单和模板
│   ├── ResearchArtifactTabs.tsx                    ND / PRD / Matrix / Phase / Sources 预览
│   └── EventTimeline.tsx                           复用事件流
└── api/
    └── runtime.ts                                  复用 Runtime API turn 提交

src/main/resources/skills/
└── research-source/
    └── SKILL.md                                    资料源探测和本地沉淀工作流

src/main/java/com/paicli/skill/
└── SkillBuiltinExtractor.java                      登记内置 research-source skill

tools/
└── research-channel-probe.ps1                      公开渠道可用性探测脚本
```

后端本期优先不改 Agent 核心。如果需要结构化 artifact event，再单独评估是否扩展 Runtime API。

---

## 4. 实现步骤

### Day 1：本地研究资料库与目录结构

**目标**：明确每次研究都落到一个可复用的本地文件夹。

1. 约定默认目录：`docs/research/<yyyy-mm-dd-topic>/`
2. 定义目录内固定文件：
   - `README.md`
   - `sources.md`
   - `competitors.md`
   - `feature-matrix.md`
   - `ND.md`
   - `PRD.md`
   - `roadmap.md`
   - `phase.md`
   - `raw/*.md`
3. 在研究 prompt 中要求 Agent 先创建目录，再沉淀资料。
4. `README.md` 必须写清研究主题、日期、输入问题、交付物索引。
5. `sources.md` 必须记录来源 URL、来源等级、用途、摘录摘要。

**验收**：输入“调研产品调研 Agent” → 仓库出现 `docs/research/<date-topic>/`，并包含 README、sources 和至少一份交付文档占位。

---

### Day 2：研究计划与多源采集 Prompt 模板

**目标**：把用户的一句话方向变成可执行的研究计划。

1. 新增 `buildResearchPrompt()` 函数或等价 prompt 模板。
2. 表单字段包含：
   - 研究主题
   - 目标用户
   - 已知竞品
   - 本地资料路径
   - 研究深度
   - 输出语言
3. Prompt 必须要求先输出研究问题：
   - 用户是谁
   - 痛点是什么
   - 现有替代方案是什么
   - 市场上有哪些产品
   - 竞品各自功能是什么
   - PaiCLI 可以从哪里切入
4. Prompt 必须要求多源采集：
   - 搜索引擎
   - 官方网站
   - 文档 / API / 定价页
   - 产品博客 / 更新日志
   - 评测 / 榜单 / 社区讨论
5. Prompt 必须要求不要编造来源，来源不足时写“未找到可靠来源”。

**验收**：点击开始研究 → Runtime API 收到完整结构化 prompt，prompt 中包含研究计划、多源采集要求、本地目录、来源分级规则和最终交付物清单。

---

### Day 3：ND / PRD / 竞品矩阵 / Phase 交付物生成

**目标**：一次研究任务能产出可供产品讨论和后续开发的文档包。

1. `competitors.md` 输出竞品清单：
   - 产品名
   - 官网
   - 定位
   - 目标用户
   - 核心功能
   - 收费方式
   - 可借鉴点
   - 不适合照搬点
2. `feature-matrix.md` 输出功能矩阵。
3. `ND.md` 输出需求文档：
   - 背景
   - 目标用户
   - 核心痛点
   - 当前替代方案
   - 机会判断
   - 风险和边界
   - MVP 建议
4. `PRD.md` 输出产品需求文档。
5. `phase.md` 输出可继续执行的 phase 文档，遵循仓库 phase 模板。

**验收**：研究完成后 → `docs/research/<date-topic>/` 中出现 ND、PRD、competitors、feature-matrix、phase，并且每份文档都有来源引用或“来源不足”说明。

---

### Day 4：Research Pack 前端入口与交付物预览

**目标**：前端从通用聊天升级为可以提交产品调研任务的最小工作台。

1. 新增 `ResearchPackPanel.tsx`
2. 在 Web Console 增加 Pack 切换入口。
3. 表单字段和 Day 2 prompt 模板对齐。
4. 新增 `ResearchArtifactTabs.tsx`，按交付物展示：
   - Summary
   - Sources
   - Competitors
   - Matrix
   - ND
   - PRD
   - Phase
5. 初版可以从 assistant Markdown 中按标题切分；后续再接真实文件索引。
6. 保留原聊天 transcript 和事件流，便于排查。

**验收**：打开 `http://localhost:3001/` → 选择 Research Pack → 填写主题并开始 → 对话区流式输出，交付物 tab 可切换查看。

---

### Day 5：来源可信度、失败场景和文档联动

**目标**：让 MVP 能被真实验收，而不是只在理想网络下可用。

1. Prompt 和 UI 都展示来源可信度规则。
2. 梳理失败场景：
   - Runtime API 未启动
   - 搜索失败
   - 本地路径不存在
   - 来源不足
   - 竞品数量不足
   - Agent 没有写入文件
3. README 补充 Research Pack 使用说明。
4. 手测文档补充完整验收步骤。
5. 如 Research Pack 成为官方能力，更新 AGENTS.md 项目快照。

**验收**：按手测清单完整跑一轮：输入“调研 AI 竞品情报 Agent” → 输出本地研究目录、来源列表、竞品清单、功能矩阵、ND、PRD、phase 文档；失败场景显示可读错误。

---

## 5. 测试方案

### 5.1 单元测试

本期主要是前端和 prompt 生成，建议新增：

- `buildResearchPrompt`：不少于 5 个用例，覆盖主题、目标用户、竞品、本地路径、输出深度。
- 如新增文档切分函数，覆盖 Markdown 标题缺失、标题顺序变化、重复标题三类场景。

如果当前前端测试框架未建立，可先不新增测试框架，改为手测清单；后续统一引入 Vitest。

### 5.2 手测清单

1. 打开前端 → 选择 Research Pack → 预期：显示结构化表单。
2. 点击示例任务 → 预期：表单自动填充。
3. 输入研究主题并开始 → 预期：Runtime 状态变 Running。
4. 任务运行中 → 预期：对话区流式输出，Events 出现 `message.delta`。
5. 任务完成 → 预期：状态回 Ready。
6. 查看交付物 tabs → 预期：Summary / Sources / Competitors / Matrix / ND / PRD / Phase 可切换。
7. 检查生成文件 → 预期：`docs/research/<date-topic>/` 出现完整文档包。
8. 检查 `sources.md` → 预期：每个来源有 URL、等级、用途、摘要。
9. Runtime API 未启动时点击开始 → 预期：显示可读错误。

**完成标准**：`npm run typecheck` 通过 + 浏览器手测清单逐条通过，结果记录在 commit message 正文。

---

## 6. 文档联动

本期完成后必须同步更新：

- [ ] `README.md`：补充 Research Pack 使用说明
- [ ] `docs/04-testing/frontend-react-mvp-manual-test.md`：补充 Research Pack 手测
- [ ] `docs/00-product/research-product-agent-product-prd.md`：如范围调整则同步更新
- [ ] `ROADMAP.md`：如第 25 期完成，标记状态
- [ ] `AGENTS.md`：仅当 Research Pack 成为正式交付能力时更新项目快照
