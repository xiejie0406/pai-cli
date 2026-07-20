# 研究报告 / 产品调研 Agent 产品 PRD

> 文档版本：v0.1  
> 编写日期：2026-07-05  
> 产品阶段：方向确认 / MVP 定义  
> 核心目标：做一个能把“产品方向调研”从搜索、资料沉淀、竞品分析、可行性判断到 ND/PRD/执行计划交付自动化的垂直领域 Agent。

---

## 1. 产品判断

这个方向值得做。

但我们不能按 AlphaSense、Productboard、Perplexity 那种成熟产品的完整形态去做。它们已经有庞大内容库、企业集成、团队协作、权限体系和长期运营能力。PaiCLI 第一版应该抓一个更小、更痛、更能落地的切口：

> 用户想研究一个产品方向，但不想自己打开十几个网站、反复搜索、复制资料、整理竞品、写 PRD、再拆开发计划。  
> PaiCLI 帮他自动完成“资料采集 + 本地沉淀 + 结构化分析 + 决策文档 + 后续执行计划”。

这个产品不是通用 AI 搜索，也不是传统产品管理 SaaS，而是：

```text
面向创业者 / 产品经理 / 研发负责人的产品调研 Agent
```

它的差异化不是“比大模型更聪明”，而是“流程更专业、交付物更完整、资料能沉淀、后续能继续执行”。

---

## 2. 用户痛点

### 2.1 用户现在怎么做

以“我要做一个垂直领域 Agent 产品”为例，用户通常会：

1. 去百度、Google、必应、Perplexity、知乎、微信公众号、Product Hunt、G2、GitHub 等地方搜索。
2. 打开一堆竞品官网、文档、价格页、博客、融资新闻。
3. 手动复制重点信息到 Word / Notion / 飞书文档。
4. 自己整理竞品清单和功能矩阵。
5. 再让 AI 写一个 PRD。
6. 再改成团队能执行的研发计划。

问题是：

- 搜索分散；
- 信息很乱；
- AI 经常只贴几个网页，不做深入分析；
- 资料没有沉淀，下次又重新找；
- PRD 和研发计划割裂；
- 很多来源没有保存，后续无法核对；
- 用户不知道这个方向到底能不能做。

### 2.2 PaiCLI 要解决的痛点

| 痛点 | PaiCLI 解决方式 |
---|---|
| 不知道去哪找资料 | 多源搜索聚合 |
| 搜到的网页太散 | 自动整理到本地资料库 |
| AI 只总结不沉淀 | 每次调研生成本地文件夹和来源索引 |
| 竞品分析不系统 | 固定竞品矩阵模板 |
| PRD 不可执行 | 生成 ND / PRD / phase 文档 |
| 下次无法复用 | 本地 research workspace 可重复读取 |
| 无法核对来源 | 所有结论绑定来源链接或本地文件 |
| 不知道方向可不可行 | 输出可行性判断、风险和建议 |

---

## 3. 竞品调研结论

### 3.1 Deep Research 类

代表产品：

- ChatGPT Deep Research：https://openai.com/index/introducing-deep-research/
- Gemini Deep Research：https://gemini.google/overview/deep-research/
- Perplexity Research：https://www.perplexity.ai/help-center/en/articles/10738684-what-is-research-mode

这些产品解决的是“复杂问题的深度搜索和综合报告”。它们的共同能力：

- 自动拆解问题；
- 多步搜索；
- 阅读多个网页 / PDF / 文件；
- 输出长报告；
- 带来源引用；
- 部分产品展示研究进度；
- 可处理复杂、多维度、非即时问答任务。

对 PaiCLI 的启发：

- 必须先生成研究计划；
- 必须保存来源；
- 不能只输出回答，要输出报告；
- 报告必须可核对；
- 研究过程可以较长，需要任务状态。

PaiCLI 不照搬：

- 不追求通用知识全覆盖；
- 不做成纯问答搜索；
- 不只给用户一份聊天回答。

