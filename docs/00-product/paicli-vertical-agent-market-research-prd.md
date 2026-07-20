# PaiCLI 垂直领域 Agent 市场调研与产品 PRD

> **路线状态说明（2026-07-10）**：本文保留为历史市场调研，不再决定第 30-47 期执行优先级。文中的“先做企业知识库客服”等建议已被制造业 AI 业务工作台路线替代；RAG、Evidence 和飞书连接能力改为嵌入报价、排产、BI 与飞书/RPA 项目。当前路线见 `paicli-manufacturing-ai-workbench-roadmap-30-47.md`。

> 文档版本：v0.1  
> 调研日期：2026-07-05  
> 文档目的：调研市面上垂直领域 Agent 的产品形态、行业方向、竞品功能和落地路径，为 PaiCLI 从“编程 Agent 底座”升级为“垂直领域 Agent 产品”提供决策依据。  
> 相关本地资料：`docs/00-product/agent_vertical_router_prd.md`、`docs/00-product/feature-inventory-and-prototype-brief.md`、`docs/00-product/agent_vertical_router_workspace_v3.html`

---

## 1. 核心判断

PaiCLI 的编程 Agent 能力不是终点，而是垂直领域 Agent 的底座。真正有产品化价值的方向不是“再做一个 Claude Code”，而是把 PaiCLI 已有的工具调用、文件读写、联网搜索、RAG、Memory、MCP、审批、Runtime API、微信通道等能力，包装成能在具体业务场景里交付结果的垂直 Agent。

从竞品看，垂直领域 Agent 的主流落地方式不是泛泛聊天，而是围绕一个岗位或流程闭环：

```text
行业知识 / 私有数据
  + 可执行工具 / 业务系统连接
  + 标准 SOP / 工作流
  + 人工审批 / 交接
  + 质检 / 评估 / 指标
  = 一个可被企业购买的垂直 Agent
```

因此 PaiCLI 的产品方向应从“Coding Agent”调整为：

```text
编程 Agent 底座
  -> 通用任务执行引擎
  -> 垂直领域 Pack
  -> 可配置 Vertical Agent 平台
```

第一阶段不建议直接同时深做所有行业。更合理的路径是选择 2 到 3 个最容易由 PaiCLI 现有能力支撑的垂直方向，做出可演示、可交付、可收费的闭环。

---

## 2. 调研网站清单

本次调研优先看已经有商业产品形态的垂直 Agent，而不是纯模型、纯工作流框架或单纯聊天机器人。

### 2.1 客服 / CX Agent

| 产品 | 网站 | 关注点 |
|---|---|---|
| Fin / Intercom | https://fin.ai/、https://www.intercom.com/ | AI 客服 Agent、按 resolution outcome 收费、多渠道支持、外部系统动作 |
| Zendesk AI Agents | https://www.zendesk.com/service/ai/ai-agents/ | 客服 AI Agent、工单系统、知识源、QA、分析、MCP 趋势 |
| Ada | https://www.ada.cx/ | 企业级客服自动化、chat / voice / email / social、多渠道自动解决 |
| Sierra | https://sierra.ai/ | 企业 CX Agent、Agent Studio、品牌语气、多渠道、洞察和优化 |
| Decagon | https://decagon.ai/ | 企业客服 Agent、复杂问题处理、Agent Operating Procedures |

### 2.2 销售 / GTM / SDR Agent

| 产品 | 网站 | 关注点 |
|---|---|---|
| Clay | https://www.clay.com/ | GTM 数据表、线索富集、AI research、外呼/邮件自动化 |
| 11x Alice / Julian | https://www.11x.ai/ | AI SDR、市场数据追踪、自动找客户、自动触达、约会 |
| Artisan Ava | https://www.artisan.co/ai-sales-agent | AI BDR、找线索、写个性化邮件、处理回复、预约会议 |
| Qualified Piper | https://www.qualified.com/ | Inbound AI SDR、网站访客识别、实时对话、会议转化 |
| Salesforce Agentforce | https://www.salesforce.com/agentforce/ | CRM 原生 Agent，服务、销售、营销等业务动作 |

