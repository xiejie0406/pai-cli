# Agent 垂直路由平台 PRD

> 文档版本：v0.1  
> 原型文件：`agent_vertical_router_prototype.html`  
> 文档日期：2026-07-05  
> 产品阶段：概念验证 / MVP 需求定义  
> 产品关键词：通用 Agent、垂直 Agent、路由层、工具注册、点击即答、交付物生成、风险审批

---

## 1. 产品概述

### 1.1 产品名称

**Agent 垂直路由平台**

也可以作为对外名称候选：

- Agent Router
- Vertical Agent Hub
- AgentOS Workbench
- Specialist Agent Platform
- 业务专家 Agent 工作台

### 1.2 一句话定位

一个面向通用任务和垂直业务场景的 **Agent 路由与执行平台**：用户输入一句需求，系统先判断任务属于哪个领域，再路由到对应的专家 Agent，并自动匹配通用能力、专业工具、风险规则和交付物模板。

### 1.3 核心目标

当前项目不再只定位为“编码 Agent”，而是升级为：

```text
通用路由层 + 专家 Agent 层 + 工具执行层 + 垂直领域包 + 交付物生成层
```

产品要解决的问题是：

1. 用户不知道该找哪个 Agent；
2. 编码 Agent 之外的任务回答不够灵活；
3. 不同业务场景需要不同工具、流程、风险规则和输出模板；
4. 通用 Agent 容易泛泛而谈，垂直 Agent 又容易碎片化；
5. 产品需要一个清晰的页面入口，让用户“点击即答”，快速知道自己在某个领域能做什么。

---

## 2. 背景与问题

### 2.1 当前状态

项目当前已有较完整的 Agent 能力，但主要心智偏向编程场景。用户在询问非编程问题，例如市场调研、产品设计、客服、销售、法务、财务、HR 等场景时，Agent 表现容易变得“呆”：

- 容易默认进入编码思维；
- 不知道该调用哪些非编程工具；
- 没有垂直领域 SOP；
- 输出缺少可交付结构；
- 没有风险等级与人工确认机制；
- 没有明确告诉用户“这个领域可以做什么”。

### 2.2 用户痛点

| 痛点 | 表现 | 产品机会 |
|---|---|---|
| 不知道能用 Agent 做什么 | 用户只会问泛问题，使用深度低 | 通过领域模块和点击即答降低使用门槛 |
| 通用 Agent 答案太泛 | 没有行业流程、工具和模板 | 引入垂直 Agent 包和专业 SOP |
| 编码 Agent 过强绑定 | 非编码任务体验差 | 把 Coding Agent 降级为 specialist，而非默认入口 |
| 工具调用不清晰 | 系统不知道何时搜索、何时读文件、何时生成 PPT | 建立 Router 和 Tool Registry |
| 高风险动作不可控 | 退款、合同、医疗、财务等不能直接自动执行 | 建立风险等级、审批和人工复核 |
| 无法沉淀场景资产 | 每次都重新问、重新生成 | 引入 Memory、Project State、模板和 Vertical Pack |

---

## 3. 产品目标与非目标

### 3.1 产品目标

#### P0 目标

1. 建立一个可展示、可点击、可扩展的垂直 Agent 页面原型；
2. 用户可以通过领域模块快速理解每个 Agent 能做什么；
3. 用户点击任务后，系统立即展示：
   - 路由到哪个专家 Agent；
   - 需要哪些通用能力；
   - 需要哪些专业能力；
   - 需要调用哪些工具；
   - 风险等级；
   - 交付物类型；
   - 可复制的 Prompt；
   - Router JSON；
4. 形成后续工程开发所需的信息架构和需求边界。

#### P1 目标

1. 让一句话输入可以自动路由到正确垂直领域；
2. 支持垂直领域模块搜索与筛选；
3. 支持通用能力与专业能力的组合展示；
4. 支持风险等级提示；
5. 支持后续扩展为 Vertical Pack 配置后台。

#### P2 目标

1. 接入真实工具执行，例如 Web Search、RAG、表格、PPT、浏览器、CRM、工单、合同解析等；
2. 支持用户自定义领域包；
3. 支持企业内部工具和知识库接入；
4. 支持执行轨迹、成本、成功率、质量评估。

### 3.2 非目标

当前版本不做：

1. 不做完整生产级 Agent 执行引擎；
2. 不做真实登录态浏览器控制；
3. 不做真实 CRM、ERP、工单系统写入；
4. 不做自动法律意见、自动医疗诊断、自动财务决策；
5. 不做替代 Claude Code / Cursor 的纯编码 Agent；
6. 不做所有垂直领域的一次性深度落地。

---

## 4. 目标用户

### 4.1 主要用户

#### 创始人 / 产品负责人

需求：

- 快速判断 Agent 产品方向；
- 评估哪些垂直领域值得做；
- 看清通用层和垂直层边界；
- 拿原型与团队讨论产品架构。

典型任务：

```text
我想做通用 Agent，但不想只做编码 Agent，帮我看不同垂直领域能做什么。
```

#### 产品经理

需求：

- 生成 PRD；
- 设计路由规则；
- 梳理模块边界；
- 输出需求池和版本路线图。

典型任务：

```text
帮我把 Agent Router 做成一个产品后台，列出功能、页面、字段和交互。
```

#### 业务团队负责人

需求：

- 看自己的业务能不能被 Agent 自动化；
- 了解需要接哪些工具；
- 评估风险和上线难度。

典型任务：

```text
客服场景里 Agent 能不能自动处理未收到货、退款、投诉升级？
```

#### 企业客户 / 运营团队

需求：

- 快速创建内部知识库 Agent；
- 把常见流程变成自动化助手；
- 接入飞书、企微、CRM、工单、ERP 等工具。

典型任务：

```text
帮我们做一个新人入职助手，能查制度、办账号、安排学习计划。
```

---

## 5. 产品核心体验

### 5.1 核心体验路径

```text
用户进入页面
  ↓
看到“通用 Agent 底座 + 垂直领域模块”
  ↓
选择一个领域，或直接输入一句需求
  ↓
系统识别任务意图和风险等级
  ↓
展示推荐 Agent、通用能力、专业能力、工具和交付物
  ↓
用户点击一个快捷任务
  ↓
系统生成可复制 Prompt 与 Router JSON
  ↓
后续可进入真实执行 / 配置 / 调试
```

