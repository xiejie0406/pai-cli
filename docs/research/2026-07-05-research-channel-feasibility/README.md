# 研究档案：资料渠道可用性探测

## 研究问题

产品调研 Agent 要先解决“资料从哪里来”的问题。

本次探测目标是判断常见渠道是否适合进入 PaiCLI 研究 Agent 的自动化链路，包括：

- 搜索引擎：百度、Google、Bing、DuckDuckGo
- 公众号文章：搜狗微信、微信公众号文章页
- 社区平台：知乎、小红书、Bilibili
- 媒体 / 产品目录：36Kr、Product Hunt
- API / 工具型渠道：Google Programmable Search、Bing Search API、Brave Search API、Tavily、Firecrawl、Jina Reader

## 结论

第一版不应该依赖“直接抓搜索结果页”作为主链路。

推荐 P0 资料源：

1. 官方网站、官方文档、定价页、更新日志、GitHub README。
2. 可通过搜索 API 或现有 `web_search` 能力返回的网页结果。
3. 已知 URL 的正文抓取：官网文章、博客、文档、知乎专栏、微信公众号单篇文章。
4. DuckDuckGo HTML、36Kr、Bilibili 等公开搜索页只能作为低频探测和补充，不作为稳定 SLA。
5. 小红书、微信公众号历史文章、知乎搜索结果、Product Hunt 搜索页不进入 P0 自动抓取主链路。

P1 再考虑：

- 浏览器模式读取需要 JS 渲染的页面。
- 用户授权的登录态浏览器读取。
- 第三方搜索 API / 爬取 API。
- 垂直站点的低频信号发现。

明确不做：

- 不绕过验证码。
- 不做代理池、打码平台、签名逆向。
- 不批量抓取平台详情页。
- 不替用户登录。

## 渠道矩阵

| 渠道 | 是否免费公开访问 | 是否需要登录 | 自动化稳定性 | P0 建议 | 说明 |
|------|------------------|--------------|--------------|---------|------|
| 官网 / 文档 / 定价页 | 通常是 | 通常否 | 高 | 主渠道 | 最适合做可信来源，优先级最高 |
| GitHub 公共仓库 | 是 | 否 | 高 | 主渠道 | README、release、issue 可做技术产品调研 |
| Google 搜索页 | 页面可访问 | 否 | 中低 | 不直接抓 SERP | 直接抓搜索页不稳定，优先用搜索 API 或现有 web_search |
| 百度搜索页 | 页面可访问但易验证 | 否 | 低 | 不直接抓 SERP | 本次探测跳转百度安全验证 |
| Bing 搜索页 | 页面可访问 | 否 | 中 | 不直接抓 SERP | 可补充，但直接 SERP 抓取不适合作为稳定主链路 |
| DuckDuckGo HTML | 是 | 否 | 中 | 补充 | 简单、轻量，但不是商业级稳定 API |
| 搜狗微信搜索 | 页面可访问 | 不一定 | 中低 | 补充发现 | 可找公众号文章入口，但有登录 / 反爬信号 |
| 微信公众号单篇文章 | 通常是 | 阅读通常否 | 中 | 单篇可抓 | 已知 URL 时可用浏览器或 Jina Reader，不能做批量历史抓取 |
| 知乎专栏文章 | 通常是 | 阅读通常否 | 中 | 单篇可抓 | 专栏 SSR 较友好，搜索和问答页更不稳定 |
| 知乎搜索 | 页面可访问但慢 | 不一定 | 低 | 不做主链路 | 本次探测超时，建议用搜索引擎 site 查询或浏览器补充 |
| 小红书搜索 | 页面可访问 | 不一定 | 低 | 只做信号 | 可拿搜索列表信号，详情页不适合自动抓正文 |
| Bilibili 搜索 | 是 | 否 | 中 | 补充 | 可做视频/专栏信号源，正文深抓后续再评估 |
| 36Kr 搜索 | 是 | 否 | 中 | 补充 | 可用于创业/科技方向资料发现 |
| Product Hunt 搜索 | 易 403 | 可能需要 | 低 | 不做主链路 | 本次探测 403，优先用官网/搜索 API 找具体产品页 |

## API 渠道判断

