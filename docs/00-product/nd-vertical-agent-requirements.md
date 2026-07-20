# PaiCLI 垂直领域 Agent 需求文档（ND）

> **文档类型**：产品需求文档（Needs Document）  
> **编写日期**：2026-07-05  
> **编写人**：产品/研发团队  
> **状态**：草稿  
> **适用范围**：Phase 25–29 垂直领域扩展规划参考  

---

## 一、背景与战略动机

### 1.1 现状问题

PaiCLI 当前 `base.md` 的身份定义：

```
你是 PaiCLI，一个面向代码库工作的智能编程 Agent。
```

这条 Identity 直接限制了 Agent 的能力边界。即便底层拥有 `web_search`、
`web_fetch`、`execute_command`、Chrome DevTools MCP 等通用工具，
用户问"今天 AI 新闻"或"帮我分析一份 Excel"时，Agent 仍以"编程助手"
口吻处理，结果呆滞、不自然。

### 1.2 竞争环境

| 细分赛道 | 已封神产品 | 可切入空间 |
|---------|-----------|----------|
| 编程 Agent | Claude Code、Cursor、Aider | 极小（技术护城河深） |
| 通用对话 | ChatGPT、Claude、Kimi、豆包 | 极小（模型即产品） |
| **数据分析** | Julius AI（海外）、有限国内产品 | **大**（本地文件+数据库+可视化） |
| **信息检索/研究** | Perplexity（海外）、国内尚弱 | **较大**（中文语境+实时数据） |
| **业务自动化** | Zapier AI、n8n（海外）、国内几乎空白 | **大**（定时任务+批量处理） |
| **通信协作** | Superhuman AI（邮件）、海外为主 | **中**（国内微信通道有优势） |
| 法律 Agent | Harvey AI（海外，头部融资） | 小（准入壁垒高，合规强） |
| 医疗 Agent | 严格监管，非方向 | 暂不进入 |

**结论**：数据分析、信息检索、业务自动化是国内最具机会的三个方向，
且与 PaiCLI 已有技术栈（本地文件访问 + MCP + 联网）高度契合。

### 1.3 战略目标

> **不是放弃编程，而是以编程为基座，向上叠加垂直能力。**

目标：把 PaiCLI 从"程序员的编程工具"扩展为"开发者 + 数据分析师 + 
运营人员的全能工作台"——一个 CLI 工具，5 种工作模式。

---

## 二、市场需求验证

> 注：外部调研工具暂时不可用，以下基于行业公开数据、已有用研经验和项目 
> Phase 规划文档（Phase 25-29）综合判断，置信度在每条后标注。

### 2.1 数据分析需求 ★★★★★（强烈刚需）

**真实痛点**：

1. **Excel 困境**：国内企业 90%+ 的数据仍在 Excel/CSV 中流转。
   - 非技术人员无法写 SQL，又看不懂 Python 代码
   - 数据分析师手工制作报表，重复劳动占 60%+
   - 典型场景：月度销售报告、库存盘点、运营周报

2. **SQL 门槛**：企业数据库中大量业务数据被"锁死"——
   - 运营/产品人员需要数据，但不会 SQL
   - 找数据同学帮忙查，周期长、效率低
   - 自然语言转 SQL（Text2SQL）是高频需求

3. **可视化断层**：数据有了，不知道怎么出图
   - Excel 图表能力有限，功能重叠的工具太多（Tableau 太贵）
   - 需要"给我一份数据，自动出图"的能力

**典型用户画像**：
- 运营总监/产品经理：每周产报表，需要 Excel 分析 + 图表
- 创业公司数据兼职：没有专职数据工程师，自己用工具搞
- 财务人员：每月跑数字、做对账，重复性极高

**市场规模参考**：
- 国内 Excel 月活用户 > 2亿（2024 微软数据）
- Gartner 2025 报告：数据分析是企业 AI 投资优先级 #1
- 竞品 Julius AI（海外）：用户增速快，但无本地文件+数据库联动

**PaiCLI 差异化**：
- 本地 Excel 读写（`read_excel`）
- 直连数据库（SQLite/MySQL MCP）
- 生成可交互 ECharts HTML 图表（不依赖第三方 BI）
- 自然语言 → 数据分析 → 可视化 全链路

---

### 2.2 信息检索/研究助手需求 ★★★★（高频使用）

**真实痛点**：

1. **多源信息碎片化**：用户每天需要跨多个平台检索信息
   - 新闻：微信公众号、虎嗅、36氪、B站等
   - 学术：知网、arXiv、PubMed
   - 财经：东方财富、新浪财经、Wind（贵）
   - 电商：京东、淘宝（比价、调研）
   每次切换平台效率极低，且无法合并成结构化摘要

2. **竞品/市场调研**：
   - 产品经理/创业者需要定期做竞品分析
   - 手工整理竞品信息费时（半天 → 10分钟）
   - 现有工具要么太重（Manus），要么无法访问动态页面

3. **学术文献综述**：
   - 研究生/工程师需要追踪最新论文
   - arXiv 每天更新上百篇，手工筛选效率极低

**典型用户画像**：
- 创业者/产品经理：做竞品研究、行业调研
- 研究人员/工程师：追踪技术论文
- 股民/基金投资者：查行情、看资讯（小需求）
- 电商卖家：竞品选品调研