### 2.3 法务 / 合同 / 尽调 Agent

| 产品 | 网站 | 关注点 |
|---|---|---|
| Harvey | https://www.harvey.ai/ | 法律和专业服务 Agent，合同分析、尽调、法律研究、复杂 workflow |
| Spellbook | https://spellbook.com/ | Word 内合同审阅和起草，redline、条款建议、合同风险 |
| Legora | https://legora.com/ | 法律协作 AI、研究、审阅、起草，强调律师工作流 |
| Hebbia | https://www.hebbia.com/ | 金融 / 法务 / 咨询文档分析，高风险决策的引用和证据链 |

### 2.4 企业流程 / IT / HR / 财务 / 采购 Agent

| 产品 | 网站 | 关注点 |
|---|---|---|
| Microsoft Copilot Studio | https://learn.microsoft.com/en-us/microsoft-copilot-studio/ | 企业 Agent Builder、连接器、知识源、审批、Power Automate |
| ServiceNow AI Agents | https://www.servicenow.com/products/ai-agents.html | IT、客服、HR 等流程 Agent，工单和企业流程自动化 |
| IBM watsonx Orchestrate | https://www.ibm.com/products/watsonx-orchestrate | HR、销售、财务、采购流程自动化，无代码 Agent 编排 |
| Salesforce Agentforce | https://www.salesforce.com/agentforce/how-it-works/ | 数据、推理、动作三件套，连接 CRM 和 API 完成业务任务 |

### 2.5 通用 Agent Builder / 中国生态

| 产品 | 网站 | 关注点 |
|---|---|---|
| Dify | https://dify.ai/ | Agentic workflow、RAG pipeline、集成、可观测性 |
| Coze / Coze Studio | https://www.coze.com/、https://github.com/coze-dev/coze-studio | workflow、插件、知识库、变量、可视化搭建 |
| 阿里云百炼 Model Studio | https://help.aliyun.com/en/document_detail/2842749.html | Agent 应用、知识库、插件、workflow、应用数据 |
| Tencent Cloud ADP | https://adp.tencentcloud.com/en | RAG + workflow + multi-agent 企业 Agent 平台 |

---

## 3. 行业共性：垂直 Agent 到底在卖什么

### 3.1 不是卖聊天，而是卖岗位任务结果

客服 Agent 卖的是“解决一张工单”；销售 Agent 卖的是“生成 pipeline / 预约会议”；法律 Agent 卖的是“完成合同审阅 / 尽调表 / 法律研究”；HR / IT Agent 卖的是“解决一个员工请求 / 路由一个 case / 更新一个系统记录”。

对 PaiCLI 的启发：

- UI 不应只叫 Chat，而要叫 Work / Task / Case / Matter / Campaign / Report。
- 每个垂直 Agent 要有明确交付物。
- 成功指标不能是“回复了多少字”，而是“完成了多少任务、节省多少时间、减少多少人工介入”。

### 3.2 垂直 Agent 的标准组件

| 组件 | 行业表现 | PaiCLI 对应能力 |
|---|---|---|
| 行业知识 | 帮助中心、合同库、销售资料、HR 政策、财务制度 | RAG、PAI.md、Memory、项目文件 |
| 工作流 SOP | 客服处理流程、销售外呼流程、合同审阅 checklist | Plan+DAG、Skill、Workflow 文档 |
| 工具动作 | 更新工单、查订单、写 CRM、发邮件、生成文档 | MCP、内置工具、Runtime API、浏览器控制 |
| 人工审批 | 退款、发邮件、签合同、修改系统记录 | HITL、权限规则、审批中心 |
| 交付物 | 回复、工单记录、邮件、表格、合同 redline、报告 | Markdown、HTML、文件写入、artifact |
| 评估指标 | resolution rate、CSAT、meeting booked、risk found、time saved | AuditLog、事件流、任务统计 |

