# 研究报告 / 产品调研 Agent 市场调研与 PRD

> 文档版本：v0.1  
> 调研日期：2026-07-05  
> 产品方向：Research & Product Intelligence Agent  
> 目标：把 PaiCLI 的编程 Agent 底座改造成第一个可产品化的垂直领域 Agent：研究报告 / 产品调研 Agent。

---

## 1. 结论

研究报告 / 产品调研 Agent 是 PaiCLI 最适合优先落地的垂直方向。

原因很直接：

1. 不依赖 CRM、工单、财务、法务等高门槛业务系统。
2. PaiCLI 已经具备关键底座：`web_search`、`web_fetch`、本地文档读取、RAG、Markdown 文件写入、Runtime API、长上下文、MCP。
3. 交付物天然明确：竞品清单、功能矩阵、PRD、路线图、原型说明、phase 文档。
4. 风险比客服自动回复、销售自动外呼、合同法律意见低。
5. 能直接服务当前 PaiCLI 自身产品规划，形成“用 PaiCLI 规划 PaiCLI”的闭环。

这个方向的市场上大致有五类产品：

| 类别 | 代表产品 | 本质 |
|---|---|---|
| Deep Research 通用研究 Agent | ChatGPT Deep Research、Gemini Deep Research、Perplexity Research | 从一个问题出发，多步搜索、阅读、综合，生成带来源报告 |
| 市场情报 / 企业研究平台 | AlphaSense、CB Insights、Hebbia | 面向金融、咨询、战略、投研，强调高质量数据源、引用、矩阵分析 |
| 竞品情报平台 | Crayon、Klue、Kompyte | 持续监控竞品，生成 battlecard、提醒销售和市场团队 |
| 产品洞察 / 用户研究平台 | Dovetail、Productboard、Maze、Aha! | 从用户反馈、访谈、工单、研究材料中提炼产品洞察和路线图 |
| Agent Builder / Workflow 平台 | Dify、Coze、百炼、腾讯 ADP | 提供知识库、工作流、插件，用来搭建研究类 Agent |

PaiCLI 不应该直接复制 AlphaSense 或 Productboard 这种重平台；第一版应做成：

```text
输入研究主题
  -> 自动拆研究问题
  -> 搜索公开资料
  -> 读取本地产品文档
  -> 生成带来源的竞品清单和功能矩阵
  -> 输出 PRD / 路线图 / phase 文档
```

---

## 2. 调研网站清单

### 2.1 Deep Research 类

| 产品 | 网站 | 调研重点 |
|---|---|---|
| ChatGPT Deep Research | https://openai.com/index/introducing-deep-research/、https://help.openai.com/en/articles/10500283-deep-research-in-chatgpt | 多步互联网研究、复杂任务、综合报告、来源控制 |
| Gemini Deep Research | https://gemini.google/overview/deep-research/、https://workspace.google.com/blog/ai-and-machine-learning/meet-deep-research-your-new-ai-research-assistant | 研究计划、网页和 Workspace 内容、报告、Canvas、音频概览 |
| Perplexity Research / Pro Search | https://www.perplexity.ai/help-center/en/articles/10738684-what-is-research-mode.html、https://www.perplexity.ai/help-center/en/articles/10352903-what-is-pro-search.html | 多搜索、多来源、引用、PDF/文档导出、研究进度、代码解释 |
| Perplexity Enterprise / API | https://www.perplexity.ai/enterprise、https://www.perplexity.ai/api-platform | 企业文件、外部研究、Agent API、搜索 API、审计和权限 |

### 2.2 市场情报 / 企业研究平台

| 产品 | 网站 | 调研重点 |
|---|---|---|
| AlphaSense | https://www.alpha-sense.com/、https://www.alpha-sense.com/platform/ | 市场情报、企业文档、专家访谈、Deep Research、AI Search、Smart Summaries |
| CB Insights | https://www.cbinsights.com/、https://www.cbinsights.com/research/ | 私营公司、市场、竞争信号、预测型市场情报、Agent workforce |
| Hebbia Matrix | https://www.hebbia.com/、https://www.hebbia.com/blog/introducing-matrix-the-interface-to-agi | 多文档矩阵分析、结构化摘录、引用、金融和法律工作流 |

### 2.3 竞品情报平台