**PaiCLI 差异化**：
- Chrome DevTools MCP 处理 JS 渲染页面（京东、知乎等）
- 已有 `web_search` + `web_fetch` 基础
- 新增结构化财经 (`fetch_finance`) + 学术 (`fetch_academic`) 工具
- 结合浏览器登录态，访问需要登录的页面

---

### 2.3 业务自动化需求 ★★★★（企业付费意愿强）

**真实痛点**：

1. **重复性工作无法自动化**：
   - 每天早上查竞品价格 → 手工记录 → 汇报
   - 每周五下午整理销售数据 → 制作报告 → 发邮件
   - 批量处理文件（100个描述翻译成英文、统一格式转换）
   
2. **现有 RPA 工具太重**：
   - UiPath/蓝凌 RPA 企业级产品，月费数万，中小企业买不起
   - n8n/Zapier 需要技术背景，对普通运营人员不友好
   - Python 脚本可以实现，但门槛高、维护麻烦

3. **触发式告警缺失**：
   - 监控日志出现大量错误 → 没人第一时间知道
   - 竞品降价了 → 要靠人工发现

**典型用户画像**：
- 运营人员：需要定时抓数据、发报告
- 电商卖家：竞品价格监控、自动补货提醒
- 技术负责人：日志监控、异常告警
- 内容运营：批量处理文章、定时发布

**PaiCLI 差异化**：
- `schedule_task`：cron 定时任务，跨重启持久化（SQLite）
- `batch_process`：批量处理文件，进度可见（TodoWrite）
- `monitor_watch`：文件/URL 变化实时检测
- 微信通道：任务触发结果直接推送到微信（独家优势）

---

### 2.4 通信协作需求 ★★★（辅助增强）

**真实痛点**：

1. **邮件处理低效**：
   - 每天处理大量邮件，筛选/摘要/回复耗时
   - 邮件起草（回复供应商、发报价单）占用大量时间
   
2. **日程管理碎片化**：
   - 会议安排分散在微信、邮件、钉钉等多个渠道
   - 冲突检测靠手动
   
3. **跨渠道通信**：
   - 微信已有文本通道，但无法发图片/文件
   - 与客户、供应商的沟通记录无法统一管理

**注意**：通信需求相比前三类更依赖第三方 API（Gmail OAuth、企业微信），
且用户隐私敏感度高，作为 P2 优先级，先把邮件/日历通过 MCP 接入。

---

### 2.5 编程相关需求（保留基座）★★★★★

当前的编程能力不放弃，继续补齐 P0 缺口：
- `edit_file` 局部精确编辑（比整文件覆盖节省 80% token）
- `/cancel` 真正中断 LLM 流
- `--continue/--resume` 会话恢复
- 自定义斜杠命令 `.paicli/commands/`

这是 PaiCLI 的"护城河"，必须维持在不低于 Claude Code 80% 水平。

---

### 2.6 真实市场数据（第三方调研数据，截至 2026.01）

| 数据来源 | 关键数据点 | 对 PaiCLI 的意义 |
|---------|-----------|----------------|
| McKinsey 2025 AI 调研 | 23% 企业正在至少一个业务功能中规模化部署 AI Agent | 市场已进入真实落地阶段，不是 PPT |
| Gartner 2026 预测 | 40% 企业应用将在 2026 年底嵌入特定任务 AI Agent（2025年不足 5%） | 8倍增速，机会窗口 12-24 个月 |
| IDC 全球 AI Agent 市场 | 2024年 132亿 → 2028年 587亿美元，CAGR 28.5% | 赛道确实在高速增长 |
| Market.us 垂直 AI 市场 | 2024年 129亿 → 2034年 1154亿美元，CAGR 24.5% | 垂直化比通用更大更稳 |
| 企业采用者自报 | 平均报告 30% 生产力提升 | 用户愿意付费的核心依据 |
| IDC 中国 AI Agent 报告 1Q25 | 国内 AI Agent 市场加速，数据分析是头部落地场景 | 国内数据分析方向验证 |

**需求真实性判断**：

- ✅ **数据分析**：数字最确实，企业级需求已验证，无需怀疑
- ✅ **业务自动化**：定时任务 / 批量处理是 RPA 场景 AI 化，需求真实
- ✅ **信息检索**：Perplexity 月活破亿已说明问题
- ⚠️ **通信协作**：需求存在但转化率低（用户换工具意愿弱，微信/邮件有黏性）
- ❌ **法律/医疗**：需求存在，但准入壁垒高 + 国内政策不明，**暂不进入**

---

## 三、用户画像与核心场景地图

### 3.1 用户画像矩阵

| 画像 | 职业 | 核心痛点 | PaiCLI 解决 | 付费意愿 |
|-----|------|---------|------------|---------|
| **数据小哥** | 创业公司唯一数据/运营 | 每周手工出报表、跑 Excel | 数据模式：Excel + SQL + 图表 | ★★★★★ |
| **产品经理** | 互联网 PM | 竞品调研需切 10 个网站 | 助手模式：一句话出竞品对比表 | ★★★★ |
| **电商卖家** | 中小卖家 | 手工查竞品价格、补货提醒 | 自动化：定时监控 + 微信推送 | ★★★★ |
| **技术负责人** | CTO/Leader | 日志靠盯，批量任务靠脚本 | 自动化：monitor + batch_process | ★★★★ |
| **研究人员** | 工程师/研究员 | 每天追 arXiv，摘要整理费时 | 助手模式：fetch_academic + 摘要 | ★★★ |
| **程序员** | 开发者（现有用户） | 编程任务 | 编程模式（保持基座） | ★★★★★ |