### 3.3 行业正在从 Copilot 走向 Worker

很多产品不再叫 assistant，而开始叫 agent、digital worker、AI employee。典型特征：

- 有角色：客服、SDR、合同律师、HR case handler、IT helpdesk。
- 有目标：解决问题、预约会议、完成审阅、路由工单。
- 有工具：CRM、helpdesk、邮箱、电话、知识库、合同库。
- 有边界：权限、审批、升级人工、日志。
- 有指标：按结果收费或按任务衡量。

对 PaiCLI 的启发：垂直 Agent 不应该只是“提示词模板”，而应该是“角色 + 工具 + SOP + 交付物 + 指标”的组合包。

---

## 4. 垂直方向调研

## 4.1 客服 / Customer Support Agent

### 代表竞品

- Fin / Intercom
- Zendesk AI Agents
- Ada
- Sierra
- Decagon

### 竞品怎么做

客服 Agent 是目前最成熟的垂直 Agent 方向。它们通常接入：

- Help Center / 知识库；
- 历史工单；
- 客户资料；
- 订单 / 订阅 / 物流 / 账单系统；
- chat、email、voice、WhatsApp、SMS 等渠道；
- 人工客服工作台。

功能从“回答 FAQ”升级到：

- 自动理解客户问题；
- 基于知识库生成回答；
- 查订单、查账号、查物流、改状态；
- 判断是否需要升级人工；
- 为人工客服总结上下文；
- 质检 AI 和人工客服表现；
- 分析为什么转人工、为什么失败；
- 自动改进知识库和 Agent 行为。

### 关键功能清单

| 功能 | 说明 |
|---|---|
| 多渠道接入 | chat、email、voice、SMS、WhatsApp、站内消息 |
| 知识库问答 | 从帮助中心、PDF、Google Drive、SharePoint 等取答案 |
| 业务动作 | 查订单、改地址、退款申请、重发邮件、创建工单 |
| 人工交接 | 识别复杂/高风险问题，带上下文转人工 |
| 质检与分析 | resolution rate、CSAT、转人工原因、失败问题聚类 |
| Agent 优化 | 从未解决问题中生成知识补充或流程改进建议 |

### PaiCLI 可切入点

适合先做。原因：

- PaiCLI 已有 RAG、web、文件、MCP、Runtime API、微信通道；
- 客服场景有明确输入和输出；
- 可先做“知识库客服 + 工单草稿”，暂不直接改真实系统；
- 后续可接飞书、企业微信、Zendesk、Intercom、Shopify、CRM。

### MVP 建议

先做“企业知识库客服 Agent”：

```text
上传/导入帮助文档
  -> 用户提问
  -> Agent 引用来源回答
  -> 判断置信度
  -> 生成工单摘要
  -> 高风险问题转人工
  -> 记录未解决问题
```

第一版不做自动退款、不做自动改订单、不做自动承诺赔付。

---

## 4.2 销售 / SDR / GTM Agent

### 代表竞品

- Clay
- 11x Alice / Julian
- Artisan Ava
- Qualified Piper
- Salesforce Agentforce

### 竞品怎么做

销售 Agent 不是简单写邮件，而是围绕获客链路：

```text
定义 ICP
  -> 找公司 / 找联系人
  -> 富集数据
  -> 研究公司和联系人
  -> 评分和分层
  -> 生成个性化话术
  -> 多渠道触达
  -> 处理回复
  -> 预约会议
  -> 写入 CRM
```

Clay 更像 GTM 工程平台，用表格 + 数据源 + AI 研究 + 自动化来做增长流程。11x 和 Artisan 更像 AI SDR / AI BDR，直接包装成“数字销售员工”。Qualified 更聚焦 inbound，识别网站高意向访客并转化会议。

### 关键功能清单

