---
name: research-source
description: |
  产品调研 / 研究报告 Agent 的资料源选择、渠道探测、来源分级和本地沉淀工作流。触发场景：用户要求调研产品方向、竞品、市场、行业、资料渠道可用性，或需要把搜索结果、网页正文、社交平台信号整理成 sources.md / raw/*.md / ND / PRD 的证据链。
version: "1.0.0"
author: PaiCLI
tags: [research, source, competitor, prd]
---

# research-source Skill

## 核心原则

研究 Agent 的第一步不是写报告，而是建立可审计的资料链。

执行顺序固定为：

1. 明确研究主题和目标用户。
2. 先探测资料渠道是否可用。
3. 用稳定渠道发现候选 URL。
4. 读取候选 URL 正文。
5. 把来源、摘要、可信度和失败原因写入本地研究目录。
6. 再生成竞品矩阵、ND、PRD、roadmap、phase 文档。

## 默认本地目录

每个研究任务都应落到独立目录：

```text
docs/research/<yyyy-mm-dd-topic>/
├── README.md
├── sources.md
├── competitors.md
├── feature-matrix.md
├── ND.md
├── PRD.md
├── roadmap.md
├── phase.md
├── raw/
└── assets/screenshots/
```

如果用户没有指定目录，默认使用 `docs/research/<yyyy-mm-dd-topic>/`。

## 资料源优先级

### P0 主渠道

优先使用这些资料源：

| 渠道 | 用途 | 可信度 |
|------|------|--------|
| 官方网站 | 产品定位、功能、客户、案例 | S |
| 官方文档 / API 文档 | 技术能力、集成方式、限制 | S |
| 定价页 | 商业模式、套餐、目标客户 | S |
| 更新日志 / 官方博客 | 产品节奏、重点方向 | S |
| GitHub 公共仓库 | 开源项目、README、release、issue | A |
| 权威媒体 / 榜单 | 市场格局、融资、趋势 | A |

### P1 补充渠道

只作为发现和旁证：

| 渠道 | 建议用法 | 注意 |
|------|----------|------|
| DuckDuckGo HTML | 低频搜索发现 URL | 不保证商业级稳定 |
| 36Kr | 科技媒体补充 | 搜索页可用性需探测 |
| Bilibili | 视频/教程/社区信号 | 不作为核心事实来源 |
| 搜狗微信搜索 | 找公众号文章入口 | 搜索页可能出现登录/风控信号 |
| 微信公众号单篇文章 | 已知 URL 读正文 | 不做公众号历史文章批量抓取 |
| 知乎专栏 | 已知 URL 读正文 | 搜索页和问答页不稳定 |
| 小红书搜索 | 只拿标题、作者、点赞数等信号 | 不抓详情正文 |

### 暂不作为 P0 主链路

| 渠道 | 原因 |
|------|------|
| 百度搜索结果页 | 容易触发安全验证 |
| Google 搜索结果页 | 直接抓 SERP 不稳定，优先 API 或现有 web_search |
| Bing 搜索结果页 | 页面有登录/安全信号，直接抓 SERP 不稳定 |
| 知乎搜索 | 容易 403 或超时 |
| 小红书详情页 | 反爬和登录/扫码强 |
| Product Hunt 搜索页 | 直接 HTTP 容易 403 |

## 渠道探测

开始研究前，必要时先运行本地探测脚本：

```powershell
powershell -ExecutionPolicy Bypass -File tools/research-channel-probe.ps1 -Query "<研究主题>" -TimeoutSec 12
```

脚本 verdict 解释：

| verdict | 含义 | 处理方式 |
|---------|------|----------|
| usable | 可作为候选渠道 | 可进入搜索发现或正文读取 |
| risky | 有登录、验证、风控、风险信号 | 只做补充，不批量抓 |
| blocked | 403、429、连接失败或明确拒绝 | 不进入自动化主链路 |
| weak | 内容过短或结果不足 | 只作为低可信信号 |

探测脚本只做公开页面连通性和风险信号检查，不绕过验证码、不使用代理池、不模拟登录。

## 来源可信度分级

写入 `sources.md` 时必须标注等级：

| 等级 | 含义 |
|------|------|
| S | 官方文档、官网、定价页、API 文档、公告 |
| A | 权威媒体、研究机构、应用市场、GitHub、公开榜单 |
| B | 用户评测、社区讨论、博客、访谈 |
| C | 二手转载、低可信聚合页 |
| D | 无法确认、疑似广告或内容农场 |

## sources.md 格式

每个来源至少写这些字段：

```markdown
| URL | 标题 | 类型 | 等级 | 用途 | 摘要 | 状态 |
|-----|------|------|------|------|------|------|
| https://example.com | Example | 官网 | S | 功能确认 | ... | ok |
```

状态值建议：

- `ok`：成功读取并用于分析。
- `partial`：只读到部分内容。
- `blocked`：403、验证码、登录墙、超时。
- `duplicate`：重复来源。
- `irrelevant`：内容和主题不相关。

## raw 文件规则

每个成功读取的来源都应保存一份摘录：

```text
raw/<source-slug>.md
```

文件内容：

```markdown
# <来源标题>

- URL:
- 来源等级:
- 读取时间:
- 用途:

## 摘要

## 关键摘录

## 对本次研究的影响
```

## 研究工作流

### Step 1：建立研究目录

创建 `docs/research/<yyyy-mm-dd-topic>/` 和固定文件。

### Step 2：渠道探测

对主题关键词运行 `tools/research-channel-probe.ps1`，把结果写入 `README.md` 或 `sources.md` 的“渠道探测”小节。

### Step 3：搜索发现

优先使用 PaiCLI 已有 `web_search` / StepSearch / 可配置搜索 API 找候选 URL。

不要把直接抓搜索结果页作为唯一来源。

### Step 4：正文读取

按顺序尝试：

1. `web_fetch`
2. 浏览器 snapshot
3. Jina Reader 兜底

拿不到正文时记录失败原因，不要反复重试同一渠道。

### Step 5：资料沉淀

更新：

- `sources.md`
- `raw/*.md`
- `competitors.md`
- `feature-matrix.md`

### Step 6：生成交付物

在资料充分后再生成：

- `ND.md`
- `PRD.md`
- `roadmap.md`
- `phase.md`

## 明确不做

- 不绕过验证码。
- 不做代理池。
- 不逆向平台签名算法。
- 不批量抓小红书详情页。
- 不批量抓公众号历史文章。
- 不替用户登录。
- 不把无法核验的内容写成确定事实。