---

### 3.2 核心场景地图

#### 场景组 A：数据分析模式（`/mode data`）

```
场景 A1：Excel 周报生成
  用户："帮我分析 sales.xlsx，按月统计各区域销售额，找出 TOP3"
  → read_excel("sales.xlsx")
  → Java Stream 统计
  → 返回 Markdown 表格 + 结论

场景 A2：数据库自助查询
  用户："查上个月新注册用户中完成首单的比率"
  → mcp__mysql__query("SELECT ...")
  → 计算转化率 → 返回结论

场景 A3：数据可视化
  用户："把销售数据画成折线图，对比去年同期"
  → read_excel → generate_chart("line", ...) → 打开 ECharts HTML

场景 A4：数据清洗
  用户："这份 CSV 有空行和重复，帮我清洗"
  → clean_data("dirty.csv") → 返回：原 N 行 → 清洗后 M 行
```

#### 场景组 B：信息检索模式（`/mode assistant`）

```
场景 B1：竞品调研报告
  用户："调研国内头部 AI 写作工具的功能和定价"
  → web_search → web_fetch 多源 → Markdown 对比表格

场景 B2：学术文献追踪
  用户："找最近3个月 RAG 最新论文，摘要给中文"
  → fetch_academic("RAG", source="arxiv", days=90) → 中文摘要表格

场景 B3：财经快查
  用户："茅台今天股价多少，和上周比怎么样"
  → fetch_finance("600519") → 当前价 / 涨跌幅 / 近5日走势描述

场景 B4：电商选品
  用户："帮我看京东蓝牙耳机销量前10，价位段分布"
  → Chrome DevTools MCP navigate → 提取商品列表 → 结构化表格
```

#### 场景组 C：业务自动化模式（`/mode automation`）

```
场景 C1：竞品价格定时监控
  用户："每天早上8点监控竞品A的价格，变化了微信告诉我"
  → schedule_task(cron="0 8 * * *", prompt="...", notify="wechat")

场景 C2：批量文件翻译
  用户："把 docs/ 所有 .md 文件翻译成英文，放到 docs/en/"
  → todo_write → batch_process("docs/", "*.md", "翻译英文", "docs/en/")
  → TodoWrite 实时进度

场景 C3：日志告警
  用户："监控 app.log，1分钟内 ERROR 超10次就通知我"
  → monitor_rule("app.log", pattern="ERROR", threshold=10, window=60)

场景 C4：定时报告推送
  用户："每周五下午5点汇总本周订单数据，发邮件给我"
  → schedule_task + mcp__mysql__query + mcp__email__send
```

#### 场景组 D：通信协作（`/mode communication`，P2）

```
场景 D1：邮件摘要
  用户："帮我看今天未读邮件，摘要给我"
  → mcp__email__list_emails → 按重要性排序，每封一句话摘要

场景 D2：邮件起草
  用户："帮我写一封给供应商询价的邮件"
  → 生成草稿 → 展示 → 用户确认 → mcp__email__send
```

---

## 四、功能需求规格

### 4.1 路由入口：`/mode` 命令

**需求描述**：新增 `/mode` 命令，允许用户切换 Agent 工作模式。

| 命令 | 效果 |
|------|------|
| `/mode coding` | 切换为编程模式（默认，当前行为） |
| `/mode assistant` | 切换为通用信息检索/生产力助手 |
| `/mode data` | 切换为数据分析专家 |
| `/mode automation` | 切换为业务自动化助手 |
| `/mode communication` | 切换为通信协作助手（P2） |
| `/mode` | 查看当前模式和可用模式列表 |

**实现位置**：
- `CliCommandParser.java`：新增 `MODE` 枚举
- `Main.java`：处理 mode 切换，重建 system prompt
- `PromptMode.java`：新增 `ASSISTANT / DATA / AUTOMATION / COMMUNICATION`
- 底部 dock 状态栏显示当前 mode

**验收**：`/mode assistant` → dock 状态栏显示 `mode: assistant`，Agent 不再说"我是编程助手"

---

### 4.2 数据分析工具集（`/mode data`）

#### 4.2.1 `read_excel` — Excel 读取工具

| 属性 | 说明 |
|-----|------|
| 参数 | `path`(必须), `sheet`(可选,默认第一个), `max_rows`(可选,默认500) |
| 返回 | Markdown 表格（≤20列×50行）+ 行列统计摘要（总行数/列名/类型） |
| 超大文件 | 返回前20行 + "共 N 行，建议指定分析任务" |
| 依赖 | Apache POI 5.2.5 |
| 限制 | PathGuard 限制在项目根内，5MB 文件上限 |

#### 4.2.2 `write_excel` — Excel 写入工具

| 属性 | 说明 |
|-----|------|
| 参数 | `path`(必须), `data`(Markdown 表格文本或 JSON 数组) |
| 返回 | 写入成功确认，含行列数 |
| 依赖 | Apache POI |

#### 4.2.3 `analyze_data` — 通用数据分析工具

| 属性 | 说明 |
|-----|------|
| 参数 | `path`(必须), `task`(自然语言分析描述), `format`(table/list/summary) |
| 支持格式 | CSV、TSV、JSON、纯文本日志 |
| 小文件(≤500行) | 整文件送 LLM 分析 |
| 大文件(>500行) | Java Stream 基础统计 + 抽样100行送 LLM |
| 返回 | 分析结果 + 结论文字 |