| 功能 | 说明 |
|---|---|
| ICP 定义 | 输入目标客户画像、行业、地区、规模、技术栈 |
| 线索发现 | 找公司、找联系人、找邮箱、找 LinkedIn |
| 数据富集 | 公司规模、融资、招聘、技术栈、新闻、意图信号 |
| Lead scoring | 给客户打分，排序优先级 |
| 个性化研究 | 针对公司和联系人生成个性化洞察 |
| 外呼序列 | 邮件、LinkedIn、电话、短信 |
| 回复处理 | 识别正向回复、异议、退订、转人工 |
| 会议预约 | 接日历，自动约时间 |
| CRM 同步 | 写入 Salesforce / HubSpot / Apollo |

### PaiCLI 可切入点

适合做，但要谨慎。原因：

- PaiCLI 的 web_search、web_fetch、浏览器、文档生成能力适合“线索研究”和“竞品/客户调研”；
- 但自动发邮件、自动加 LinkedIn、自动写 CRM 涉及账号、合规、反垃圾邮件；
- 中国市场还涉及企微、飞书、微信生态，接入价值高但合规边界要清楚。

### MVP 建议

先做“销售研究 Agent”，不要一上来做自动外呼：

```text
输入目标行业 / 公司列表
  -> 自动抓官网、新闻、招聘、融资、技术栈
  -> 生成客户画像
  -> 评分和排序
  -> 生成个性化触达草稿
  -> 人工确认后导出 CSV / Markdown
```

第一版不自动发送邮件、不自动 LinkedIn 私信、不自动写 CRM。

---

## 4.3 法务 / 合同 / 尽调 Agent

### 代表竞品

- Harvey
- Spellbook
- Legora
- Hebbia

### 竞品怎么做

法律 Agent 的核心不是聊天，而是高风险文档工作：

- 合同审阅；
- 条款风险识别；
- redline；
- 法律研究；
- 尽调文档批量分析；
- 生成 memo；
- 多文档问答和引用；
- 人工律师审核。

Harvey 更偏大型律所和企业法务，覆盖法律研究、合同分析、尽调、复杂 workflow。Spellbook 更聚焦合同审阅和起草，而且直接嵌入 Word。Hebbia 更偏金融、法律、咨询中的大量文档分析，强调证据和引用。

### 关键功能清单

| 功能 | 说明 |
|---|---|
| 合同上传 | PDF / Word / 文档库 |
| 条款抽取 | 付款、赔偿、违约、终止、知识产权、保密 |
| 风险标注 | 高/中/低风险，说明原因 |
| Redline 建议 | 修改条款、替换措辞 |
| Playbook | 按公司法务标准审查 |
| 尽调表 | 批量合同提取字段，生成表格 |
| 法律研究 | 搜索法规、案例、内部知识 |
| 证据链 | 每个结论必须引用原文位置 |
| 人工复核 | 律师批准后才能输出正式意见 |

### PaiCLI 可切入点

适合做“合同审阅辅助”和“尽调资料整理”，但不能宣称替代律师。

PaiCLI 的优势：

- 文件读取、RAG、表格生成、Markdown 报告、审批；
- 可把合同拆成结构化风险清单；
- 可以做本地私有部署，适合法务敏感数据。

### MVP 建议

先做“合同风险清单 Agent”：

```text
上传合同
  -> 抽取关键条款
  -> 对照 playbook
  -> 生成风险清单
  -> 给修改建议
  -> 输出 Markdown / Excel
  -> 强制人工复核
```

第一版不做自动法律结论、不做案件策略、不做自动签署。

---

## 4.4 企业流程 / IT / HR / 财务 / 采购 Agent

### 代表竞品

- Microsoft Copilot Studio
- ServiceNow AI Agents
- IBM watsonx Orchestrate
- Salesforce Agentforce

### 竞品怎么做

这类产品不是单点工具，而是企业内部 Agent 平台。它们围绕系统连接和流程自动化：

- 连接 Microsoft 365、Dynamics、SharePoint、Dataverse；
- 连接 ServiceNow 工单、HR、ITSM、CSM；
- 连接 Salesforce CRM、Data Cloud、Slack；
- 连接 HR、采购、财务系统；
- 支持审批、治理、权限、DLP、审计；
- 支持低代码构建 Agent / workflow。