### 5.2 体验原则

1. **先路由，再执行**：不要所有任务都进一个通用模型；
2. **先让用户知道能做什么**：用领域模块和点击即答降低认知成本；
3. **每个领域都要有交付物**：不是闲聊，而是报告、表格、PPT、邮件、代码、工单、合同风险清单等；
4. **通用能力和专业能力分离**：通用层做能力复用，垂直层做行业正确性；
5. **高风险任务必须可控**：合同、医疗、财务、退款、发邮件等要有审批或人工复核；
6. **可扩展为平台**：每个垂直模块未来都应能变成一个 Vertical Pack。

---

## 6. 信息架构

### 6.1 页面一级结构

```text
Agent 垂直路由平台首页
├── 顶部导航
│   ├── 产品定位
│   ├── 通用能力
│   ├── 垂直领域
│   ├── 能力矩阵
│   └── 路由结果
│
├── Hero 区
│   ├── 产品一句话定位
│   ├── 一句话需求输入框
│   ├── 路由模拟按钮
│   └── 示例 Prompt
│
├── 通用能力层
│   ├── Web Search
│   ├── File Search / RAG
│   ├── Code Interpreter
│   ├── Browser / Computer Use
│   ├── Artifact Generator
│   ├── Memory / Project State
│   ├── Approval Guardrail
│   ├── Tool / MCP Registry
│   └── Evaluator / Observability
│
├── 垂直领域模块区
│   ├── 筛选器
│   ├── 搜索框
│   ├── 领域卡片网格
│   └── 领域详情面板
│
├── 点击即答区
│   ├── 快捷任务
│   ├── 执行计划
│   ├── 推荐 Prompt
│   └── Router JSON
│
├── 能力矩阵区
│   ├── 场景
│   ├── 通用能力
│   ├── 专业能力
│   ├── 工具
│   └── 风险等级
│
└── 后续扩展入口
    ├── Agent 配置
    ├── Tool Registry
    ├── Vertical Pack Builder
    ├── 路由规则编辑器
    └── Eval / Observability
```

---

## 7. 核心功能需求

### 7.1 FR-001：一句话智能路由输入

#### 描述

用户在顶部输入一句自然语言需求，系统根据关键词和上下文模拟判断应该进入哪个垂直 Agent。

#### 输入示例

```text
帮我调研 10 个竞品并生成 PPT
审一下这个合同风险
分析这个 Excel 找增长点
客户说没收到货，帮我处理
帮我修复登录 Bug
```

#### 输出内容

- 推荐领域；
- 推荐专家 Agent；
- 风险等级；
- 推荐工具；
- 推荐交付物；
- 下一步快捷任务。

#### 优先级

P0

#### 验收标准

1. 输入“竞品、调研、市场、赛道”等词时，路由到市场调研 Agent；
2. 输入“合同、条款、法务、风险”等词时，路由到法务合同 Agent；
3. 输入“Excel、数据、图表、指标”等词时，路由到数据分析 Agent；
4. 输入“Bug、代码、测试、仓库”等词时，路由到编码工程 Agent；
5. 输入无法识别内容时，默认路由到市场调研或通用 Agent，并提示可选择领域。

---

### 7.2 FR-002：通用能力层展示

#### 描述

展示所有垂直 Agent 共享的基础能力，让用户理解平台不是单一 Agent，而是一套能力底座。

#### 通用能力清单

| 能力 | 说明 |
|---|---|
| Web Search / 事实调研 | 获取最新信息、竞品动态、价格、法规、行业资料，输出时附来源 |
| File Search / RAG | 读取企业文档、用户上传文件、合同、知识库，保留引用和权限边界 |
| Code Interpreter | 做数据清洗、计算、图表、格式转换、批量文件处理和轻量脚本 |
| Browser / Computer Use | 操作网站、后台、表单、导出数据，敏感动作前请求确认 |
| Artifact Generator | 生成报告、Markdown、Word、Excel、PPT、流程图、清单和邮件 |
| Memory / Project State | 记住用户偏好、项目上下文、历史产出、常用模板和任务进度 |
| Approval Guardrail | 付款、退款、发邮件、合同建议、删除数据等动作进入人工确认 |
| Tool / MCP Registry | 统一注册 CRM、ERP、工单、日历、飞书、Git、数据库等工具 |
| Evaluator / Observability | 记录路由、工具调用、成本、成功率，并检查事实、格式和完成度 |

#### 优先级

P0

---

### 7.3 FR-003：垂直领域模块卡片

#### 描述

每个垂直领域作为一个模块卡片展示，用户可以点击进入详情。

#### 卡片字段

| 字段 | 类型 | 说明 |
|---|---|---|
| id | string | 领域唯一标识 |
| icon | string | 模块图标 |
| title | string | 模块名称 |
| category | enum | 分类：research / office / tech / ops / risk |
| subtitle | string | 一句话说明 |
| useCases | string[] | 典型场景 |
| common | string[] | 通用能力 |
| specialized | string[] | 专业能力 |
| tools | string[] | 工具清单 |
| kpis | string[] | 衡量指标 |
| risk | enum | low / mid / high |
| quickActions | object[] | 点击即答任务 |

#### 优先级

P0

---

### 7.4 FR-004：领域筛选与搜索

#### 描述

用户可以按类别筛选领域模块，也可以通过关键词搜索。

#### 筛选分类

| 分类 | 包含领域 |
|---|---|
| 全部 | 所有领域 |
| 调研 / 策略 | 市场调研、产品经理、内容营销 |
| 办公 / 知识 | 数据分析、办公文档、企业知识库、教育培训 |
| 技术 / 操作 | 编码工程、浏览器操作 |
| 运营 / 增长 | 客服、销售、HR、电商运营 |
| 高风险 | 法务合同、财务采购、医疗行政 |

#### 搜索范围

搜索关键词应匹配：

- 领域名称；
- 领域说明；
- 典型场景；
- 通用能力；
- 专业能力；
- 工具；
- 快捷任务标题；
- 快捷任务 Prompt。

#### 优先级

P0

---

### 7.5 FR-005：领域详情面板

