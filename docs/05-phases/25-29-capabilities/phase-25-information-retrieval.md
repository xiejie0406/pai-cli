# 第 25 期开发任务：信息检索能力（Information Retrieval）

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. 仓库根的 `AGENTS.md`
> 2. `docs/analysis/2026-07-01-claude-code-gap-analysis.md`（横向扩展背景）
> 3. `src/main/java/com/paicli/web/`（现有 web 基础设施）
> 4. `src/main/java/com/paicli/tool/ToolRegistry.java`（工具注册方式）
>
> **执行原则**：严格按 Day 顺序推进，每日全绿才进入下一日；范围守住「明确不做」清单。

---

## 1. 目标与产出物

**一句话目标**：让 PaiCLI 能够帮用户检索电商商品、新闻资讯、学术文献、财经数据，不只是编码助手，而是一个真正能"找东西"的通用 Agent。

### 用户场景（MVP 验收用例）

```
场景 1：电商检索
用户："帮我找京东上销量前10的电动牙刷，列出品牌、价格、评分"
→ Agent 搜索 + 抓取 + 整理表格返回

场景 2：新闻资讯
用户："今天有哪些 AI 行业的重要新闻？"
→ Agent 搜索 + 摘要 + 来源链接

场景 3：财经数据
用户："特斯拉今天股价多少？最近一周涨跌情况？"
→ Agent 查询实时行情 + 趋势描述

场景 4：学术文献
用户："帮我找3篇关于 RAG 检索增强生成的最新论文"
→ Agent 搜索 arxiv / 语义学者 + 摘要整理
```

### 最终交付

- [ ] 电商搜索 MCP 接入（优先京东/淘宝，通过 Playwright/爬虫 MCP）
- [ ] 新闻检索增强（RSS + 搜索引擎，结构化摘要）
- [ ] 财经数据工具（实时行情 API 接入）
- [ ] 学术文献搜索（arXiv / Semantic Scholar API）
- [ ] Agent 通用助手模式（`/mode assistant`，换用非编码专属 system prompt）
- [ ] 信息检索结果格式化模板（表格/列表/摘要三种输出格式）

**明确不做**：
- 不做自建爬虫框架（用现有 web_fetch + MCP 组合）
- 不做数据持久化存储（检索结果不入库，每次实时拉取）
- 不做付费数据源接入（不购买 Wind/Bloomberg 金融数据接口）
- 不做反爬验证绕过（被封就换 provider，不搞 IP 池）

---

## 2. 技术调研

### 2.1 现有基础设施评估

| 能力 | 现状 | 能否直接用 |
|------|------|-----------|
| `web_search` | SerpAPI / SearXNG / 智谱 / StepSearch | ✅ 直接用，已有 |
| `web_fetch` | OkHttp + Jsoup readability，30s 超时，5MB 限制 | ✅ 直接用，静态页可以 |
| Chrome DevTools MCP | JS 渲染页面操控（click/scroll/screenshot） | ✅ 已有，处理动态页 |
| 结构化输出 | 无专用提取模板 | ❌ 需要新增提示词引导 |
| Agent system prompt | 编码专属，未含信息检索指令 | ❌ 需要 `/mode assistant` |

### 2.2 各子场景技术路线

#### 电商搜索（难点最高）

京东/淘宝均是 JS 渲染 + 反爬，`web_fetch` 静态抓取大概率失败。推荐两种方案：

| 方案 | 技术 | 成本 | 可靠性 |
|------|------|------|--------|
| **方案 A**（推荐） | Chrome DevTools MCP + Playwright，在已登录浏览器中操作 | 0 元 | 高（走真实浏览器） |
| 方案 B | 第三方电商数据 API（如 快鱼/云市场） | 按次计费 | 中 |
| 方案 C | web_search 搜"京东 电动牙刷 销量" + web_fetch 搜索结果页 | 0 元 | 低（搜索结果非结构化）|

**推荐方案 A**：复用 Phase 13/14 已有的 Chrome DevTools MCP，用户在 shared 模式下授权一次浏览器即可。Agent 通过 navigate → scroll → extract 完成商品列表提取。

**实现 Prompt 引导**（关键，不需要改代码）：
```
在 assistant 模式的 system prompt 中加入电商检索任务描述：
"检索京东商品时，优先使用 mcp__chrome-devtools__navigate_page + 
mcp__chrome-devtools__evaluate_script 提取商品列表，
返回格式：| 排名 | 商品名 | 价格 | 销量 | 评分 |"
```

#### 新闻资讯（最简单）

`web_search` 已经可以搜新闻，缺的只是格式化和来源验证：

```
web_search("今日 AI 新闻") → 返回 SearchResult 列表
→ 对每条结果调用 web_fetch 获取正文
→ Agent 总结摘要 + 保留来源 URL
```