### 关键功能清单

| 功能 | 说明 |
|---|---|
| 企业数据连接 | SharePoint、CRM、工单、HRIS、财务、采购 |
| 工作流 | 请假、报销、采购、IT 工单、员工入职 |
| 审批 | 多级审批、AI 审批建议、人工确认 |
| 权限 | 按用户身份访问数据，遵循系统权限 |
| 审计 | 记录 Agent 看了什么、改了什么、为什么改 |
| Builder | 自然语言或低代码创建 Agent |
| 监控 | Agent 状态、安全状态、性能、失败 |

### PaiCLI 可切入点

这是长期方向，不适合第一版重做 ServiceNow / Copilot Studio。

但 PaiCLI 可以走“轻量企业流程 Agent”：

- 先接飞书 / 企业微信 / 钉钉 / 本地文档；
- 做内部知识问答、任务派发、日报周报、会议纪要、审批草稿；
- 不直接改 ERP / 财务系统；
- 用 MCP 做系统连接扩展。

### MVP 建议

先做“内部运营助手 Agent”：

```text
读取制度文档 / 飞书文档 / 项目文件
  -> 回答员工问题
  -> 生成申请草稿 / 工单草稿 / 周报
  -> 推荐办理流程
  -> 人工确认后发送或提交
```

---

## 4.5 知识管理 / 企业搜索 / 研究分析 Agent

### 代表竞品

- Hebbia
- Glean
- Dify / Coze / 百炼 / 腾讯 ADP
- Harvey 的 Vault 类能力

### 竞品怎么做

这类产品的核心是“把大量文档变成可行动的分析结果”：

- 上传文件或连接知识库；
- 建索引；
- 多文档问答；
- 输出有引用的结论；
- 批量提取表格；
- 生成 memo / report / PPT；
- 支持 workflow 和 agentic retrieval。

### 关键功能清单

| 功能 | 说明 |
|---|---|
| 知识库 | 文档上传、分块、embedding、权限 |
| 多文档问答 | 跨文件检索和综合 |
| 引用溯源 | 每个结论可点回原文 |
| 表格抽取 | 多文档字段抽取成矩阵 |
| 深度研究 | 多步搜索、网页、文件、内部知识组合 |
| 报告生成 | Markdown、PPT、Excel、HTML |
| 评估 | 答案准确性、引用完整性、覆盖率 |

### PaiCLI 可切入点

非常适合先做。原因：

- PaiCLI 已有 RAG、web、文件读写、报告生成能力；
- 不强依赖外部 SaaS 写入；
- 适合产品调研、行业研究、竞品分析、尽调、知识库问答；
- 可以同时服务业务用户和工程用户。

### MVP 建议

先做“研究报告 Agent”：

```text
输入研究目标
  -> 自动列调研问题
  -> 搜索公开网页
  -> 读取本地资料
  -> 输出有来源的报告
  -> 生成 PRD / 表格 / HTML 原型
```

这个方向和你现在要做的产品规划最贴近，也最容易用 PaiCLI 底座快速交付。

---

## 5. 横向能力矩阵

| 垂直方向 | 成熟竞品 | 典型交付物 | 需要外部系统 | 风险等级 | PaiCLI 适配度 | 建议优先级 |
|---|---|---|---|---|---|---|
| 知识管理 / 研究分析 | Hebbia、Dify、Coze、百炼 | 调研报告、PRD、表格、引用答案 | 低到中 | 中 | 很高 | P0 |
| 客服 / CX | Fin、Zendesk、Ada、Sierra、Decagon | 客服回复、工单摘要、知识补充 | 中 | 中 | 高 | P0/P1 |
| 销售 / SDR | Clay、11x、Artisan、Qualified | 客户研究、线索表、触达草稿 | 中到高 | 中高 | 中高 | P1 |
| 法务 / 合同 | Harvey、Spellbook、Legora、Hebbia | 风险清单、redline、尽调表 | 低到中 | 高 | 中高 | P1 |
| 企业流程 / IT / HR | Copilot Studio、ServiceNow、IBM | 工单、申请、审批草稿 | 高 | 中高 | 中 | P2 |
| 财务 / 采购 | IBM、ServiceNow、Copilot Studio | 报销、采购、供应商评估 | 高 | 高 | 中低 | P3 |
| 医疗 / 教育 | 行业专业平台 | 咨询、教学、病历辅助 | 高 | 很高 | 暂缓 | 暂缓 |