| 产品 | 网站 | 调研重点 |
|---|---|---|
| Crayon | https://www.crayon.co/ | 竞品监控、相关情报提醒、销售 enablement、Slack/Teams/Salesforce 集成 |
| Klue | https://klue.com/ | 竞品情报、win-loss、battlecards、工作流集成 |
| Kompyte | https://www.kompyte.com/ | 竞品跟踪、battlecards、与 Klue/Crayon 同类 |

### 2.4 产品洞察 / 用户研究平台

| 产品 | 网站 | 调研重点 |
|---|---|---|
| Dovetail | https://dovetail.com/ | 客户信号、销售电话、客服工单、研究资料，转成组织可行动洞察 |
| Productboard | https://www.productboard.com/、https://support.productboard.com/hc/en-us/articles/15113485128467-Productboard-AI | 用户反馈集中、趋势识别、洞察链接到 feature、路线图 |
| Maze | https://maze.co/ | 用户研究、原型测试、AI 总结、研究自动化 |
| Aha! | https://www.aha.io/roadmapping/guide/requirements-management/what-is-a-prd-%28product-requirements-document%29、https://www.aha.io/support/roadmaps/videos/tutorials/how-product-managers-are-using-the-new-AI-assistant | PRD、路线图、产品管理 AI Assistant |

---

## 3. 竞品功能拆解

### 3.1 ChatGPT Deep Research

**定位**：通用深度研究 Agent。

**核心功能**：

- 用户输入复杂研究问题；
- Agent 自动进行多步互联网研究；
- 汇总多个来源；
- 生成结构化长报告；
- 适合金融、科学、政策、工程等需要综合信息的任务；
- 适合“几十分钟替代人工数小时调研”的场景。

**对 PaiCLI 的启发**：

- 必须有“研究计划”而不是直接写报告；
- 必须有来源链接；
- 必须能跑较长时间；
- 必须支持用户对范围、来源、输出格式进行控制。

### 3.2 Gemini Deep Research

**定位**：个人研究助理，与 Google Workspace 结合更深。

**核心功能**：

- 先生成 research plan，用户可修改或批准；
- 自动检索网页；
- 可结合 Gmail、Drive、Chat 等 Workspace 内容；
- 生成综合研究报告；
- 支持上传文件；
- 可把报告转成 Canvas 里的交互内容、quiz、Audio Overview 等。

**对 PaiCLI 的启发**：

- PaiCLI 的优势可以是“公开网页 + 本地 docs + 项目文件”混合研究；
- 应提供“研究计划确认”；
- 报告不只 Markdown，还可以转 HTML 原型、phase 文档、表格。

### 3.3 Perplexity Research / Pro Search

**定位**：引用透明的 AI 搜索和研究平台。

**核心功能**：

- Pro Search：多搜索、多来源综合、直接引用；
- Research mode：执行几十次搜索、阅读大量来源、自动生成综合报告；
- 支持 PDF / document 导出或转 Perplexity Page；
- Advanced Deep Research 增加代码沙盒、上传文档、研究进度、边研究边展示关键发现；
- Enterprise 强调文件、工具、权限、审计；
- API 提供 Agent API、Search API、Sonar 等能力。

**对 PaiCLI 的启发**：

- 研究过程应该可见：正在读哪些来源、学到了什么；
- 报告应该可编辑、可导出；
- 对“产品调研”尤其需要来源可信度和引用透明；
- PaiCLI 可以后续接 Perplexity API 作为外部 search provider。

### 3.4 AlphaSense

**定位**：面向企业、金融、投研、战略团队的市场情报平台。

**核心功能**：

- 搜索公司、市场、主题；
- 覆盖大量外部和内部研究文档；
- AI Search、Smart Synonyms、Smart Summaries；
- 专家访谈、财报电话会、分析师报告等高价值来源；
- Deep Research 基于高价值内容集生成研究；
- 适合竞争情报、投资研究、市场趋势、尽职调查。

**对 PaiCLI 的启发**：

- 市场研究的价值很大一部分来自“高质量数据源”；
- PaiCLI 第一版不可能拥有 AlphaSense 的内容库，所以要先强调“来源可配置”：公开网页、本地资料、用户上传、第三方 API；
- 研究报告要支持“公司 / 竞品 / 功能 / 价格 / 客户 / 渠道”维度化输出。

### 3.5 CB Insights

**定位**：技术市场和公司情报平台。

**核心功能**：