### 3.2 产品管理 / 用户洞察类

代表产品：

- Productboard：https://www.productboard.com/
- Dovetail：https://dovetail.com/
- Maze：https://maze.co/
- Aha!：https://www.aha.io/

这些产品解决的是“把用户反馈、市场信息和产品策略连接到路线图”。它们的共同能力：

- 收集反馈；
- 提炼 insight；
- 生成 product brief / PRD；
- 关联 feature；
- 管理 roadmap；
- 支持团队协作。

对 PaiCLI 的启发：

- 研究 Agent 不应只分析竞品，也要支持读取用户反馈和本地产品文档；
- 输出要能进入产品研发流程；
- PRD 应该和后续 phase 文档衔接。

PaiCLI 不照搬：

- 不做完整 roadmap SaaS；
- 不做客户反馈门户；
- 不做复杂团队权限和协作系统。

### 3.3 市场情报 / 竞品情报类

代表产品：

- AlphaSense：https://www.alpha-sense.com/platform/
- CB Insights：https://www.cbinsights.com/
- Hebbia：https://www.hebbia.com/
- Crayon：https://www.crayon.co/
- Klue：https://klue.com/

这些产品解决的是“企业级市场、竞品、投资和销售情报”。它们的共同能力：

- 高质量数据源；
- 公司 / 市场 / 竞品监控；
- 功能、定价、定位对比；
- battlecard；
- 矩阵分析；
- 销售和市场团队工作流集成。

对 PaiCLI 的启发：

- 竞品分析一定要矩阵化；
- 来源要分层：官网、文档、价格页、新闻、评价、社区；
- 后续可以做竞品变化监控；
- battlecard 可以作为 P1 交付物。

PaiCLI 不照搬：

- 不买内容库；
- 不做企业级市场数据库；
- 第一版不做持续监控。

### 3.4 国内 AI 搜索 / 研究类

代表产品：

- 秘塔 AI 搜索：https://metaso.cn/
- Felo：https://felo.ai/search
- Genspark：https://www.genspark.ai/
- 通义、Kimi、腾讯元宝、豆包等通用 AI 助手的联网/深度研究能力

这些产品更贴近中文用户习惯，重点在：

- 中文搜索；
- 资料整合；
- 报告生成；
- 多语言或跨地区搜索；
- 一些产品支持 PPT / 页面 / 表格等交付。

对 PaiCLI 的启发：

- 中文多源搜索是关键，包括百度、必应、微信、知乎、小红书、B 站、GitHub、官网、应用商店等；
- 国内用户需要更像“调研助手 + 文档助手”，不是纯英文市场情报平台；
- 本地沉淀会是 PaiCLI 的差异化。

---

## 4. 产品定位

### 4.1 一句话

PaiCLI Research Agent 是一个本地优先的产品调研 Agent：输入一个产品方向，它会多源搜索、沉淀资料、分析竞品、判断可行性，并生成 ND / PRD / 竞品矩阵 / 开发 phase 文档。

### 4.2 核心价值

```text
不是帮用户“搜一下”
而是帮用户“把一个产品方向研究到可以决策和开工”
```

### 4.3 目标用户

| 用户 | 典型问题 | 核心交付 |
---|---|---|
| 创业者 | 这个方向能不能做？竞品是谁？怎么切入？ | 可行性报告、竞品矩阵、MVP 建议 |
| 产品经理 | 我要做一个新功能/新产品，怎么写 PRD？ | ND、PRD、功能清单、路线图 |
| 研发负责人 | 需求太模糊，怎么变成开发计划？ | phase 文档、技术风险、开发拆解 |
| 独立开发者 | 我想做一个产品，先看市场和竞品 | 产品方向报告、功能优先级 |
| 咨询/运营人员 | 我要给老板/客户交调研报告 | Markdown / HTML 报告、来源清单 |

---

## 5. 本地资料库设计

### 5.1 为什么必须有本地文件夹