---

## 6. PaiCLI 应该怎么做垂直 Agent

### 6.1 产品形态

建议不要做“一个大而全首页展示几十个行业卡片”。更适合做：

```text
Vertical Agent Workspace
├── Agent Pack 列表
│   ├── 研究报告 Agent
│   ├── 知识库客服 Agent
│   ├── 销售研究 Agent
│   └── 合同审阅 Agent
├── 每个 Pack 的任务模板
├── 每个任务的输入表单
├── 执行计划
├── 工具调用轨迹
├── 交付物预览
└── 人工审批 / 导出 / 继续执行
```

### 6.2 Vertical Pack 最小模型

每个垂直领域不要一开始写死在代码里。建议用配置驱动：

```yaml
id: customer-support
name: 知识库客服 Agent
role: 面向客服团队，基于企业知识库回答客户问题并生成工单摘要
inputs:
  - customer_question
  - channel
  - customer_context
knowledge:
  - help_center
  - policy_docs
tools:
  - read_file
  - grep_code
  - web_fetch
  - mcp_ticket_search
  - mcp_ticket_create_draft
workflow:
  - classify_intent
  - retrieve_knowledge
  - draft_answer
  - confidence_check
  - escalate_if_needed
outputs:
  - customer_reply
  - ticket_summary
  - unresolved_reason
approval:
  required_for:
    - refund
    - account_change
    - external_send
metrics:
  - resolution_rate
  - escalation_rate
  - answer_confidence
```

这套结构可以复用于销售、合同、研究、HR。

### 6.3 PaiCLI 底座对应关系

| 垂直 Agent 需求 | PaiCLI 现有底座 |
|---|---|
| 任务规划 | Plan+DAG |
| 多步执行 | ReAct |
| 多角色协作 | Multi-Agent / SubAgent |
| 私有知识 | RAG / PAI.md / Memory |
| 工具连接 | MCP / 内置工具 |
| 文件和报告 | read_file / write_file / edit_file |
| 网页调研 | web_search / web_fetch / browser |
| 人工审批 | HITL / policy |
| 远程执行 | Runtime API / 微信 iLink |
| 审计与回滚 | AuditLog / Side-Git |

---

## 7. 推荐第一批垂直方向

### 7.1 P0：研究报告 / 产品调研 Agent

选择原因：

- 最贴近你当前产品规划需求；
- 不需要真实 CRM / 工单系统；
- 可用 web_search + web_fetch + 本地文档 + Markdown 交付；
- 可以立刻产生 PRD、竞品报告、路线图、原型说明；
- 风险可控。

MVP 功能：

- 输入研究主题；
- 自动列研究问题；
- 搜索公开资料；
- 读取 `docs/00-product`；
- 输出竞品清单、功能矩阵、产品建议、PRD；
- 附来源链接；
- 生成可继续执行的 phase 文档。

### 7.2 P0/P1：知识库客服 Agent

选择原因：

- 客服 Agent 是商业成熟度最高的垂直方向；
- 可先做内部知识库问答，不接真实客服系统；
- 后续可接飞书、企业微信、Zendesk、Intercom、工单系统。

MVP 功能：

- 上传或指定知识库目录；
- 用户提问；
- 检索来源；
- 生成回答和置信度；
- 低置信度转人工；
- 记录未解决问题；
- 生成知识库补充建议。