- 监控私营公司、市场和竞争信号；
- 用 AI 从大量数据中发现早期趋势；
- 支持市场地图、技术趋势、公司跟踪、并购和投资线索；
- 2026 年已开始强调面向 M&A、partnerships、competitive intelligence、deal sourcing、GTM 的 AI agent workforce。

**对 PaiCLI 的启发**：

- 产品调研 Agent 不能只“搜索文章”，还要结构化输出市场地图、公司列表、趋势信号；
- 可设计“公司库 / 竞品库 / 趋势库”；
- 但第一版可先用表格文件模拟，不急着做数据库。

### 3.6 Hebbia Matrix

**定位**：高风险文档分析和研究平台，常见于金融、法律、咨询。

**核心功能**：

- 把复杂任务拆成多步 agent actions；
- 对大量文档做并行分析；
- 输出结构化矩阵；
- 每个结论有 linked citations；
- 适合财报、电话会、合同、尽调、投资研究。

**对 PaiCLI 的启发**：

- PaiCLI 的研究 Agent 不应只生成长文，还要能生成“矩阵”；
- 竞品分析天然适合矩阵：竞品 x 功能、竞品 x 定价、竞品 x 渠道；
- 需要每个单元格能追溯到来源。

### 3.7 Crayon / Klue / Kompyte

**定位**：竞争情报和销售 enablement 平台。

**核心功能**：

- 持续监控竞品网站、新闻、社媒、评论、销售通话；
- 识别重要变化并提醒团队；
- 组织竞品资料；
- 生成 battlecards；
- 与 Slack、Teams、Salesforce 等工作流集成；
- 支持销售在 deal 中即时查竞品问题；
- 支持 win-loss 访谈和竞争态势分析。

**对 PaiCLI 的启发**：

- 研究 Agent 不能只做一次性报告，还应支持“监控”；
- 第一版可以先做“手动生成竞品报告”，第二版做“竞品变化监控”；
- battlecard 是非常适合 PaiCLI 的交付物。

### 3.8 Dovetail / Productboard / Maze / Aha!

**定位**：产品洞察、用户研究、需求管理。

**核心功能**：

- 收集用户反馈、销售电话、客服工单、访谈记录、调研材料；
- 自动转录、总结、打标签、聚类；
- 提炼痛点、趋势、需求；
- 把 insight 连接到 feature；
- 支持路线图、PRD、prototype testing、优先级管理；
- Aha! / Productboard 更偏产品管理闭环。

**对 PaiCLI 的启发**：

- 产品调研 Agent 不应只调竞品，还要能读用户反馈和本地文档；
- 后续要支持“反馈 -> insight -> feature -> PRD -> phase 文档”链路；
- PaiCLI 的第一版可以从本地 Markdown / CSV 开始，不需要先接一堆 SaaS。

---

## 4. 功能矩阵

| 功能 | Deep Research | AlphaSense / CB Insights | Hebbia | Crayon / Klue | Dovetail / Productboard | PaiCLI MVP 建议 |
|---|---|---|---|---|---|---|
| 输入研究主题 | 强 | 强 | 强 | 中 | 中 | P0 |
| 自动拆研究问题 | 强 | 中 | 强 | 弱 | 弱 | P0 |
| 研究计划确认 | Gemini 强 | 弱 | 中 | 弱 | 弱 | P0 |
| 公开网页搜索 | 强 | 部分 | 部分 | 强 | 弱 | P0 |
| 内部文档检索 | 中 | 强 | 强 | 中 | 强 | P0 |
| 多来源引用 | 强 | 强 | 强 | 中 | 中 | P0 |
| 结构化矩阵 | 中 | 强 | 很强 | 中 | 中 | P0 |
| 竞品持续监控 | 弱 | 中 | 弱 | 很强 | 弱 | P1 |
| Battlecard | 弱 | 中 | 弱 | 很强 | 弱 | P1 |
| 用户反馈聚类 | 弱 | 弱 | 中 | 弱 | 强 | P1 |
| PRD 生成 | 中 | 弱 | 弱 | 弱 | 强 | P0 |
| 路线图建议 | 弱 | 中 | 弱 | 中 | 强 | P0/P1 |
| HTML 原型说明 | 弱 | 弱 | 弱 | 弱 | 中 | P0 |
| Phase 文档生成 | 无 | 无 | 无 | 无 | 无 | PaiCLI 差异化 P0 |
| 交付物导出 | 强 | 强 | 强 | 强 | 强 | P0 |
| 研究过程可视化 | Perplexity 强 | 中 | 中 | 中 | 中 | P1 |
| 监控和提醒 | 弱 | 强 | 弱 | 强 | 中 | P2 |