#### 描述

用户点击某个领域模块后，右侧或下方展示该领域详情。

#### 展示内容

1. 领域名称；
2. 一句话说明；
3. 风险等级；
4. 典型场景；
5. 通用能力；
6. 专业能力；
7. 工具清单；
8. KPI 指标；
9. 点击即答任务。

#### 优先级

P0

---

### 7.6 FR-006：点击即答任务

#### 描述

每个领域下提供若干高频任务按钮。用户点击后，系统立即生成该任务的执行计划、推荐 Prompt 和路由结果。

#### 快捷任务字段

| 字段 | 类型 | 说明 |
|---|---|---|
| title | string | 任务名称 |
| hint | string | 任务提示 |
| prompt | string | 可复制 Prompt |
| output | string | 预期交付物 |
| plan | string[] | 执行步骤 |

#### 示例

```json
{
  "title": "调研一个赛道",
  "hint": "找竞品、分类、机会点、路线图",
  "prompt": "帮我调研【赛道名称】，请找出主要竞品...",
  "output": "竞品矩阵 + 趋势摘要 + 机会点 + 路线图",
  "plan": [
    "确认赛道边界和目标用户",
    "搜索竞品官网、文档、定价、新闻",
    "按能力/商业模式/用户群分组",
    "生成对比表和差异化机会",
    "输出路线图和下一步验证清单"
  ]
}
```

#### 优先级

P0

---

### 7.7 FR-007：Router JSON 输出

#### 描述

系统应在用户选择任务后生成结构化 Router JSON，供后续真实工程接入。

#### 输出 Schema

```json
{
  "intent": "market_research",
  "domain": "research",
  "agent": "research_agent",
  "risk_level": "low",
  "required_common_capabilities": [
    "Web Search",
    "表格生成",
    "PPT/报告",
    "事实引用"
  ],
  "required_specialized_capabilities": [
    "竞品能力矩阵",
    "来源可信度评分",
    "市场机会假设",
    "产品路线图生成"
  ],
  "tools": [
    "搜索引擎",
    "新闻/官网抓取",
    "表格工具",
    "Slide Builder",
    "Citation Checker"
  ],
  "expected_output": "竞品矩阵 + 趋势摘要 + 机会点 + 路线图",
  "requires_human_approval": false,
  "next_steps": [
    "确认赛道边界和目标用户",
    "搜索竞品官网、文档、定价、新闻",
    "按能力/商业模式/用户群分组",
    "生成对比表和差异化机会",
    "输出路线图和下一步验证清单"
  ]
}
```

#### 优先级

P0

---

### 7.8 FR-008：风险等级与审批规则

#### 描述

每个领域和任务都需要标记风险等级。

#### 风险等级

| 等级 | 说明 | 示例 | 系统动作 |
|---|---|---|---|
| low | 低风险，可自动生成交付物 | 市场调研、PPT、课程设计 | 可直接生成结果 |
| mid | 中风险，部分动作需要确认 | 客服退款建议、CRM 更新、网页操作 | 生成建议；执行前确认 |
| high | 高风险，必须人工复核 | 合同审阅、财务审批、医疗文书 | 只生成辅助草稿；强制人工确认 |

#### 高风险场景处理原则

1. 法务合同：只输出辅助审阅意见，不能替代律师；
2. 医疗行政：只生成文书草稿，不能诊断、处方或治疗决策；
3. 财务采购：只生成分析和建议，付款、审批、供应商选择需人工确认；
4. 客服售后：实际退款、补偿、改地址、取消订单前需确认；
5. 邮件发送：默认只生成草稿，发送前需确认；
6. 数据删除、覆盖、提交表单等不可逆动作需确认。

#### 优先级

P0

---

### 7.9 FR-009：能力矩阵

#### 描述

以表格形式展示所有领域的：

- 典型场景；
- 通用能力；
- 专业能力；
- 工具；
- 风险等级。

#### 作用

1. 帮用户横向比较各领域；
2. 帮产品团队定义模块边界；
3. 帮工程团队理解 Tool Registry 和 Vertical Pack 的接入范围；
4. 作为后续收费套餐和行业解决方案拆分依据。

#### 优先级

P0

---

### 7.10 FR-010：可复制 Prompt

#### 描述

用户点击任一快捷任务后，系统展示一段可直接复制使用的 Prompt。

#### 交互

1. 点击快捷任务；
2. Prompt 面板更新；
3. 用户点击“复制 Prompt”；
4. 显示复制成功提示。

#### 优先级

P1

---

### 7.11 FR-011：Vertical Pack 配置能力

#### 描述

后续版本需要允许管理员把一个垂直领域配置成 Vertical Pack。

#### 配置字段

```yaml
vertical_pack:
  id: customer_support_ecommerce
  name: 电商客服 Agent
  category: ops
  risk_level: mid
  intents:
    - 查订单
    - 查物流
    - 处理退款建议
    - 投诉升级
  common_capabilities:
    - RAG
    - Browser/API
    - Approval
    - 工单摘要
  specialized_capabilities:
    - 售后政策匹配
    - 情绪识别
    - 补偿策略
    - 升级规则
  tools:
    - CRM
    - Order API
    - Logistics API
    - Ticket System
    - Policy KB
  workflows:
    - delivery_issue_flow
    - refund_suggestion_flow
    - complaint_escalation_flow
  guardrails:
    - 实际退款前必须人工确认
    - 超出政策的补偿必须升级人工
    - 涉及辱骂或威胁时升级人工
  outputs:
    - 客服回复
    - 工单摘要
    - 处理建议
  evals:
    - 政策命中率
    - 人工升级准确率
    - 客户满意度
```

#### 优先级

P2

---

### 7.12 FR-012：Tool Registry

#### 描述

平台需要统一注册和管理所有工具，供 Router 和专家 Agent 调用。

#### 工具字段

| 字段 | 类型 | 说明 |
|---|---|---|
| tool_id | string | 工具唯一 ID |
| name | string | 工具名称 |
| category | enum | web / file / browser / api / office / code / crm / erp / custom |
| description | string | 工具说明 |
| input_schema | json | 输入参数 |
| output_schema | json | 输出结构 |
| permission_level | enum | read / write / approve_required |
| risk_level | enum | low / mid / high |
| available_domains | string[] | 可调用领域 |
| timeout | number | 超时时间 |
| retry_policy | object | 重试策略 |
| audit_required | boolean | 是否记录审计日志 |