### 7.3 P1：销售研究 Agent

选择原因：

- 销售 Agent 有强付费意愿；
- PaiCLI 适合做客户调研和触达草稿；
- 先不做自动外呼，风险较低。

MVP 功能：

- 输入行业 / 公司列表 / ICP；
- 自动找官网、新闻、招聘、融资、产品信息；
- 生成客户画像；
- 输出线索评分表；
- 生成个性化邮件草稿；
- 导出 CSV / Markdown。

### 7.4 P1：合同审阅 Agent

选择原因：

- 法务场景价值高；
- 文档处理和风险清单适合 PaiCLI；
- 但必须强调辅助和人工复核。

MVP 功能：

- 上传合同；
- 抽取关键条款；
- 按 playbook 标注风险；
- 输出风险表和修改建议；
- 强制人工确认。

---

## 8. Web 前端应该怎么改

当前聊天页要升级为“垂直 Agent 工作台”，不是继续加几个按钮。

### 8.1 首页结构

```text
左侧：Agent Packs
  - 研究报告 Agent
  - 知识库客服 Agent
  - 销售研究 Agent
  - 合同审阅 Agent

中间：任务工作区
  - 当前 Pack 说明
  - 任务模板
  - 表单化输入
  - 运行中 transcript
  - 交付物预览

右侧：执行与证据
  - 计划
  - 工具调用
  - 引用来源
  - 风险/审批
  - 指标
```

### 8.2 每个 Pack 的页面

每个垂直 Agent 都应有：

- 适用场景；
- 输入字段；
- 可选数据源；
- 可用工具；
- 风险边界；
- 输出物；
- 示例任务；
- 历史执行记录。

### 8.3 交付物优先

垂直 Agent 的主视图不应只看对话，而应看结果：

- 研究报告；
- 客服回复草稿；
- 工单摘要；
- 销售线索表；
- 触达邮件；
- 合同风险表；
- 尽调矩阵；
- PRD；
- HTML 原型。

---

## 9. 功能需求

### 9.1 P0 功能：Vertical Pack MVP

| ID | 功能 | 说明 | 验收标准 |
|---|---|---|---|
| FR-P0-001 | Pack 列表 | 展示首批 3 个垂直 Agent | 用户能选择研究、客服、销售研究 |
| FR-P0-002 | Pack 详情 | 展示定位、输入、工具、输出、风险 | 用户知道这个 Agent 能做什么 |
| FR-P0-003 | 表单化任务输入 | 不只靠自由聊天 | 每个 Pack 至少 3 个结构化输入字段 |
| FR-P0-004 | 任务模板 | 提供可点击示例任务 | 点击后自动填充输入 |
| FR-P0-005 | 执行计划 | 运行前展示步骤 | 用户能看到 Agent 要怎么做 |
| FR-P0-006 | 来源和证据 | 报告类输出附链接/文件引用 | 每个关键结论可追溯 |
| FR-P0-007 | 交付物预览 | Markdown / 表格 / HTML | 输出不只在聊天气泡中 |
| FR-P0-008 | 风险提示 | 高风险场景标注人工确认 | 合同/客服赔付/外发消息必须提示 |
| FR-P0-009 | 导出 | 导出 Markdown / CSV / HTML | 用户可保存交付物 |
| FR-P0-010 | 执行日志 | 保留工具调用和事件 | 失败时能定位问题 |

### 9.2 P1 功能：真实业务闭环

| ID | 功能 | 说明 |
|---|---|---|
| FR-P1-001 | 知识库管理 | 上传/选择文档目录、网页、飞书文档 |
| FR-P1-002 | MCP 工具接入 | 接客服系统、CRM、飞书、邮箱等 |
| FR-P1-003 | 人工审批 | 外发、退款、改订单、写 CRM 前审批 |
| FR-P1-004 | 任务历史 | 每个 Pack 的历史任务和交付物 |
| FR-P1-005 | Pack 配置 | 修改 prompt、工具、输出格式、风险规则 |
| FR-P1-006 | 质量评估 | 回答准确性、来源覆盖、转人工原因、失败原因 |