需要新增：RSS 订阅轮询工具（可选，让用户订阅固定信源）。

#### 财经数据（中等难度）

推荐接入免费 API：

| API | 数据内容 | 限制 | 接入方式 |
|-----|---------|------|---------|
| Yahoo Finance（非官方）| A 股/港股/美股实时行情 | 无官方 API，非官方库 | web_fetch 抓 finance.yahoo.com |
| 新浪财经 | A 股行情 | 免费 | HTTP GET `hq.sinajs.cn/list=sh600519` |
| Alpha Vantage | 美股行情 | 免费 500次/天 | REST API，需 KEY |
| 东方财富 | A 股/港股 | 免费 | HTTP API 公开可用 |

**推荐**：先接新浪财经（A 股，无需 Key）+ Alpha Vantage（美股，免费 Key）。

#### 学术文献（最清晰）

arXiv 和 Semantic Scholar 都有标准 REST API：

```bash
# arXiv API（免费，无需 Key）
GET https://export.arxiv.org/api/query?search_query=ti:RAG&start=0&max_results=5

# Semantic Scholar API（免费，10 req/s）
GET https://api.semanticscholar.org/graph/v1/paper/search?query=RAG&limit=5&fields=title,abstract,year,authors
```

两个都是 JSON 响应，`web_fetch` 可直接调用，无需额外 MCP。

---

## 3. 模块拆分

```
本期改动范围（≤ 8 个文件）：

src/main/resources/prompts/
├── modes/
│   ├── agent.md              （现有，仅调整）
│   └── assistant.md          （新建，通用助手 system prompt）
├── retrieval/
│   ├── ecommerce.md          （新建，电商检索任务提示词模板）
│   ├── news.md               （新建，新闻检索提示词模板）
│   └── finance.md            （新建，财经数据提示词模板）

src/main/java/com/paicli/
├── cli/
│   └── CliCommandParser.java  （修改：新增 /mode 命令）
├── cli/
│   └── Main.java              （修改：处理 /mode 切换逻辑）
└── tool/
    └── ToolRegistry.java      （修改：新增 fetch_finance / fetch_academic 工具）
```

职责说明：

| 文件 | 改动说明 |
|------|---------|
| `assistant.md` | 通用助手角色 prompt，不限定编码场景，指导信息检索输出格式 |
| `ecommerce.md` | 电商检索提示词：优先 Chrome DevTools MCP，结构化表格输出 |
| `news.md` | 新闻检索提示词：来源验证、摘要格式、时效性标注 |
| `finance.md` | 财经提示词：行情格式、免责声明 |
| `CliCommandParser.java` | 新增 `MODE` 命令类型 |
| `Main.java` | `/mode coding` / `/mode assistant` 切换 system prompt |
| `ToolRegistry.java` | 新增 `fetch_finance(symbol)` 和 `fetch_academic(query, source)` |

---

## 4. 实现步骤

### Day 1：通用助手模式（/mode 命令）

**目标**：`/mode assistant` 切换后，Agent 不再只说"我是编码助手"。

1. 在 `CliCommandParser.java` 中新增 `MODE` 枚举值，解析 `/mode [coding|assistant]`
2. 在 `Main.java` 的 switch 中处理 `MODE` 命令：
   - `/mode coding` → 重建 system prompt 为 `PromptMode.AGENT`
   - `/mode assistant` → 重建 system prompt 为 `PromptMode.ASSISTANT`（新建）
3. 新建 `src/main/resources/prompts/modes/assistant.md`：
   ```markdown
   你是 PaiCLI 通用智能助手，擅长：信息检索、数据分析、文档撰写、任务执行。
   
   ## 信息检索原则
   - 电商商品：优先使用 Chrome DevTools MCP 在浏览器中搜索，输出结构化表格
   - 新闻资讯：使用 web_search + web_fetch，注明来源和时间
   - 学术文献：优先使用 fetch_academic 工具，输出标题/作者/年份/摘要
   - 财经数据：使用 fetch_finance 工具，标注数据来源和延迟
   
   ## 输出格式规范
   - 列表数据 → Markdown 表格
   - 新闻摘要 → 要点 + 来源链接
   - 数据对比 → 表格 + 简短结论
   ```
4. 在 `PromptMode` 枚举中新增 `ASSISTANT("modes/assistant.md")`

**验收**：
- `/mode assistant` → 状态栏显示 `mode: assistant`
- 用户说"帮我找今天的科技新闻" → Agent 调用 `web_search` 而非说"我是编码助手"

---

### Day 2：财经数据工具

**目标**：`fetch_finance("AAPL")` 返回实时行情。