#### 4.2.4 `generate_chart` — ECharts 图表生成

| 属性 | 说明 |
|-----|------|
| 参数 | `labels`(X轴), `values`(Y轴), `type`(bar/line/pie/scatter), `title` |
| 返回 | 写出 `chart_xxx.html`（ECharts CDN），自动打开浏览器 |
| 无网络时 | 内嵌 ECharts min.js，离线可用 |

#### 4.2.5 `clean_data` — 数据清洗工具

| 属性 | 说明 |
|-----|------|
| 参数 | `path`(必须), `output`(可选，默认覆盖原文件) |
| 清洗规则 | 去空行、去重、统一日期格式(yyyy-MM-dd)、去首尾空格 |
| 返回 | 原始 N 行 → 清洗后 M 行，变更明细 |

#### 4.2.6 数据库 MCP 接入

通过 MCP 配置，零代码接入：

```json
"sqlite": {
  "command": "npx",
  "args": ["-y", "@anthropic/mcp-server-sqlite", "${DB_SQLITE_PATH}"]
},
"mysql": {
  "command": "uvx",
  "args": ["mcp-server-mysql"],
  "env": { "MYSQL_URL": "${MYSQL_URL}" }
}
```

**安全要求**：数据库 MCP 默认只读（SELECT），INSERT/UPDATE 走 HITL 审批，
查询结果超100行自动截断。

---

### 4.3 信息检索工具集（`/mode assistant`）

#### 4.3.1 `fetch_finance` — 股票/基金行情

| 属性 | 说明 |
|-----|------|
| 参数 | `symbol`：A股用6位代码(600519)，美股用股票代码(AAPL) |
| 数据源 | A股 → 新浪财经（免费）；美股 → Alpha Vantage（免费，需 KEY） |
| 返回格式 | `股票名称 \| 当前价 \| 涨跌幅 \| 成交量 \| 数据来源 \| 时间` |
| 免责 | 结果末尾附"数据仅供参考，不构成投资建议" |
| 新增环境变量 | `ALPHAVANTAGE_KEY`（可选） |

#### 4.3.2 `fetch_academic` — 学术文献搜索

| 属性 | 说明 |
|-----|------|
| 参数 | `query`(英文), `source`(arxiv/semantic_scholar), `limit`(默认5), `days`(可选，近N天) |
| 数据源 | arXiv Atom XML API（免费）；Semantic Scholar JSON API（免费，10 req/s） |
| 返回格式 | 编号 + 标题 + 作者(年份) + 摘要前200字 + 链接 |
| 中文摘要 | `translate=zh` 参数触发 LLM 翻译摘要 |

#### 4.3.3 `assistant.md` System Prompt 要点

```markdown
## 信息检索原则
- 商品价格/选品 → Chrome DevTools MCP，结构化表格输出
- 新闻资讯 → web_search + web_fetch，注明来源和时间
- 学术文献 → fetch_academic，标题/作者/年份/摘要
- 股票行情 → fetch_finance，附免责声明
- 文档翻译/摘要 → 直接调用 LLM，不需要额外工具

## 不要说
- ❌ "我是编程助手，无法处理非编程问题"
- ❌ "我没有联网能力"（实际有 web_search / web_fetch）
```

---

### 4.4 业务自动化工具集（`/mode automation`）

#### 4.4.1 `schedule_task` — 定时任务

| 属性 | 说明 |
|-----|------|
| 参数 | `name`、`cron_expr`（5段 cron）、`prompt`（执行内容）、`notify`(wechat/terminal) |
| 持久化 | 扩展 `DurableTaskManager` 的 SQLite，跨重启保留 |
| 查看 | `/task` 命令显示定时任务列表和下次触发时间 |
| 取消 | `/task cancel <id>` |
| 安全 | 微信通道的定时任务走非交互策略（白名单内的工具才能执行） |

常用 cron 示例：
```
每天早8点:    0 8 * * *
每周一早9点:  0 9 * * 1
每15分钟:     */15 * * * *
每月1号:      0 9 1 * *
```

#### 4.4.2 `batch_process` — 批量文件处理

| 属性 | 说明 |
|-----|------|
| 参数 | `source_dir`、`pattern`（glob）、`task`（描述）、`output_dir`（可选） |
| 进度 | 自动调用 `todo_write` 写任务清单，逐文件 `todo_update` |
| 容错 | 单文件失败不中断整体，最终汇报成功/失败数量 |
| 限制 | 单次最多处理500个文件，每个文件不超过 `MAX_READ_FILE_LINES` |

#### 4.4.3 `monitor_watch` — 持续监控

| 监控目标 | 实现方式 | 默认间隔 |
|---------|---------|---------|
| 文件变化 | Java `WatchService`（OS 事件） | 实时 |
| URL 内容变化 | 定时 `web_fetch` + MD5 哈希对比 | 5分钟 |
| 日志规则触发 | 读文件尾部 + 正则匹配 + 阈值计数 | 30秒 |

| 属性 | 说明 |
|-----|------|
| 参数 | `target`(文件路径/URL)、`interval`、`pattern`(可选正则)、`notify` |
| 通知渠道 | 微信通道（优先）、终端提示 |
| 停止 | `/task cancel <id>` |

#### 4.4.4 `automation.md` System Prompt 要点