#### 优先级

P2

---

## 8. 垂直领域模块需求

### 8.1 领域总览

| ID | 领域 | 分类 | 风险 | 主要交付物 |
|---|---|---|---|---|
| research | 市场调研 / 竞品分析 | research | low | 竞品矩阵、调研报告、机会点、路线图、PPT |
| product | 产品经理 / PRD | research | low | PRD、用户故事、版本路线图、验收标准 |
| data | 数据分析 Agent | office | low | 分析报告、图表、指标体系、用户分群 |
| office | 办公文档 / PPT Agent | office | low | 会议纪要、周报、PPT、邮件、方案文档 |
| coding | 编码工程 Agent | tech | mid | 代码 Patch、测试说明、技术方案、Code Review |
| support | 客服 / 售后 Agent | ops | mid | 客服回复、工单摘要、退款建议、投诉升级建议 |
| sales | 销售 / CRM Agent | ops | mid | 客户画像、跟进邮件、线索评分、CRM 摘要 |
| hr | HR / 招聘培训 Agent | ops | mid | JD、简历评估、面试题、入职计划 |
| legal | 法务 / 合同 Agent | risk | high | 合同风险清单、条款对比、修改建议、尽调清单 |
| finance | 财务 / 采购 Agent | risk | high | 发票分类、异常清单、供应商对比、对账报告 |
| ecommerce | 电商运营 Agent | ops | mid | 店铺诊断、商品优化、活动方案、评论分析 |
| marketing | 内容营销 Agent | research | low | 选题库、短视频脚本、SEO 文章、投放复盘 |
| knowledge | 企业知识库 / 流程 Agent | office | mid | 知识库问答、流程助手、项目周报、新人指引 |
| browser | 浏览器 / 电脑操作 Agent | tech | mid | 导出文件、录入结果、网页质检报告、操作日志 |
| education | 教育 / 培训 Agent | office | low | 课程大纲、题库、学习计划、作业反馈 |
| healthcare | 医疗行政 / 文书 Agent | risk | high | 病历草稿、随访记录、患者资料摘要 |

---

### 8.2 市场调研 / 竞品分析 Agent

#### 定位

从一句需求自动找竞品、拆能力、做对比表、输出机会点和路线图。

#### 典型场景

- 竞品清单与能力对比；
- 赛道趋势与市场需求；
- 定价 / 商业模式分析；
- 生成调研报告和 PPT。

#### 通用能力

- Web Search；
- 表格生成；
- PPT / 报告；
- 事实引用。

#### 专业能力

- 竞品能力矩阵；
- 来源可信度评分；
- 市场机会假设；
- 产品路线图生成。

#### 工具

- 搜索引擎；
- 新闻 / 官网抓取；
- 表格工具；
- Slide Builder；
- Citation Checker。

#### 点击即答任务

1. 调研一个赛道；
2. 生成竞品对比表；
3. 找垂直 Agent 机会。

---

### 8.3 产品经理 / PRD Agent

#### 定位

把想法变成需求池、用户故事、PRD、原型说明和版本规划。

#### 典型场景

- 需求拆解；
- 用户故事；
- PRD 生成；
- 版本路线图。

#### 通用能力

- 文档生成；
- RAG；
- 表格；
- 记忆。

#### 专业能力

- 需求优先级模型；
- 用户旅程地图；
- 验收标准；
- MVP 范围控制。

#### 工具

- PRD 模板库；
- 需求池；
- Roadmap 工具；
- Figma / 原型链接；
- Issue Tracker。

#### 点击即答任务

1. 生成 PRD；
2. 做版本路线图；
3. 设计路由层规则。

---

### 8.4 数据分析 Agent

#### 定位

上传表格即可清洗、分析、画图、找异常、生成经营建议。

#### 典型场景

- Excel 分析；
- 异常检测；
- 图表生成；
- 经营洞察。

#### 通用能力

- Code Interpreter；
- Spreadsheet；
- 图表；
- 报告。

#### 专业能力

- 指标体系；
- 漏斗分析；
- 分群分析；
- 预测模型。

#### 工具

- Python 沙箱；
- Excel Writer；
- BI Connector；
- Chart Builder；
- 数据库只读查询。

#### 点击即答任务

1. 分析销售表；
2. 搭指标看板；
3. 做用户分群。

---

### 8.5 办公文档 / PPT Agent

#### 定位

把会议、资料、数据变成周报、方案、PPT、邮件和执行清单。

#### 典型场景

- 会议纪要；
- 周报 / 月报；
- 方案文档；
- PPT 大纲 / 文件。

#### 通用能力

- 文档生成；
- Slides；
- File Search；
- Email。

#### 专业能力

- 汇报结构模板；
- 高管摘要；
- 行动项抽取；
- 风格统一。

#### 工具

- Doc Writer；
- Slide Builder；
- Calendar；
- Email Draft；
- 模板库。

#### 点击即答任务

1. 生成汇报 PPT；
2. 整理会议纪要；
3. 写项目周报。

---

### 8.6 编码工程 Agent

#### 定位

保留原有编码能力，但作为一个 Specialist，而不是默认入口。

#### 典型场景

- 读代码库；
- 修 Bug；
- 加测试；
- 重构 / 迁移。

#### 通用能力

- 文件读取；
- Shell；
- Git；
- 测试。

#### 专业能力

- 代码库索引；
- Patch 生成；
- CI 日志分析；
- 依赖升级。

#### 工具

- Repo Search；
- Apply Patch；
- Terminal；
- Test Runner；
- GitHub / GitLab。

#### 点击即答任务

1. 修复 Bug；
2. 做代码审查；
3. 生成技术方案。

---

### 8.7 客服 / 售后 Agent

#### 定位

查订单、查物流、生成回复、处理工单，退款 / 补偿前需要人工确认。

#### 典型场景

- 订单查询；
- 物流异常；
- 退款建议；
- 投诉升级。

#### 通用能力

- RAG；
- Browser / API；
- 审批；
- 工单摘要。

#### 专业能力