1. 在 `ToolRegistry.registerWebTools()` 中新增 `fetch_finance` 工具：
   ```java
   tools.put("fetch_finance", new Tool(
       "fetch_finance",
       "获取股票/基金实时行情。A股用6位代码(如600519)，美股用股票代码(如AAPL)。",
       createParameters(
           new Param("symbol", "string", "股票代码", true)
       ),
       args -> fetchFinanceData(args.get("symbol"))
   ));
   ```
2. 实现 `fetchFinanceData(String symbol)`：
   - 以 `sh` 或 `sz` 开头/6 位数字 → 调新浪财经接口
   - 其他 → 调 Alpha Vantage（从 `.env` 读 `ALPHAVANTAGE_KEY`，可选）
   - 解析并格式化为：`股票名称: xxx | 当前价: xx.xx | 涨跌幅: +1.23% | 数据来源: 新浪财经`
3. 新增 `.env.example` 条目：`ALPHAVANTAGE_KEY=demo  # 美股行情，免费申请`

**验收**：
- `fetch_finance("600519")` → 返回茅台行情
- `fetch_finance("AAPL")` → 返回苹果股价（ALPHAVANTAGE_KEY 配置后）

---

### Day 3：学术文献工具

**目标**：`fetch_academic("RAG retrieval augmented generation", "arxiv")` 返回论文列表。

1. 在 `ToolRegistry` 中新增 `fetch_academic` 工具：
   ```java
   tools.put("fetch_academic", new Tool(
       "fetch_academic",
       "搜索学术论文。source 可选 arxiv 或 semantic_scholar（默认 semantic_scholar）。",
       createParameters(
           new Param("query", "string", "搜索关键词（支持英文）", true),
           new Param("limit", "integer", "返回数量，默认5", false),
           new Param("source", "string", "数据源：arxiv / semantic_scholar", false)
       ),
       args -> fetchAcademicPapers(args)
   ));
   ```
2. 实现两个数据源的调用（复用现有 `WebFetcher`）：
   - arXiv：解析 Atom XML 格式
   - Semantic Scholar：解析 JSON 格式
3. 统一返回格式：
   ```
   1. 标题：xxx
      作者：A, B, C (2024)
      摘要：xxx（前200字）
      链接：https://arxiv.org/abs/xxxx
   ```

**验收**：
- `fetch_academic("RAG", "arxiv")` → 返回 5 篇最新 RAG 论文，含摘要
- `fetch_academic("large language model", "semantic_scholar")` → 返回引用量高的论文

---

### Day 4：新闻检索增强 + 联调

**目标**：新闻场景端到端打通，整合 Day 1 的 assistant 模式。

1. 新建 `src/main/resources/prompts/retrieval/news.md`（注入进 assistant 模式 prompt）：
   - 指引 Agent 搜索时加时间限定词
   - 结果格式：`**标题** (来源 · 时间)\n摘要一句话`
2. 联调 4 个场景（手测清单）：
   - 电商：`/mode assistant` → "帮我找京东电动牙刷销量前5" → 触发 Chrome DevTools MCP
   - 新闻：`/mode assistant` → "今天 AI 行业有什么大新闻" → 触发 web_search + 摘要
   - 财经：`/mode assistant` → "茅台今天股价多少" → 触发 fetch_finance
   - 学术：`/mode assistant` → "帮我找最新的 RAG 论文" → 触发 fetch_academic

---

## 5. 测试方案

### 5.1 单元测试

| 测试类 | 场景 |
|--------|------|
| `FinanceFetcherTest` | 新浪接口解析（用 MockWebServer 模拟）、无效代码错误处理 |
| `AcademicFetcherTest` | arXiv XML 解析、Semantic Scholar JSON 解析、limit 参数 |

### 5.2 手测清单

1. `/mode assistant` → 底部 dock 应显示 `mode: assistant` → 验收：状态切换
2. `/mode coding` → 恢复编码模式 → 验收：状态切换
3. 问"帮我找今天科技新闻" → Agent 调 `web_search` → 返回≥3 条带来源链接的新闻
4. 问"茅台今天股价" → Agent 调 `fetch_finance("600519")` → 返回价格和涨跌幅
5. 问"帮我找5篇 RAG 论文" → Agent 调 `fetch_academic` → 返回标准格式论文列表
6. 电商场景：shared 模式下，"帮我找京东电动牙刷销量前5" → Agent 通过 Chrome DevTools MCP 操作浏览器

**完成标准**：手测清单全部通过，单元测试全绿。

---

## 6. 文档联动

本期完成后必须同步更新：
- [ ] `AGENTS.md`：新增 `/mode` 命令说明，新增 `fetch_finance` / `fetch_academic` 工具描述
- [ ] `README.md`：新增"信息检索"能力章节
- [ ] `ROADMAP.md`：标记第 25 期为已完成
- [ ] `.env.example`：新增 `ALPHAVANTAGE_KEY` 条目