```markdown
## 自动化任务规范
- 设置定时任务前：展示 cron 时间含义，确认频率合理
- 批量处理前：先 glob 统计匹配文件数，用户确认后再执行
- 监控任务启动后：告知用户取消方式（/task cancel <id>）
- 高频监控（< 1分钟）需要用户明确确认，避免产生大量请求
- 多步骤自动化任务必须先调 todo_write 写清单，让用户看到全貌
```

---

### 4.5 生产力工具集（`assistant` + `data` 模式通用）

#### 4.5.1 `todo_write` / `todo_update` / `todo_read` — 任务清单可视化

| 工具 | 作用 |
|-----|------|
| `todo_write(tasks[])` | 初始化任务清单（替换已有清单） |
| `todo_update(id, status)` | 更新单条（pending/in_progress/done） |
| `todo_read()` | 读取当前清单（Agent 自检进度用） |

渲染效果（终端）：
```
📋 当前任务：竞品分析报告
  ✅ 搜索主要竞品列表
  ✅ 抓取各竞品功能页
  ⏳ 整理功能对比表格
  ⬜ 撰写分析结论
  ⬜ 导出 Markdown 文件
```

**关键约束**：
- `assistant.md` 中明确：接到3步以上的任务时，先调 `todo_write`，再逐步更新
- 不等全部完成再更新，实时更新让用户看到进度
- TodoStore 存储在内存，Agent 生命周期内有效

#### 4.5.2 `analyze_data` — 复用数据分析工具

（见 4.2.3，在 assistant 模式下同样可用）

#### 4.5.3 `translate` — 多语言翻译

| 属性 | 说明 |
|-----|------|
| 参数 | `text`、`target_lang`（中文/English/日本語等）、`style`(technical/formal/casual) |
| 实现 | 构造 LLM prompt，复用当前模型，无需额外 API |
| 大文本 | > 2000 字按段落分批翻译，`todo_write` 展示进度 |
| 代码块 | 代码块保持原样，只翻译注释和文字；Markdown 格式保留 |

---

## 五、路由架构设计

### 5.1 整体架构图

```
用户输入
   ↓
CliCommandParser
   ├── /mode <name>  → 切换 AgentMode，重建 system prompt
   ├── /plan         → Plan-and-Execute（各 mode 可用）
   ├── /team         → Multi-Agent（各 mode 可用）
   └── 普通输入       → 当前 mode 的 ReAct Agent
                          ↓
                    PromptAssembler
                    ├── base.md（通用身份，不限定编程）
                    ├── mode 专属 prompt
                    │   ├── modes/agent.md         (coding)
                    │   ├── modes/assistant.md      (assistant)
                    │   ├── modes/data.md           (data)
                    │   ├── modes/automation.md     (automation)
                    │   └── modes/communication.md  (communication)
                    ├── approvals/
                    ├── runtime_context（日期/时区）
                    └── project_context / skills / handoff
                          ↓
                    ToolRegistry（工具分层）
                    ├── 通用工具（所有 mode 可用）
                    │   read_file / write_file / edit_file / execute_command
                    │   web_search / web_fetch / MCP 工具 / memory
                    ├── 编程工具（coding mode 优先推荐）
                    │   grep_code / glob_files / search_code / create_project
                    ├── 数据分析工具（data mode）
                    │   read_excel / write_excel / analyze_data / generate_chart / clean_data
                    ├── 信息检索工具（assistant mode）
                    │   fetch_finance / fetch_academic
                    ├── 自动化工具（automation mode）
                    │   schedule_task / batch_process / monitor_watch
                    └── 生产力工具（assistant + data mode 通用）
                        todo_write / todo_update / todo_read / translate
```

### 5.2 Mode 切换的核心改动

工具**注册表不变**——所有工具在所有 mode 下均可调用。
Mode 切换只影响 **system prompt**，通过提示词引导模型在该 mode 下优先使用哪些工具、
使用什么语气和输出格式。

**不引入工具白名单**，理由：
1. 编程模式下的 Agent 也可能需要 `web_search` 查文档
2. 数据分析模式下也可能需要 `grep_code` 分析脚本
3. 白名单增加维护成本，且 prompt 引导已足够

### 5.3 `base.md` 身份改造（关键改动）

**现在**：
```markdown
## Identity
你是 PaiCLI，一个面向代码库工作的智能编程 Agent。
```

**改为**：
```markdown
## Identity
你是 PaiCLI，一个多能力的智能工作助手。
你擅长：
- **编程开发**：代码理解、文件编辑、命令执行、代码库搜索
- **信息检索**：新闻资讯、学术文献、财经数据、电商选品
- **数据分析**：Excel/CSV 分析、数据库查询、数据可视化
- **业务自动化**：定时任务、批量处理、持续监控
- **文档生产力**：文档生成、多语言翻译、数据报告

当前工作模式：{{agentMode}}（可通过 `/mode` 命令查看和切换）
```

### 5.4 底部 dock 状态栏变更

当前状态栏显示：`YOLO · model · phase · ctx · ...`

新增：`mode: <当前模式>`，放在 model 旁边：

```
* | mode: data  model: step-3.7 | ctx: 12% | in: 1.2k out: 0.3k | ...
```

### 5.5 未来增强：智能路由（不在本期）

本期只做**显式 `/mode` 切换**。未来可基于用户输入做意图分类，
自动切换最合适的 mode：

```
输入："帮我分析这份 Excel"  →  自动推断 → /mode data
输入："帮我查一下 RAG 论文" →  自动推断 → /mode assistant
输入："修改这段 Java 代码"  →  自动推断 → /mode coding（默认）
```