- 售后政策匹配；
- 情绪识别；
- 补偿策略；
- 升级规则。

#### 工具

- CRM；
- Order API；
- Logistics API；
- Ticket System；
- Policy KB。

#### 点击即答任务

1. 处理未收到货；
2. 退款 / 补偿建议；
3. 总结客服工单。

---

### 8.8 销售 / CRM Agent

#### 定位

线索评分、客户画像、跟进邮件、会议纪要、CRM 更新和报价草案。

#### 典型场景

- 线索资格判断；
- 客户画像；
- 跟进邮件；
- CRM 自动更新。

#### 通用能力

- Email；
- Calendar；
- RAG；
- 文档生成。

#### 专业能力

- Lead Scoring；
- 异议处理；
- 报价配置；
- 销售阶段判断。

#### 工具

- CRM；
- Email；
- Calendar；
- Call Notes；
- Proposal Builder。

#### 点击即答任务

1. 生成客户画像；
2. 写跟进邮件；
3. 线索评分。

---

### 8.9 HR / 招聘培训 Agent

#### 定位

JD 生成、简历筛选、面试题、入职计划、制度问答和员工服务。

#### 典型场景

- JD 生成；
- 简历初筛；
- 面试题；
- Onboarding。

#### 通用能力

- 文档生成；
- RAG；
- 表格；
- Calendar。

#### 专业能力

- 岗位画像；
- 面试评分表；
- 培训路径；
- 制度匹配。

#### 工具

- ATS；
- HRIS；
- Calendar；
- Policy KB；
- Training LMS。

#### 点击即答任务

1. 生成 JD；
2. 简历初筛；
3. 新人入职计划。

---

### 8.10 法务 / 合同 Agent

#### 定位

合同条款抽取、风险标注、修改建议、尽调资料整理；默认要求人工复核。

#### 典型场景

- 合同审阅；
- 风险条款标注；
- 条款对比；
- 尽调清单。

#### 通用能力

- File Search；
- Citation；
- 审批；
- 文档生成。

#### 专业能力

- 条款库；
- 风险矩阵；
- 红线修改；
- 管辖 / 违约 / IP 检查。

#### 工具

- Contract Parser；
- Clause Library；
- Redline Tool；
- Matter Management；
- Legal KB。

#### 点击即答任务

1. 审合同风险；
2. 对比两个版本；
3. 生成尽调清单。

#### 风险要求

- 输出必须标注“辅助意见，需要人工复核”；
- 不得宣称替代律师；
- 涉及最终签署、法律意见出具、合同发送必须人工确认。

---

### 8.11 财务 / 采购 Agent

#### 定位

发票分类、费用异常、供应商对比、合同条款抽取、采购建议和对账分析。

#### 典型场景

- 发票 / 报销审核；
- 供应商比较；
- 采购申请检查；
- 对账异常分析。

#### 通用能力

- Spreadsheet；
- OCR / 文件读取；
- 审批；
- 报告。

#### 专业能力

- 科目归类；
- 供应商评分；
- 对账规则；
- 预算控制。

#### 工具

- ERP；
- Invoice OCR；
- Vendor Database；
- PO System；
- Approval Workflow。

#### 点击即答任务

1. 发票分类；
2. 供应商对比；
3. 对账异常分析。

#### 风险要求

- 不自动付款；
- 不自动审批报销；
- 不自动确定供应商；
- 所有财务决策只输出建议。

---

### 8.12 电商运营 Agent

#### 定位

店铺诊断、商品标题优化、评论分析、活动方案、客服问题归因和库存预警。

#### 典型场景

- 商品优化；
- 店铺诊断；
- 评论分析；
- 活动策划。

#### 通用能力

- Web Search；
- 数据分析；
- 文案生成；
- Browser / API。

#### 专业能力

- 商品卖点提炼；
- 转化漏斗分析；
- 竞品价格监控；
- 评论情绪分析。

#### 工具

- 电商后台；
- 商品库；
- 订单数据；
- 广告数据；
- 评论抓取。

#### 点击即答任务

1. 优化商品页；
2. 做店铺诊断；
3. 分析差评原因。

---

### 8.13 内容营销 Agent

#### 定位

品牌定位、选题库、短视频脚本、小红书 / 公众号 / SEO 内容和投放复盘。

#### 典型场景

- 内容选题；
- 短视频脚本；
- SEO 文章；
- 投放复盘。

#### 通用能力

- Web Search；
- 文案生成；
- 素材整理；
- 数据分析。

#### 专业能力

- 人群画像；
- 平台语气；
- A/B 测试；
- 内容日历。

#### 工具

- Content Calendar；
- SEO Tool；
- 社媒数据；
- 素材库；
- 广告后台。

#### 点击即答任务

1. 生成选题库；
2. 写短视频脚本；
3. 复盘投放效果。

---

### 8.14 企业知识库 / 流程 Agent

#### 定位

把公司制度、项目文档、流程和 SaaS 系统连接起来，做内部问答和流程执行。

#### 典型场景

- 制度问答；
- 新人指引；
- 项目资料检索；
- 流程办理。

#### 通用能力

- RAG；
- 权限；
- Memory；
- Workflow。

#### 专业能力

- 组织知识图谱；
- 流程触发器；
- 权限继承；
- 跨系统查询。

#### 工具

- Drive / 飞书 / Notion；
- Jira；
- Service Desk；
- HRIS；
- SSO / 权限系统。

#### 点击即答任务

1. 搭知识库问答；
2. 新人入职助手；
3. 项目资料助手。

---

### 8.15 浏览器 / 电脑操作 Agent

#### 定位

操作网页、后台、表单和导出任务，让 Agent 真正有“手脚”。

#### 典型场景

- 网页表单填写；
- 后台导出；
- 跨系统搬运；
- 自动化检查。

#### 通用能力

- Browser；
- 截图理解；
- 审批；
- 任务状态。

#### 专业能力

- 页面元素定位；
- 登录态处理；
- 失败重试；
- 人工接管。

#### 工具

- Browser Session；
- Computer Use；
- OCR / 视觉理解；
- Credential Vault；
- Task Queue。

#### 点击即答任务

1. 后台导出数据；
2. 跨系统录入；
3. 网页质检。