这是 PaiCLI 和普通 AI 搜索的核心差异。

普通 AI 搜索的问题：

- 每次都是一次性回答；
- 来源散落在聊天上下文；
- 资料不能长期复用；
- 不能形成项目知识资产；
- 后续写 PRD / phase 时又要重新解释背景。

PaiCLI 应该把每次调研沉淀成本地资料库。

### 5.2 推荐目录结构

默认放在项目内，便于 Git 管理和复用：

```text
docs/research/
└── 2026-07-05-research-product-agent/
    ├── README.md                 # 本次调研入口和摘要
    ├── ND.md                     # Needs Document，需求/痛点/用户/机会
    ├── PRD.md                    # Product Requirements Document
    ├── competitors.md            # 竞品清单
    ├── feature-matrix.md         # 功能矩阵
    ├── roadmap.md                # 版本路线图
    ├── phase.md                  # 可执行开发计划
    ├── sources.md                # 所有来源索引
    ├── raw/
    │   ├── openai-deep-research.md
    │   ├── perplexity-research.md
    │   └── productboard.md
    └── assets/
        └── screenshots/
```

可选全局缓存：

```text
~/.paicli/research-cache/
├── pages/
├── screenshots/
└── source-index.json
```

第一版先做项目内 `docs/research/<topic>/`，不做全局缓存。

### 5.3 资料复用方式

后续用户可以说：

```text
继续基于上次“研究报告 Agent”的调研资料，帮我细化 P0 功能
```

Agent 应该读取：

- `docs/research/<topic>/README.md`
- `sources.md`
- `feature-matrix.md`
- `ND.md`
- `PRD.md`

这样调研就不再是一次性消耗，而是产品知识库。

---

## 6. 多源采集设计

### 6.1 第一版来源类型

| 来源类型 | 示例 | 第一版是否做 |
---|---|---|
| 通用搜索 | 百度、必应、Google、SearXNG、StepSearch | 做 |
| AI 搜索 | Perplexity、秘塔、Felo、Genspark | 先作为人工参考，后续可接 API |
| 官网 | 竞品官网、pricing、docs、blog | 做 |
| 开发者平台 | GitHub、文档站、API docs | 做 |
| 产品社区 | Product Hunt、G2、Capterra | P1 |
| 中文社区 | 知乎、微信公众号、小红书、B 站 | P1，优先网页可抓取部分 |
| 新闻资讯 | 36氪、钛媒体、TechCrunch、融资新闻 | P1 |
| 用户反馈 | 本地 CSV、访谈记录、工单导出 | P1 |

### 6.2 采集策略

第一版不要追求全网覆盖，而是做可解释的多源流程：

```text
1. 根据主题生成搜索 query
2. 搜索“竞品 / product / alternatives / pricing / docs / reviews”
3. 识别候选竞品
4. 优先抓官网、文档、价格页
5. 抓不到时记录失败原因
6. 每个竞品至少保存 2-3 个来源
7. 所有来源写入 sources.md
```

### 6.3 来源分级

| 等级 | 来源 | 用途 |
---|---|---|
| S | 官方网站、官方文档、官方价格页 | 产品功能和定价事实 |
| A | 官方博客、发布公告、帮助中心 | 新功能和定位 |
| B | 权威媒体、融资新闻、行业报告 | 市场背景 |
| C | G2、Product Hunt、知乎、社区评论 | 用户反馈和口碑 |
| D | 二手博客、转载文章 | 只能作为线索，不作为关键结论 |

报告中关键结论必须尽量来自 S / A / B。

---

## 7. 交付物设计

### 7.1 ND 文档

ND 是 Needs Document，回答“为什么要做”。

模板：

```markdown
# <方向名> 需求文档（ND）

## 1. 背景
## 2. 目标用户
## 3. 核心痛点
## 4. 当前替代方案
## 5. 竞品格局
## 6. 机会判断
## 7. 风险和边界
## 8. MVP 建议
## 9. 待确认问题
```