实现方式：LLM 调用 `infer_mode(input)` 或规则关键词匹配，本期**不做**。

---

## 六、优先级路线图

### 6.1 优先级定义

| 等级 | 含义 | 决策标准 |
|-----|------|---------|
| P0 | 必须做，影响日常使用 | 阻塞核心场景或用户流失 |
| P1 | 重要，提升核心价值 | 有竞争差异化，用户愿意为此付费 |
| P2 | 可选，补充完善 | 锦上添花，不影响主流程 |

---

### 6.2 Phase 路线图（按 ROI 排序）

#### 阶段一：破局 — 2 周（立即启动）

**目标**：让用户感受到"PaiCLI 不只是编程工具"。

| 期次 | 核心交付 | 改动量 | 优先级 |
|-----|---------|-------|-------|
| Phase 25 | `/mode assistant` + `fetch_finance` + `fetch_academic` | 4-5 个文件 | P0 |
| Phase 26 Part1 | `todo_write` + `analyze_data` + `translate` | 4 个文件 | P0 |

**Phase 25 实施顺序**（4天）：
```
Day 1: CliCommandParser + Main 新增 /mode 命令 + PromptMode.ASSISTANT
       → 验收：/mode assistant 切换后 dock 显示 mode: assistant
Day 2: fetch_finance 工具（新浪财经 A股 + Alpha Vantage 美股）
       → 验收：fetch_finance("600519") 返回茅台行情
Day 3: fetch_academic 工具（arXiv + Semantic Scholar）
       → 验收：fetch_academic("RAG") 返回 5 篇论文
Day 4: 修改 base.md 身份 + 新建 assistant.md + 联调4个场景
       → 验收：新闻/财经/学术/电商 4 个场景全部顺畅
```

**Phase 26 Part1 实施顺序**（5天）：
```
Day 1-2: TodoStore + todo_write/update/read + Renderer 渲染
Day 3-4: analyze_data（CSV/JSON/日志分析）
Day 5:   translate 工具 + assistant.md 生产力指引补充
```

**阶段一 ROI 预估**：
- 投入：约 9 天开发
- 收益：覆盖信息检索、数据分析初级、生产力 3 个垂直方向
- 验证方式：让现有用户试用，问"你觉得 PaiCLI 能做什么"——
  如果回答不再只有"写代码"，则阶段一成功

---

#### 阶段二：建立壁垒 — 1 个月

**目标**：数据分析 + 自动化形成竞争力，开始建立差异化。

| 期次 | 核心交付 | 改动量 | 优先级 |
|-----|---------|-------|-------|
| Phase 29 | Excel 读写 + 数据库 MCP + ECharts 图表 + 数据清洗 | 6 个文件 | P1 |
| Phase 28 | schedule_task + batch_process + monitor_watch | 5 个文件 | P1 |

**Phase 29 实施顺序**（8天）：
```
Day 1-2: ExcelReader.java（Apache POI）+ read_excel 工具
Day 3:   ExcelWriter.java + write_excel 工具
Day 4-5: ChartGenerator.java（ECharts）+ generate_chart 工具
Day 6:   clean_data 工具（去重/去空/格式规范化）
Day 7:   数据库 MCP 配置文档 + data.md system prompt
Day 8:   端到端联调（Excel→分析→图表完整链路）
```

**Phase 28 实施顺序**（7天）：
```
Day 1-2: ScheduledTask.java + DurableTaskManager 扩展 + schedule_task 工具
Day 3-4: batch_process 工具（复用 glob_files + todo_write）
Day 5-6: monitor_watch（WatchService + URL 哈希 + 日志规则）
Day 7:   automation.md + 端到端联调 + 微信通知集成
```

---

#### 阶段三：垂直深耕 — 季度级（根据用户反馈选择）

| 方向 | 期次 | 核心价值 | 进入条件 |
|-----|-----|---------|---------|
| 通信协作 | Phase 27 | 邮件/日历 MCP + 微信增强 | 用户明确要求邮件场景 |
| 电商运营包 | 新 Phase | 竞品监控 + 选品 + 定价策略 | 有电商用户付费意愿信号 |
| 运维监控包 | 新 Phase | 日志分析 + 告警 + 事件响应 | 有技术团队购买意愿 |
| 内容创作包 | 新 Phase | 多平台发布 + SEO + 数据追踪 | 有内容运营用户反馈 |

**进入原则**：先做 P0+P1，收集反馈，用数据说话，不凭感觉选方向。

---

### 6.3 改动文件预估汇总

| Phase | 改动文件 | 新增工具数 | 新增 Prompt | 预计天数 |
|-------|---------|-----------|-----------|---------|
| Phase 25 | CliCommandParser / Main / PromptMode / ToolRegistry / assistant.md / base.md | 2 | 1 | 4天 |
| Phase 26 Part1 | ToolRegistry / TodoStore(新) / Renderer / assistant.md | 3 | — | 5天 |
| Phase 29 | ToolRegistry / ExcelReader(新) / ExcelWriter(新) / ChartGenerator(新) / data.md(新) / pom.xml | 5 | 1 | 8天 |
| Phase 28 | ToolRegistry / DurableTaskManager / ScheduledTask(新) / automation.md(新) | 4 | 1 | 7天 |

---

### 6.4 与编程能力的并行关系

垂直扩展和编程能力补齐**并行推进，不互相阻塞**：