| 渠道 | 免费情况 | P0 建议 | 说明 |
|------|----------|---------|------|
| Google Programmable Search JSON API | 历史上有免费额度，但官方已提示旧版 JSON API 不再面向新客户，并计划停止 | 谨慎 | 不建议作为新产品唯一依赖 |
| Bing Search API | 旧 Bing Search APIs 已退休 | 不作为 P0 | 新路线是 Grounding with Bing Search，偏付费 |
| Brave Search API | 有免费 / 低价套餐，需要 API key | 可选 | 适合作为搜索 API 备选 |
| Tavily | 有免费额度，需要 API key | 可选 | 面向 AI Agent 的搜索 API，适合 POC |
| Exa | 有免费额度，需要 API key | 可选 | 适合语义搜索和公司/网页发现 |
| Firecrawl | 有免费额度，需要 API key | 可选 | 更偏网页抓取和结构化提取 |
| Jina Reader | 可直接把网页转 Markdown，有免费频率限制 | 可选 | 适合已知 URL 正文提取，不适合作为搜索入口 |

参考入口：

- Google Programmable Search JSON API：https://developers.google.com/custom-search/v1/overview
- Bing Search API 文档：https://learn.microsoft.com/en-us/bing/search-apis/bing-web-search/overview
- Grounding with Bing Search 定价：https://www.microsoft.com/en-us/bing/apis/pricing
- Brave Search API：https://brave.com/search/api/
- Tavily：https://www.tavily.com/pricing
- Exa：https://exa.ai/pricing
- Firecrawl：https://www.firecrawl.dev/pricing
- Jina Reader：https://jina.ai/reader/
- SearXNG Search API：https://docs.searxng.org/dev/search_api.html

## 本地探测结果

探测命令：

```powershell
powershell -ExecutionPolicy Bypass -File tools/research-channel-probe.ps1 -Query "AI 产品调研 Agent"
```

探测时间：2026-07-05。

| 渠道 | HTTP 状态 | 结果摘要 |
|------|-----------|----------|
| Baidu Web Search | 200 / weak | 返回内容很短，标题为百度安全验证，不适合 P0 直接抓取 |
| Google Web Search | 200 / usable | 返回搜索页；但直接抓 SERP 不适合作为稳定主链路 |
| Bing Web Search | 200 | 返回搜索页，出现 login / signin / security 信号，不建议直接抓 SERP |
| DuckDuckGo HTML | 200 | 返回 HTML 搜索结果，可低频补充 |
| Sogou WeChat Search | 200 | 返回搜狗微信搜索页，出现 login / passport 信号 |
| Zhihu Search | 403 | 直接 HTTP 被拒绝，不适合作为 P0 主渠道 |
| Xiaohongshu Search | 200 | 返回大体量 SPA 页面，含 verify / login / security / risk / blocked 信号 |
| Bilibili Search | 200 / usable | 返回搜索页，可做视频/专栏信号补充 |
| 36Kr Search | 200 / usable | 返回搜索页，可做科技媒体补充 |
| Product Hunt Search | 403 | 直接 HTTP 被拒绝，不适合 P0 |
| GitHub Search | 200 / risky | 返回仓库搜索页，但有登录/安全类信号；优先用 GitHub 页面、README 或搜索 API |
| Brave Search API Docs | 200 / usable | API 文档页可访问 |
| Tavily Pricing | 200 / usable | 定价页可访问 |
| Exa Pricing | 200 / usable | 定价页可访问 |
| Firecrawl Pricing | 200 / usable | 定价页可访问 |
| Jina Reader Test | 200 / weak | 测试页可访问但返回内容短；适合已知 URL 兜底，不作为搜索入口 |

> 备注：搜索页探测受关键词、IP、时间、风控策略影响较大。这里记录的是“能否作为稳定自动化资料源”的判断，不是判断用户浏览器能否手动打开。

## P0 采集策略

研究 Agent 第一版建议用三层策略：

1. 搜索发现层：优先走 PaiCLI 现有 `web_search` / StepSearch / 可配置搜索 API，拿候选 URL。
2. 正文读取层：对候选 URL 用 `web_fetch`、浏览器 snapshot、Jina Reader 兜底读取正文。
3. 本地沉淀层：把每个来源写入 `docs/research/<date-topic>/sources.md` 和 `raw/*.md`，再生成 ND / PRD / 竞品矩阵。

社交平台只做补充信号：

- 小红书：只拿搜索列表标题、作者、点赞数，不抓详情正文。
- 微信公众号：已知文章 URL 可读，公众号历史文章列表不做。
- 知乎：专栏文章可读，搜索和问答页低优先级。
- Bilibili：搜索结果和公开视频信息可作为趋势信号。

## 后续待验证

1. 用浏览器模式实际读取一个微信公众号单篇文章。
2. 用浏览器模式实际读取一个小红书搜索结果列表。
3. 试用 Brave Search API / Tavily / Exa 三个候选 API，比较搜索质量和价格。
4. 为 `sources.md` 增加来源去重、可信度分级和失败原因字段。