### 7.2 PRD 文档

PRD 回答“做什么、怎么验收”。

模板：

```markdown
# <方向名> PRD

## 1. 产品定位
## 2. 用户画像
## 3. 用户流程
## 4. 信息架构
## 5. 功能需求
## 6. 非功能需求
## 7. 版本路线图
## 8. 成功指标
## 9. 明确不做
```

### 7.3 竞品矩阵

必须结构化，不只写段落。

最小字段：

| 产品 | 官网 | 定位 | 目标用户 | 核心功能 | 输入 | 输出 | 价格/商业模式 | 优势 | 缺点 | 对 PaiCLI 启发 | 来源 |
---|---|---|---|---|---|---|---|---|---|---|---|

### 7.4 可行性判断

必须输出，不然用户还是无法决策。

维度：

| 维度 | 评分 | 说明 |
---|---|---|
| 用户痛点强度 | 1-5 | 是否高频、刚需 |
| 付费意愿 | 1-5 | 是否能收钱 |
| 数据可得性 | 1-5 | 是否能拿到足够资料 |
| 技术可行性 | 1-5 | PaiCLI 当前能否实现 |
| 竞争强度 | 1-5 | 是否红海 |
| MVP 可做性 | 1-5 | 2-4 周是否能做出 |
| 风险 | 1-5 | 合规、版权、准确性 |

### 7.5 Phase 文档

研究完不是结束，要能继续开发。

生成：

```text
docs/05-phases/<阶段组>/phase-NN-<topic>.md
```

必须符合项目 `AGENTS.md` 的 phase 文档格式。

---

## 8. 功能需求

### 8.1 P0：本地研究工作流

| ID | 功能 | 说明 | 验收 |
---|---|---|---|
| FR-P0-001 | 创建研究项目 | 根据主题创建 `docs/research/<date-topic>/` | 文件夹和 README 生成 |
| FR-P0-002 | 研究主题输入 | 用户输入产品方向、已知竞品、目标用户 | 可生成结构化任务 |
| FR-P0-003 | 自动拆问题 | 生成研究问题列表 | 用户能看到并确认 |
| FR-P0-004 | 多源搜索 | 聚合搜索引擎和官网资料 | `sources.md` 有来源 |
| FR-P0-005 | 原始资料沉淀 | 把关键网页摘要保存到 `raw/` | 每个竞品有原始摘要 |
| FR-P0-006 | 竞品识别 | 自动整理竞品清单 | 至少 8 个候选产品 |
| FR-P0-007 | 功能矩阵 | 输出结构化功能对比 | `feature-matrix.md` 生成 |
| FR-P0-008 | ND 文档 | 输出需求和机会判断 | `ND.md` 生成 |
| FR-P0-009 | PRD 文档 | 输出产品需求 | `PRD.md` 生成 |
| FR-P0-010 | Phase 文档 | 输出可执行开发计划 | `phase.md` 或 `docs/05-phases/<阶段组>/phase-NN-*.md` 生成 |

### 8.2 P1：产品化体验

| ID | 功能 | 说明 |
---|---|---|
| FR-P1-001 | Web 表单 | 研究主题、深度、来源范围、输出格式 |
| FR-P1-002 | 研究过程可视化 | 展示正在搜索哪些来源 |
| FR-P1-003 | 来源可信度标注 | S/A/B/C/D 分级 |
| FR-P1-004 | 交付物预览 | ND / PRD / Matrix / Sources tabs |
| FR-P1-005 | 一键继续开发 | 基于 phase 文档启动 PaiCLI 开发任务 |
| FR-P1-006 | 历史研究项目列表 | 读取 `docs/research` 展示历史 |

### 8.3 P2：持续情报