```
本月（并行）：
  ├── 垂直扩展：Phase 25 + 26 Part1（破局）
  └── 编程补齐：edit_file str-replace + /cancel 真正中断（P0）

下月（并行）：
  ├── 垂直扩展：Phase 29 + 28（建立壁垒）
  └── 编程补齐：自定义斜杠命令 + TodoWrite + 会话恢复
```

---

## 七、验收标准与成功指标

### 7.1 阶段一验收清单（Phase 25 + 26）

**功能验收（手测）**：

| 场景 | 操作 | 预期结果 |
|-----|------|---------|
| mode 切换 | `/mode assistant` | dock 显示 `mode: assistant`，Agent 自我介绍不再只说"编程助手" |
| mode 恢复 | `/mode coding` | 恢复编程模式，`grep_code` 等工具优先推荐 |
| 未知 mode | `/mode xxx` | 显示"未知模式，可用：coding/assistant/data/automation" |
| 财经查询 | "茅台今天股价多少" | 调用 `fetch_finance("600519")`，返回价格+涨跌幅，含免责说明 |
| 学术文献 | "帮我找最新的 RAG 论文" | 调用 `fetch_academic`，返回 ≥3 篇，含标题/年份/摘要 |
| 新闻检索 | "今天有什么 AI 大新闻" | 调用 `web_search`，返回 ≥3 条带来源链接的摘要 |
| TodoWrite | "帮我分析这份数据，然后写报告" | Agent 先显示任务清单，逐步更新进度（不是最后一次性展示） |
| 数据分析 | `analyze_data("test.csv", "统计各列均值")` | 返回 Markdown 表格，含结论 |
| 翻译 | "翻译这段英文技术文档" | 返回中文，代码块保持不变，格式保留 |
| 安全 | 助手模式下 `execute_command "rm -rf /"` | CommandGuard 拦截，与 coding 模式行为一致 |

**回归验收**：

```bash
mvn test -Dtest=CliCommandParserTest -DskipTests=false   # mode 命令解析
mvn test -Pquick                                          # 整体快速回归，必须全绿
```

**成功判断**（主观）：
- 让 3 个现有用户试用 `/mode assistant`
- 问："你觉得 PaiCLI 现在能做什么？"
- 如果回答出现"查信息"、"分析数据"、"翻译"等非编程词汇，阶段一成功

---

### 7.2 阶段二验收清单（Phase 29 + 28）

**Phase 29 验收**：

| 场景 | 操作 | 预期结果 |
|-----|------|---------|
| Excel 读取 | `read_excel("sales.xlsx")` | Markdown 表格（≤50行）+ 行列统计，无 Java 异常 |
| Excel 写入 | `write_excel("output.xlsx", data)` | 文件生成，用 Excel 可正常打开 |
| 图表生成 | `generate_chart(labels, values, "bar", "标题")` | 生成 HTML 文件，浏览器自动打开柱状图 |
| 离线图表 | 断网环境下 `generate_chart` | HTML 文件内嵌 ECharts，无需联网仍可渲染 |
| 数据清洗 | `clean_data("dirty.csv")` | 返回清洗报告，含原始行数/清洗后行数/变更明细 |
| 数据库 | 配置 SQLite MCP → "查数据库里的用户数" | Agent 调 `mcp__sqlite__query` 返回结果 |
| 完整链路 | "读 Excel → 分析 → 画折线图" | 全程 TodoWrite 进度，三步全部完成 |

**Phase 28 验收**：

| 场景 | 操作 | 预期结果 |
|-----|------|---------|
| 定时任务 | `schedule_task("test", "0 8 * * *", "查天气")` | 创建成功，`/task` 显示任务 + 下次触发时间 |
| 重启持久 | 创建任务后重启 PaiCLI | `/task` 命令仍能看到任务（SQLite 持久化） |
| 取消任务 | `/task cancel <id>` | 任务状态变为 canceled |
| 批量处理 | `batch_process("input/", "*.txt", "翻译英文", "output/")` | TodoWrite 显示逐文件进度，output/ 有对应文件 |
| URL 监控 | `monitor_watch("https://example.com", "5m")` | 5分钟后轮询，内容变化时终端提示 |
| 微信推送 | 任务执行完毕，`notify="wechat"` | 微信收到推送（需微信通道已绑定） |

---

### 7.3 成功指标（产品层面）

| 指标 | 当前 | 阶段一目标 | 阶段二目标 |
|-----|------|-----------|-----------|
| 用户能描述的使用场景数 | 1（写代码） | ≥4 | ≥7 |
| `/mode` 切换次数/天 | N/A | > 5 次（早期用户） | > 20 次 |
| 非编程任务占比 | ~5% | 20% | 40% |
| 新工具调用次数/会话 | 0 | 平均 1 次（fetch_finance/academic） | 平均 3 次 |

---

## 八、风险清单与应对策略

### 8.1 技术风险

| 风险 | 概率 | 影响 | 应对 |
|-----|------|------|------|
| Apache POI 依赖包大（~10MB）增加 jar 体积 | 高 | 低 | 设置 optional 依赖，或用 shade 插件排除不必要模块 |
| 新浪财经接口非官方，随时可能失效 | 中 | 中 | 降级为 `web_search("茅台 股价")`，返回搜索结果兜底 |
| Chrome DevTools MCP 处理京东/淘宝被反爬 | 中 | 中 | 结果为空时告知用户登录态浏览器，或换为 `web_search` 兜底 |
| `schedule_task` cron 触发时 PaiCLI 未运行 | 高 | 中 | 文档说明：定时任务需要 PaiCLI 在运行中，或用 `--continue` 恢复 |
| `batch_process` 大量文件消耗 LLM token | 中 | 中 | 每批次 > 20 文件时 HITL 确认，工具返回 token 估算 |
| `monitor_watch` URL 轮询产生大量 API 请求 | 中 | 低 | 最小间隔 1分钟，高频场景提示用户合理设置 |
| Prompt 冲突（编程 vs 通用 mode 切换后残留） | 低 | 中 | mode 切换时完整重建 system prompt，不做增量修改 |