---

## 5. PaiCLI 产品机会

### 5.1 PaiCLI 不适合直接复制的部分

不建议第一版做这些：

- AlphaSense 式海量付费内容库；
- CB Insights 式公司数据库和融资数据库；
- Crayon 式持续竞品监控系统；
- Dovetail 式完整用户研究 repository；
- Productboard 式完整 roadmap SaaS。

这些都太重，且需要数据资产、销售渠道和长期运营。

### 5.2 PaiCLI 适合先做的部分

PaiCLI 最适合做一个“可执行的研究工作台”：

1. 读取本地产品文档，例如 `docs/00-product`。
2. 自动补充公开网页调研。
3. 输出带来源的竞品报告。
4. 生成可直接进入研发流程的 PRD 和 phase 文档。
5. 用现有 Runtime API 做任务执行和事件流。
6. 用 Markdown 文件作为第一版交付物。

### 5.3 PaiCLI 的差异化

| 差异化 | 说明 |
|---|---|
| 研究结果能直接进入开发流程 | 输出的不只是报告，还能生成符合项目规范的 phase 文档 |
| 本地项目上下文强 | 可读取现有 docs、AGENTS.md、README、代码结构 |
| 能写文件 | 研究完成后直接生成 PRD、计划、原型文档 |
| 能继续执行 | 从调研到开发任务可以无缝进入 Agent 执行 |
| 中国模型和本地化生态 | MiniMax、Kimi、DeepSeek、Step、飞书等更容易适配国内用户 |
| 可私有化 / 本地优先 | 比纯 SaaS 更适合敏感项目资料 |

---

## 6. PRD：PaiCLI 研究报告 / 产品调研 Agent

### 6.1 产品定位

研究报告 / 产品调研 Agent 是 PaiCLI 的第一个垂直领域 Pack。它面向产品经理、创业者、研发负责人和业务负责人，把“研究一个方向、分析竞品、输出 PRD、生成执行计划”变成自动化工作流。

一句话：

```text
输入一个产品方向，PaiCLI 自动调研竞品、读取本地资料、输出带来源的产品决策文档，并生成可继续开发的 phase 文档。
```

### 6.2 目标用户

| 用户 | 需求 |
---|---|
| 创业者 | 判断方向是否值得做，快速看竞品和功能 |
| 产品经理 | 输出 PRD、功能矩阵、路线图、原型说明 |
| 研发负责人 | 把模糊需求转成可执行 phase 文档 |
| 咨询 / 研究人员 | 生成市场调研报告和竞品对比 |
| PaiCLI 自身团队 | 用它规划 PaiCLI 垂直 Agent 产品线 |

### 6.3 核心输入

第一版输入字段：

| 字段 | 必填 | 示例 |
|---|---|---|
| 研究主题 | 是 | 研究报告 / 产品调研 Agent |
| 目标行业 | 否 | AI Agent、产品管理、竞品情报 |
| 已知竞品 | 否 | Perplexity、AlphaSense、Crayon |
| 本地资料路径 | 否 | `docs/00-product` |
| 输出类型 | 是 | 竞品报告、PRD、phase 文档 |
| 深度 | 是 | 快速 / 标准 / 深度 |
| 语言 | 是 | 中文 |

### 6.4 核心输出

| 输出 | 格式 |
|---|---|
| 竞品清单 | Markdown 表格 |
| 来源清单 | Markdown 链接表 |
| 功能矩阵 | Markdown 表格 / CSV |
| 产品机会分析 | Markdown |
| PaiCLI PRD | Markdown |
| 版本路线图 | Markdown |
| 可执行 phase 文档 | `docs/05-phases/<阶段组>/phase-NN-*.md` |

### 6.5 用户流程

```text
选择 Research Agent
  -> 输入研究主题
  -> 选择本地资料目录
  -> Agent 生成研究计划
  -> 用户确认 / 修改计划
  -> Agent 搜索公开资料
  -> Agent 读取本地资料
  -> Agent 整理竞品和功能矩阵
  -> Agent 输出 PRD
  -> Agent 生成 phase 文档
  -> 用户继续让 PaiCLI 执行开发
```

### 6.6 P0 功能需求