| ID | 功能 | 说明 |
---|---|---|
| FR-P2-001 | 竞品监控 | 定期检查官网、定价、文档变化 |
| FR-P2-002 | 变化摘要 | 输出“本周竞品变化” |
| FR-P2-003 | Battlecard | 给销售/产品团队生成对战卡 |
| FR-P2-004 | 用户反馈导入 | 导入访谈、工单、CSV |
| FR-P2-005 | 产品路线图维护 | 将研究结论沉淀为长期 roadmap |

---

## 9. 产品边界

### 9.1 第一版明确不做

- 不做完整数据库；
- 不做用户登录；
- 不做团队协作；
- 不做定时监控；
- 不做自动购买第三方数据；
- 不承诺覆盖所有网站；
- 不生成没有来源的关键结论；
- 不把中文社区内容当作强事实来源；
- 不直接替代 PM 做最终决策。

### 9.2 第一版必须做扎实

- 本地资料库；
- 来源清单；
- 竞品矩阵；
- ND；
- PRD；
- phase；
- 可复用。

---

## 10. MVP 工作流

```text
用户输入：
  我想做一个产品调研 Agent，帮我看这个方向是否可行。

PaiCLI：
  1. 创建 docs/research/2026-07-05-product-research-agent/
  2. 生成研究计划
  3. 搜索：产品调研 Agent、AI research agent、competitive intelligence、PRD generator 等
  4. 识别竞品：Deep Research、Perplexity、AlphaSense、Crayon、Productboard、Dovetail...
  5. 抓官网 / 文档 / 价格 / use cases
  6. 写 raw/*.md 和 sources.md
  7. 生成 competitors.md 和 feature-matrix.md
  8. 生成 ND.md
  9. 生成 PRD.md
  10. 生成 phase.md
```

---

## 11. 讨论中的关键决策

### 11.1 默认资料库路径

建议：

```text
docs/research/
```

原因：

- 在项目根内，符合 PathGuard；
- 可被 Git 管理；
- 方便团队共享；
- 和 `docs/00-product`、`docs/05-phases/` 兼容。

### 11.2 是否叫 Research Agent

可选命名：

| 名称 | 优点 | 缺点 |
---|---|---|
| Research Agent | 简洁，国际化 | 泛 |
| 产品调研 Agent | 中文用户直观 | 范围略窄 |
| 产品研究员 | 有角色感 | 不够工具化 |
| 市场研究 Agent | 商业感强 | 可能偏市场 |
| 方向验证 Agent | 很贴痛点 | 不够覆盖竞品/PRD |

建议第一版中文名：**产品调研 Agent**。英文名：**Research Agent**。

### 11.3 是否先做 UI

建议不要先做复杂 UI。

第一步先让 Agent 能稳定产出本地资料库和文档。  
第二步再做 Web 表单和交付物预览。

原因：

- 这个产品的核心不是按钮，而是输出质量；
- 如果文档链路不稳定，UI 再漂亮也没用；
- 当前 PaiCLI 已经能聊天和写文件，可以先验证工作流。

---

## 12. 后续讨论问题

1. 第一版资料库是否固定为 `docs/research/<date-topic>/`？
2. ND 文档是否作为核心交付物之一？
3. 输出是否必须包含 `phase.md`，还是只在用户选择“生成开发计划”时生成？
4. 多源搜索第一版优先接哪些：百度 / 必应 / StepSearch / SearXNG / Perplexity API？
5. 中文社区内容是否进入 P1，而不是 P0？
6. 是否允许用户配置“可信来源白名单”？
7. 研究结果是否需要打分：可行性、竞争强度、付费意愿、MVP 可做性？
8. Web 第一版是先做表单，还是先做本地 research 项目列表？

---

## 13. 建议下一步

1. 先确认本文档的产品方向和边界。
2. 修改 `docs/05-phases/25-29-capabilities/phase-25-research-product-agent.md`，把本地资料库作为 Day 1。
3. 先实现 CLI / Runtime 可用的研究工作流。
4. 再把 Web 前端改成 Research Agent 表单和交付物 tabs。
5. 最后扩展多源搜索和竞品监控。