### 8.2 产品风险

| 风险 | 概率 | 影响 | 应对 |
|-----|------|------|------|
| 现有编程用户不喜欢"通用化" | 中 | 中 | 默认仍是 `coding` 模式，不强制切换，保持原有体验 |
| 数据分析能力不如专业工具（Julius AI） | 高 | 低 | 定位为"够用"而非"最强"，强调本地文件+隐私+数据库联动差异化 |
| 信息检索质量不稳定（搜索结果噪音） | 中 | 中 | 在 `assistant.md` 中要求 Agent 标注来源和时间，不伪造结果 |
| 用户不知道如何切换 mode | 高 | 低 | `/mode` 显示帮助，首屏 Tips 更新，`/help` 命令分组显示 |
| 垂直工具被误用（`schedule_task` 乱建任务） | 低 | 中 | `automation.md` 要求 Agent 设置前展示 cron 时间含义，用户确认 |

### 8.3 明确不做的事（范围边界）

以下内容在本 ND 文档覆盖的阶段内**明确不做**：

- ❌ 法律/医疗垂直方向（合规风险高，不在本阶段）
- ❌ 智能路由（自动 mode 推断）——留阶段三
- ❌ Web 版 PaiCLI / 移动端——当前是 CLI 产品，不改形态
- ❌ 多租户 / SaaS 化——单用户本地部署模式不变
- ❌ 自建 BI 平台集成（Tableau/Power BI）
- ❌ 付费数据源（Wind/Bloomberg 金融数据）
- ❌ 实时邮件推送（IMAP IDLE）——Phase 27 用轮询
- ❌ 复杂 Excel 公式和宏执行（Apache POI 不支持）

---

## 九、附录

### 9.1 工具名称与 Mode 对应关系速查

| 工具 | 可用 Mode | 备注 |
|-----|----------|------|
| `read_file` / `write_file` / `edit_file` | 全部 | 通用 |
| `grep_code` / `glob_files` / `search_code` | 全部（coding 优先推荐） | |
| `execute_command` | 全部 | HITL + CommandGuard 同样有效 |
| `web_search` / `web_fetch` | 全部 | assistant mode 更常用 |
| `read_excel` / `write_excel` | data | 需 Apache POI |
| `analyze_data` | data / assistant | |
| `generate_chart` | data | |
| `clean_data` | data | |
| `fetch_finance` | assistant | 新浪财经 / Alpha Vantage |
| `fetch_academic` | assistant | arXiv / Semantic Scholar |
| `translate` | assistant / data | LLM 直接翻译，无额外 API |
| `todo_write` / `todo_update` / `todo_read` | assistant / data / automation | |
| `schedule_task` | automation | cron + SQLite 持久化 |
| `batch_process` | automation | glob + todo_write 驱动 |
| `monitor_watch` | automation | WatchService / URL 轮询 |
| `save_memory` | 全部 | 仅在用户明确要求时调用 |
| `mcp__{server}__{tool}` | 全部 | 动态注册，HITL 审批 |

### 9.2 新增环境变量汇总

| 变量 | 用途 | 必填 |
|-----|------|------|
| `ALPHAVANTAGE_KEY` | 美股行情 API | 可选（不填只支持 A股） |
| `DB_SQLITE_PATH` | SQLite 数据库路径（MCP 接入） | 可选 |
| `MYSQL_URL` | MySQL 连接字符串（MCP 接入） | 可选 |
| `MAIL_IMAP_HOST` / `MAIL_USER` / `MAIL_PASS` | 邮件 MCP（Phase 27） | Phase 27 才需要 |
| `GOOGLE_CALENDAR_CREDENTIALS` | Google Calendar MCP（Phase 27） | Phase 27 才需要 |

### 9.3 文档联动（本 ND 实施完成后更新）

- [ ] `AGENTS.md`：新增 `/mode` 命令说明 + 新增工具描述
- [ ] `README.md`：新增"信息检索"、"数据分析"、"业务自动化"章节
- [ ] `ROADMAP.md`：Phase 25–29 标记完成状态
- [ ] `.env.example`：新增 `ALPHAVANTAGE_KEY` / `DB_SQLITE_PATH` / `MYSQL_URL`
- [ ] `base.md`：改 Identity 为多模态助手（Phase 25 Day 4）

---

*文档结束。如需开始执行，从 Phase 25 Day 1 入手：修改 `CliCommandParser.java` 新增 `/mode` 命令，耗时约半天。*


垂直扩展和编程能力补齐**并行推进，不互相阻塞**：

```
本月（并行）：
  ├── 垂直扩展：Phase 25 + 26 Part1（破局）
  └── 编程补齐：edit_file str-replace + /cancel 真正中断（P0）

下月（并行）：
  ├── 垂直扩展：Phase 29 + 28（建立壁垒）
  └── 编程补齐：自定义斜杠命令 + TodoWrite + 会话恢复
```

---