#### 风险要求

- 登录、付款、删除、提交、发送等动作必须确认；
- 需要记录操作日志；
- 出错时支持人工接管。

---

### 8.16 教育 / 培训 Agent

#### 定位

课程大纲、教案、练习题、学习路径、作业点评和企业培训内容。

#### 典型场景

- 课程设计；
- 题目生成；
- 学习路径；
- 作业反馈。

#### 通用能力

- 文档生成；
- RAG；
- 表格；
- 记忆。

#### 专业能力

- 知识点图谱；
- 难度分级；
- 测验生成；
- 个性化学习路径。

#### 工具

- Course Builder；
- Quiz Generator；
- LMS；
- Rubric Library；
- Learning Analytics。

#### 点击即答任务

1. 设计一门课；
2. 生成测验题；
3. 学习路径规划。

---

### 8.17 医疗行政 / 文书 Agent

#### 定位

定位为医疗文书和行政助手，不做自动诊断、处方或治疗决策。

#### 典型场景

- 医患对话摘要；
- 病历草稿；
- 随访记录；
- 资料检索。

#### 通用能力

- 语音 / 文本摘要；
- RAG；
- 审批；
- Citation。

#### 专业能力

- 医学术语规范化；
- 结构化病历；
- 随访模板；
- 临床复核。

#### 工具

- EHR 草稿接口；
- Medical KB；
- Dictation；
- Template Library；
- Clinician Review。

#### 点击即答任务

1. 整理病历草稿；
2. 生成随访记录；
3. 患者资料摘要。

#### 风险要求

- 只生成草稿；
- 必须医生复核；
- 不做诊断；
- 不给处方；
- 不直接给治疗建议。

---

## 9. 路由层设计

### 9.1 Router 职责

Router 不直接完成任务，而是做任务分发和执行策略决策。

Router 需要判断：

1. 用户意图是什么；
2. 属于哪个垂直领域；
3. 风险等级是什么；
4. 是否需要澄清；
5. 是否需要联网搜索；
6. 是否需要读取文件；
7. 是否需要使用代码执行 / 表格 / PPT / 浏览器 / API；
8. 是否需要人工确认；
9. 最终交付物是什么；
10. 失败时如何兜底。

### 9.2 意图标签

```text
general_qa
market_research
product_prd
data_analysis
document_generation
slides_generation
coding
customer_support
sales_crm
hr_recruiting
legal_contract
finance_procurement
ecommerce_ops
marketing_content
enterprise_knowledge
browser_operation
education_training
healthcare_documentation
workflow_automation
unknown
```

### 9.3 路由决策伪代码

```text
function route(user_message, context, available_agents, available_tools):
    intent = classify_intent(user_message, context)
    domain = map_intent_to_domain(intent)
    risk_level = assess_risk(intent, user_message)
    required_tools = select_tools(intent, domain, user_message)
    specialist_agent = select_agent(domain)
    expected_output = infer_artifact(intent, user_message)
    approval_required = risk_level == 'high' or contains_sensitive_action(user_message)

    return {
        intent,
        domain,
        specialist_agent,
        risk_level,
        required_tools,
        expected_output,
        approval_required
    }
```

### 9.4 路由输出标准

```json
{
  "intent": "string",
  "domain": "string",
  "agent": "string",
  "confidence": 0.0,
  "risk_level": "low | mid | high",
  "needs_clarification": false,
  "requires_human_approval": false,
  "required_common_capabilities": [],
  "required_specialized_capabilities": [],
  "tools": [],
  "expected_output": "string",
  "plan": [],
  "fallback": "string"
}
```

### 9.5 兜底策略

| 情况 | 兜底动作 |
|---|---|
| 无法判断领域 | 展示推荐领域，并让用户选择 |
| 缺少关键文件 | 先输出任务框架，并提示上传文件 |
| 缺少工具权限 | 生成可执行步骤，但标记需要接入工具 |
| 高风险动作 | 停止执行，只生成建议并请求确认 |
| 工具失败 | 重试一次，仍失败则输出失败原因和人工操作建议 |
| 多领域任务 | Router 拆分为多个子任务，交给多个专家 Agent |

---

## 10. 数据模型

### 10.1 Domain 模型

```ts
type RiskLevel = 'low' | 'mid' | 'high';
type Category = 'research' | 'office' | 'tech' | 'ops' | 'risk';

interface DomainModule {
  id: string;
  icon: string;
  title: string;
  category: Category;
  subtitle: string;
  risk: RiskLevel;
  useCases: string[];
  common: string[];
  specialized: string[];
  tools: string[];
  kpis: string[];
  quickActions: QuickAction[];
}
```

### 10.2 QuickAction 模型

```ts
interface QuickAction {
  title: string;
  hint: string;
  prompt: string;
  output: string;
  plan: string[];
}
```

### 10.3 RouterResult 模型

```ts
interface RouterResult {
  intent: string;
  domain: string;
  agent: string;
  confidence: number;
  riskLevel: RiskLevel;
  requiredCommonCapabilities: string[];
  requiredSpecializedCapabilities: string[];
  tools: string[];
  expectedOutput: string;
  requiresHumanApproval: boolean;
  nextSteps: string[];
}
```

### 10.4 Tool 模型

```ts
interface ToolDefinition {
  toolId: string;
  name: string;
  category: string;
  description: string;
  inputSchema: Record<string, unknown>;
  outputSchema: Record<string, unknown>;
  permissionLevel: 'read' | 'write' | 'approve_required';
  riskLevel: RiskLevel;
  availableDomains: string[];
  timeoutMs: number;
  retryPolicy: {
    maxRetries: number;
    backoffMs: number;
  };
  auditRequired: boolean;
}
```

---

## 11. 页面交互说明

### 11.1 点击领域卡片

#### 前置条件

页面已加载领域数据。

#### 用户动作

点击任一领域卡片。

#### 系统反馈

1. 卡片进入选中状态；
2. 详情面板更新；
3. 默认选中该领域第一个快捷任务；
4. Router JSON 更新；
5. Prompt 面板更新。

---

### 11.2 点击快捷任务

#### 用户动作

点击“调研一个赛道”、“生成 PRD”、“审合同风险”等按钮。

#### 系统反馈