| ID | 功能 | 说明 | 验收标准 |
|---|---|---|---|
| FR-001 | Research Pack 入口 | Web 左侧或首页显示研究报告 Agent | 用户能选择该 Pack |
| FR-002 | 研究表单 | 输入主题、竞品、资料路径、输出类型 | 表单生成结构化 prompt |
| FR-003 | 研究计划生成 | 先列问题和计划，不直接写报告 | 用户能看到计划 |
| FR-004 | 公开资料搜索 | 调用 web_search / web_fetch | 输出来源列表 |
| FR-005 | 本地资料读取 | 读取 `docs/00-product` 等目录 | 报告引用本地资料 |
| FR-006 | 竞品清单 | 按产品、定位、功能、链接整理 | 至少 8 个竞品 |
| FR-007 | 功能矩阵 | 对比关键功能 | 至少 10 个功能维度 |
| FR-008 | PRD 生成 | 输出产品定位、目标用户、功能需求、路线图 | 符合项目文档风格 |
| FR-009 | Phase 文档生成 | 输出符合 `docs/05-phases/<阶段组>/phase-NN-*.md` 模板的开发任务 | 可直接给 Agent 执行 |
| FR-010 | 来源引用 | 每个关键竞品有来源链接 | 用户能核对来源 |

### 6.7 P1 功能需求

| ID | 功能 | 说明 |
|---|---|
| FR-101 | 研究过程可视化 | 展示正在搜索、读取、提炼的来源 |
| FR-102 | 来源可信度评分 | 官方文档、新闻、博客、用户评论分级 |
| FR-103 | 报告编辑器 | 输出后可在 Web 中编辑 |
| FR-104 | CSV 导出 | 功能矩阵导出 CSV |
| FR-105 | HTML 原型生成 | 根据 PRD 生成简单原型说明或 HTML |
| FR-106 | 研究任务历史 | 保存每次研究主题、来源、交付物 |

### 6.8 P2 功能需求

| ID | 功能 | 说明 |
|---|---|
| FR-201 | 竞品监控 | 定期检查竞品官网、文档、价格页变化 |
| FR-202 | Battlecard 生成 | 为销售或产品团队生成竞品对战卡 |
| FR-203 | 用户反馈导入 | 导入工单、访谈、微信群消息、表格 |
| FR-204 | Insight -> Feature | 从反馈聚类到 feature 建议 |
| FR-205 | Roadmap 集成 | 和后续任务/phase/issue 管理联动 |

---

## 7. 第一版页面建议

### 7.1 Pack 工作台

```text
左侧：Agent Packs
  - 研究报告 Agent
  - 知识库客服 Agent
  - 销售研究 Agent

中间：Research Agent
  - 研究主题
  - 已知竞品
  - 本地资料目录
  - 输出类型
  - 深度
  - 开始研究

右侧：Research Inspector
  - 研究计划
  - 来源列表
  - 功能矩阵
  - 风险提示
```

### 7.2 交付物视图

```text
Tabs
├── Report 竞品报告
├── Matrix 功能矩阵
├── PRD 产品需求
├── Phase 开发计划
└── Sources 来源
```

---

## 8. 建议路线图

### V0.2：研究 Agent 文档版

先不改 UI，先把 prompt、输出模板和 phase 文档跑通。

交付：

- 研究 Agent prompt 模板；
- 竞品报告模板；
- PRD 模板；
- phase 文档模板；
- 手测样例。

### V0.3：研究 Agent Web MVP

把 Research Pack 加进前端。

交付：

- Pack 入口；
- 表单化输入；
- 研究计划；
- 报告预览；
- 来源列表；
- Markdown 文件写入。

### V0.4：研究过程可视化

增强用户信任。

交付：

- 正在搜索哪些来源；
- 每个来源提取了什么；
- 关键结论来源；
- 来源可信度。

### V0.5：竞品监控

从一次性报告变成持续产品。

交付：

- 竞品列表；
- 定期检查；
- 变化提醒；
- battlecard 更新建议。

---

## 9. 建议下一步

1. 先确认 Research Agent 是第一个 P0 Pack。
2. 按 `docs/05-phases/25-29-capabilities/phase-25-research-product-agent.md` 开发。
3. 第一版先让它能稳定生成：
   - 竞品清单；
   - 功能矩阵；
   - PRD；
   - phase 文档。
4. 等文档链路跑通，再接 Web 表单和交付物预览。