### 9.3 P2 功能：平台化

| ID | 功能 | 说明 |
|---|---|---|
| FR-P2-001 | 自定义 Pack Builder | 用户配置自己的垂直 Agent |
| FR-P2-002 | Router | 输入一句需求自动推荐 Pack |
| FR-P2-003 | 多 Agent 协作 | 一个业务任务调用研究/客服/法务多个 Agent |
| FR-P2-004 | 团队协作 | 分享任务、评论、审批、权限 |
| FR-P2-005 | 指标看板 | 任务量、成功率、耗时、成本、节省人工 |

---

## 10. 版本路线图

### V0.2：垂直 Agent 原型版

目标：从聊天壳升级为 Pack 驱动工作台。

交付：

- Pack 列表；
- Pack 详情；
- 研究报告 Agent；
- 知识库客服 Agent；
- 销售研究 Agent；
- 表单化输入；
- Markdown 交付物预览；
- 来源链接。

### V0.3：业务闭环版

目标：让 Pack 真的能执行 SOP。

交付：

- 执行计划；
- 工具调用可视化；
- 风险提示；
- 导出 Markdown / CSV；
- 知识库选择；
- 未解决问题记录。

### V0.4：法务 / 合同试点版

目标：验证高价值文档型垂直 Agent。

交付：

- 合同上传；
- 条款抽取；
- 风险表；
- 修改建议；
- 人工复核标识。

### V0.5：工具连接版

目标：从“生成草稿”进入“接近业务系统”。

交付：

- 飞书 / 企业微信 / 邮箱草稿；
- 工单系统 MCP；
- CRM 草稿写入；
- 审批中心；
- 审计日志。

### V0.6：Vertical Agent Platform

目标：支持自定义 Pack 和 Router。

交付：

- Pack Builder；
- Router 推荐；
- Pack 质量评估；
- 团队权限；
- 任务指标看板。

---

## 11. 风险和边界

| 风险 | 说明 | 应对 |
|---|---|---|
| 领域太多做不深 | 每个行业都需要知识、工具、流程和指标 | 第一批只做 3 个 Pack |
| 没有业务系统连接 | 只能生成文本，不能闭环 | 先草稿化，后 MCP 接入 |
| 高风险自动动作 | 法务、退款、财务、医疗不能自动执行 | 强制审批和免责声明 |
| 数据源不可靠 | 调研和销售研究依赖公开网页 | 来源引用和置信度 |
| 产品定位摇摆 | 编程 Agent 和业务 Agent 混在一起 | 编程作为底座，业务 Pack 作为主入口 |
| UI 变复杂 | Pack、任务、交付物、工具都要展示 | 三栏结构 + tab + 可折叠 |

---

## 12. 需要你确认的问题

1. 第一批 Pack 是否定为：研究报告 Agent、知识库客服 Agent、销售研究 Agent？
2. 合同审阅 Agent 是否进入 P1，而不是 P0？
3. Web 首页是否从当前 Chat 改成 Pack 工作台？
4. 研究报告 Agent 是否作为第一个真正打磨的主场景？
5. 业务系统连接优先做飞书/企业微信，还是先做本地文件和网页？
6. PaiCLI 对外定位是否改成“垂直领域 Agent 工作台”，而不是“Java 编程 Agent CLI”？

---

## 13. 建议下一步

建议下一步先写一个正式 phase 文档：

```text
docs/05-phases/25-29-capabilities/phase-25-vertical-agent-workspace.md
```

目标不是继续完善聊天页，而是实现：

1. Pack 工作台；
2. 研究报告 Agent；
3. 知识库客服 Agent；
4. 销售研究 Agent；
5. 交付物预览；
6. 来源引用；
7. 风险提示。

这样 PaiCLI 就会从“能聊天的 Runtime 前端”变成“垂直 Agent 产品雏形”。