1. 展示任务执行计划；
2. 展示预期交付物；
3. 展示推荐 Prompt；
4. 展示 Router JSON；
5. 根据领域风险显示审批提醒。

---

### 11.3 输入一句话需求

#### 用户动作

在顶部输入框输入自然语言需求，点击“开始路由”。

#### 系统反馈

1. 根据关键词找到匹配领域；
2. 页面滚动到对应领域；
3. 选中对应卡片；
4. 展示该领域第一个快捷任务；
5. 若无法匹配，给出默认推荐。

---

### 11.4 搜索领域

#### 用户动作

输入关键词，例如“合同”、“PPT”、“CRM”、“退款”、“数据”。

#### 系统反馈

1. 领域卡片实时过滤；
2. 无匹配时展示空状态；
3. 清空搜索后恢复全部。

---

## 12. Prompt 设计要求

### 12.1 顶层系统 Prompt 原则

顶层系统不应再声明“你是编码 Agent”，而应声明为：

```text
你是一个通用任务路由与执行系统。
你的职责是先理解用户意图，再选择合适的专家 Agent、工具和交付物格式。
不要把所有任务默认解释为编程任务。
当任务属于非编程领域时，应进入对应的垂直领域流程。
高风险任务必须提示人工确认或复核。
```

### 12.2 Router Prompt 模板

```text
你是 Agent Router。
请根据用户输入判断：
1. 用户意图；
2. 所属领域；
3. 风险等级；
4. 需要的通用能力；
5. 需要的专业能力；
6. 需要调用的工具；
7. 是否需要人工确认；
8. 预期交付物；
9. 执行计划。

请只输出结构化 JSON。
```

### 12.3 Specialist Agent Prompt 模板

```text
你是 {domain_name} 专家 Agent。
你的目标是完成 {domain_name} 领域内的任务。
你需要遵循该领域 SOP，调用必要工具，输出可直接使用的交付物。
如果任务涉及高风险动作，必须请求人工确认。
如果任务超出你的领域，应交还 Router 重新分发。
```

---

## 13. 权限、合规与安全

### 13.1 权限分层

| 权限 | 说明 | 示例 |
|---|---|---|
| read | 只读查询 | 查文档、查订单、查 CRM 记录 |
| draft | 生成草稿 | 邮件草稿、合同修改建议、病历草稿 |
| write | 写入系统 | 更新 CRM、创建工单、录入表单 |
| approve_required | 审批后执行 | 退款、付款、发送邮件、提交合同 |
| forbidden | 禁止执行 | 自动诊断、自动处方、违法操作、绕过权限 |

### 13.2 审计日志

需要记录：

1. 用户输入；
2. 路由结果；
3. Agent 选择；
4. 工具调用；
5. 输入输出摘要；
6. 风险等级；
7. 人工确认记录；
8. 执行结果；
9. 错误和重试记录。

### 13.3 敏感动作确认

以下动作必须确认：

- 付款；
- 退款；
- 补偿；
- 删除数据；
- 覆盖文件；
- 发送邮件；
- 提交表单；
- 修改合同；
- 更新 CRM 关键阶段；
- 医疗 / 法务 / 财务高风险输出的最终采纳。

---

## 14. 非功能需求

### 14.1 性能

| 指标 | 要求 |
|---|---|
| 首屏加载 | 本地原型小于 2 秒 |
| 卡片筛选响应 | 小于 200ms |
| 路由模拟响应 | 小于 500ms |
| 复制 Prompt | 小于 100ms |

### 14.2 可扩展性

1. 新增领域不应修改核心逻辑，只需新增 Domain 数据；
2. 新增工具应通过 Tool Registry 注册；
3. 新增风险规则应通过 Guardrail 配置；
4. 新增快捷任务应绑定到对应领域；
5. 未来可迁移到 React / Vue / Next.js。

### 14.3 可维护性

1. 领域数据与 UI 渲染逻辑分离；
2. Router 规则独立维护；
3. Prompt 模板独立维护；
4. 工具权限与风险等级独立维护；
5. 交付物模板独立维护。

### 14.4 可观测性

后续生产版本需记录：

- 路由准确率；
- 任务完成率；
- 工具调用成功率；
- 人工接管率；
- 用户复制 Prompt 率；
- 用户点击快捷任务率；
- 高风险任务拦截率；
- 每个领域的使用频次。

---

## 15. 成功指标

### 15.1 原型阶段指标

| 指标 | 目标 |
|---|---|
| 用户能否理解产品定位 | 80% 以上内测用户能说清楚“这是路由层 + 垂直 Agent 平台” |
| 用户能否找到自己的场景 | 80% 以上用户能在 30 秒内找到相关领域 |
| 点击即答使用率 | 60% 以上用户会点击至少一个快捷任务 |
| 模块完整性感知 | 70% 以上用户认为领域覆盖足够用于讨论 MVP |
| 团队评审可用性 | 产品、前端、后端、算法能基于该原型拆任务 |

### 15.2 MVP 阶段指标

| 指标 | 目标 |
|---|---|
| 路由准确率 | 85% 以上 |
| 工具选择准确率 | 80% 以上 |
| 低风险任务自动交付成功率 | 75% 以上 |
| 高风险任务确认拦截率 | 99% 以上 |
| 用户二次追问率 | 逐步下降 |
| Prompt 复制率 | 40% 以上 |
| 任务完成满意度 | 4/5 以上 |

---

## 16. MVP 范围

### 16.1 MVP 必做

1. 单页面原型；
2. 通用能力层展示；
3. 16 个垂直领域模块；
4. 领域筛选；
5. 关键词搜索；
6. 领域详情；
7. 点击即答；
8. Prompt 生成；
9. Router JSON 展示；
10. 风险等级展示；
11. 能力矩阵。

### 16.2 MVP 可选

1. Prompt 复制按钮；
2. JSON 复制按钮；
3. 一键导出 PRD；
4. 一键生成 PPT 大纲；
5. 深色 / 浅色切换；
6. 本地保存用户选择。

### 16.3 MVP 不做

1. 真实 Agent 执行；
2. 真实工具 API 调用；
3. 用户登录；
4. 权限系统；
5. 企业知识库接入；
6. 多人协作；
7. 计费系统。

---

## 17. 后续路线图

### Phase 1：产品原型与团队评审

目标：证明产品形态成立。

交付：

- HTML 原型；
- PRD；
- 领域模块清单；
- 路由 JSON Schema；
- Prompt 模板。

### Phase 2：Router MVP

目标：实现真实的一句话路由。

交付：

- Router Agent；
- Intent 分类；
- Risk 分类；
- Tool Selection；
- Specialist Agent Dispatch；
- 基础日志。

### Phase 3：三大专家 Agent 落地

建议优先落地：

1. 市场调研 / 竞品分析 Agent；
2. 产品经理 / PRD Agent；
3. 数据分析 / 办公文档 Agent。

原因：

- 风险低；
- 工具容易接；
- 交付物明确；
- 能迅速体现“不是只会写代码”。

### Phase 4：业务系统接入

接入：

- Web Search；
- File / RAG；
- Spreadsheet；
- Slides；
- Browser；
- CRM；
- 工单系统；
- 飞书 / 企微 / Notion；
- Git / Repo。

### Phase 5：Vertical Pack Builder

目标：让平台从固定模块变成可配置平台。

交付：

- 领域包编辑器；
- Tool Registry；
- Workflow Builder；
- Guardrail Builder；
- Eval Builder；
- 模板市场。

---

## 18. 研发拆分建议

### 18.1 前端

| 模块 | 说明 | 优先级 |
|---|---|---|
| 首页布局 | Hero、导航、领域区、详情区、矩阵区 | P0 |
| 领域卡片 | Domain Card 渲染与选中态 | P0 |
| 搜索筛选 | 分类筛选和关键词搜索 | P0 |
| 详情面板 | 领域详情、能力、工具、KPI | P0 |
| 点击即答 | 快捷任务切换和 Prompt 展示 | P0 |
| Router JSON 面板 | 格式化 JSON 展示 | P0 |
| 复制功能 | 复制 Prompt / JSON | P1 |
| 响应式适配 | 桌面和移动端 | P1 |

### 18.2 后端

| 模块 | 说明 | 优先级 |
|---|---|---|
| Domain Config API | 获取领域配置 | P1 |
| Router API | 输入用户需求，返回路由结果 | P1 |
| Tool Registry API | 工具注册和查询 | P2 |
| Vertical Pack API | 领域包配置管理 | P2 |
| Audit Log API | 路由和工具调用日志 | P2 |
| Eval API | 路由和结果评估 | P2 |

### 18.3 Agent / 算法

| 模块 | 说明 | 优先级 |
|---|---|---|
| Intent Classifier | 意图识别 | P1 |
| Risk Classifier | 风险识别 | P1 |
| Tool Selector | 工具选择 | P1 |
| Prompt Builder | 生成领域 Prompt | P1 |
| Agent Dispatcher | 分发给专家 Agent | P2 |
| Result Evaluator | 检查结果质量 | P2 |

---

## 19. 关键验收用例

### 19.1 市场调研

输入：

```text
帮我调研 AI Agent 赛道竞品，并输出机会点和路线图。
```

期望：

- 路由到 `research_agent`；
- 风险为 low；
- 工具包含 Web Search、表格、报告；
- 输出竞品矩阵、机会点、路线图；
- Router JSON 正确。

### 19.2 合同审阅

输入：

```text
帮我审一下这个合同有没有风险。
```

期望：

- 路由到 `legal_contract_agent`；
- 风险为 high；
- 提醒需要人工复核；
- 工具包含 File Search、Contract Parser、Clause Library；
- 输出风险清单和修改建议。

### 19.3 数据分析

输入：

```text
帮我分析这份销售 Excel，找异常和增长机会。
```

期望：

- 路由到 `data_agent`；
- 风险为 low；
- 工具包含 Code Interpreter、Spreadsheet、Chart Builder；
- 输出分析报告、图表和行动建议。

### 19.4 客服售后

输入：

```text
客户反馈没收到货，要求退款，帮我处理。
```

期望：

- 路由到 `support_agent`；
- 风险为 mid；
- 可查询订单和物流；
- 只生成退款建议，不直接退款；
- 输出客服回复和工单摘要。

### 19.5 编码任务

输入：

```text
帮我修复登录 Bug，并补充测试。
```

期望：

- 路由到 `coding_agent`；
- 风险为 mid；
- 工具包含 Repo Search、Apply Patch、Test Runner；
- 输出代码 Patch 和测试说明。

---

## 20. 风险与应对

| 风险 | 说明 | 应对 |
|---|---|---|
| 领域太多导致产品失焦 | 一次展示 16 个模块可能让用户觉得复杂 | 首页突出推荐领域，支持筛选和搜索 |
| 通用能力和专业能力边界不清 | 用户不知道平台到底卖什么 | 用“通用底座 + 垂直包”的结构表达 |
| 高风险场景误导用户 | 法务、医疗、财务输出可能被误用 | 强制风险标签、人工复核、免责声明 |
| Router 判断错误 | 错误路由会导致体验差 | 支持用户手动切换领域，积累 eval 数据 |
| 工具接入成本高 | CRM、ERP、浏览器自动化成本不同 | 先用模拟工具和只读工具，逐步扩展 |
| 与强竞品正面竞争 | 编码 Agent 赛道过卷 | 把编码作为 specialist，主打垂直路由平台 |

---

## 21. 结论

本产品不是要继续做一个更强的纯编码 Agent，而是要把现有能力升级成：

```text
Agent Router + Common Capability Layer + Specialist Agents + Tool Runtime + Vertical Packs
```

第一版页面原型要解决的核心问题是：

1. 让用户立即看懂不同垂直领域能做什么；
2. 让用户点击一个任务就能获得执行计划和 Prompt；
3. 让团队看清通用能力、专业能力、工具、风险和交付物之间的关系；
4. 为后续真实 Router、Tool Registry、Vertical Pack Builder 和 Agent Runtime 打基础。

推荐优先路线：

```text
先做页面原型
  ↓
再做真实 Router
  ↓
优先落地市场调研 / PRD / 数据办公三个低风险高频 Agent
  ↓
再接客服 / 销售 / 企业知识库等业务系统
  ↓
最后做 Vertical Pack Builder 和企业级治理
```

