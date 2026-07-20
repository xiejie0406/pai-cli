# 第 27 期开发任务：通信能力（Communication）

> **开工前必读**：`AGENTS.md` / `phase-26-productivity.md`（同目录）
>
> **前置条件**：第 23 期微信 iLink 通道已完成，本期在此基础上扩展邮件和日历。

---

## 1. 目标与产出物

**一句话目标**：让 PaiCLI 能读写邮件、管理日历事件，把微信/邮件/日历统一纳入 Agent 能力。

### 用户场景

```
场景 1：邮件处理
用户："帮我读取最近未读邮件，摘要给我"
用户："帮我起草一封给供应商的报价询问邮件"
用户："把刚才的竞品分析报告发给 boss@company.com"

场景 2：日历/会议
用户："我明天下午有什么日程？"
用户："帮我在明天下午3点安排一个团队周会，1小时"
用户："取消周四上午的面试"
```

### 最终交付

- [ ] 邮件 MCP 接入（IMAP 读取 + SMTP 发送）
- [ ] Google Calendar MCP 接入（读日程 / 创建事件 / 删除事件）
- [ ] 微信通道能力增强：支持发送文件、图片（当前只支持文本）
- [ ] 通信模式 system prompt（`/mode communication`）

**明确不做**：
- 不做邮件附件的内容解析（PDF/Word，留 Phase 29）
- 不做企业邮箱 OAuth 复杂认证（只做标准 IMAP/SMTP）
- 不做群发营销邮件（防滥用）
- 不做实时邮件推送（轮询而非长连接，降低复杂度）

---

## 2. 技术调研

### 2.1 邮件接入方案对比

| 方案 | 协议 | 优点 | 缺点 |
|------|------|------|------|
| **方案 A（推荐）** | IMAP + SMTP + JavaMail | 通用，支持所有邮箱 | 需配置服务器地址 |
| 方案 B | Gmail API（OAuth2） | 功能全 | OAuth 流程复杂 |
| 方案 C | 邮件 MCP Server | 无需自研 | 需找可靠开源 MCP |

**推荐方案 A**，原因：
- JavaMail（`jakarta.mail`）是 Java 生态标准库，稳定可靠
- IMAP 协议支持 163/QQ/Gmail/企业邮所有主流邮箱
- 配置简单：`MAIL_HOST` / `MAIL_USER` / `MAIL_PASS` 三个环境变量
- 完全符合"零框架依赖"原则

**已有 MCP Server 调研**：
- `mcp-server-gmail`（Node.js，需 OAuth）
- `mcp-server-email`（Python，IMAP/SMTP，适合直接接入）

建议：优先尝试 `mcp-server-email` Python MCP，如不稳定再自研 Java 实现。

### 2.2 日历接入方案

| 方案 | 适用场景 | 接入难度 |
|------|---------|---------|
| Google Calendar API | Google 用户 | 中（需 OAuth2） |
| CalDAV 协议 | 苹果日历/企业日历 | 低（标准协议） |
| 本地 iCal 文件读写 | 离线场景 | 极低 |
| **官方 Google Calendar MCP** | Google 用户，标准接入 | 低（MCP 封装好了） |

**推荐**：Google Calendar 官方 MCP Server（`@google-labs/calendar-mcp`），配置 `GOOGLE_CALENDAR_CREDENTIALS` 即可接入。非 Google 用户走 CalDAV。

### 2.3 微信通道增强

当前第 23 期只支持文本消息。扩展到：
- 发送图片（base64 → iLink 图片 API）
- 发送文件（路径 → iLink 文件 API）

这需要在 `WechatMessageSender.java` 中新增媒体发送方法，并在 `WechatToolRegistry` 注册 `wechat_send_file` 工具。

---

## 3. 模块拆分

```
改动范围（≤ 8 个文件）：

MCP 配置（用户执行，非代码）：
  ~/.paicli/mcp.json   新增 email MCP server / calendar MCP server

src/main/java/com/paicli/wechat/
├── WechatMessageSender.java    （修改：新增 sendImage / sendFile 方法）
└── WechatToolRegistry.java     （修改：新增 wechat_send_file 工具）

src/main/resources/prompts/modes/
└── communication.md            （新建：通信场景 system prompt）

文档：
├── docs/mcp-communication-setup.md   （新建：邮件+日历 MCP 配置指南）
└── .env.example                       （修改：新增邮件相关环境变量）
```

---

## 4. 实现步骤

### Day 1：邮件 MCP 接入

**目标**：`/mcp` 显示 email server 已连接，Agent 能读未读邮件。

1. 在用户的 `~/.paicli/mcp.json` 中添加邮件 MCP 配置（写文档指导用户操作）：
   ```json
   {
     "mcpServers": {
       "email": {
         "command": "uvx",
         "args": ["mcp-server-email"],
         "env": {
           "IMAP_HOST": "${MAIL_IMAP_HOST}",
           "IMAP_USER": "${MAIL_USER}",
           "IMAP_PASS": "${MAIL_PASS}",
           "SMTP_HOST": "${MAIL_SMTP_HOST}"
         }
       }
     }
   }
   ```

2. 新建 `docs/mcp-communication-setup.md`：
   - 邮件 MCP 安装步骤（`pip install mcp-server-email`）
   - 各大邮箱 IMAP/SMTP 地址配置（163/QQ/Gmail）
   - `.env` 配置示例

3. 在 `.env.example` 新增：
   ```
   MAIL_IMAP_HOST=imap.163.com
   MAIL_SMTP_HOST=smtp.163.com
   MAIL_USER=xxx@163.com
   MAIL_PASS=授权码（非登录密码）
   ```

**验收**：
- `pip install mcp-server-email` + 配置 .env → `/mcp` 显示 email server 状态为 connected
- 用户说"帮我看最近5封未读邮件" → Agent 调 `mcp__email__list_emails` → 返回摘要

---

### Day 2：Google Calendar MCP 接入

**目标**：Agent 能查询日程和创建事件。

1. 文档指导用户安装 Google Calendar MCP：
   ```bash
   npm install -g @google-labs/calendar-mcp
   ```
   在 `~/.paicli/mcp.json` 添加：
   ```json
   "calendar": {
     "command": "npx",
     "args": ["-y", "@google-labs/calendar-mcp"],
     "env": { "GOOGLE_CALENDAR_CREDENTIALS": "${GOOGLE_CALENDAR_CREDENTIALS}" }
   }
   ```

2. 在 `communication.md` system prompt 中描述日历工具使用规范：
   - 创建事件前先确认时间和参与者
   - 删除/修改事件前必须显示当前详情并请用户确认

**验收**：
- "我明天有什么日程" → Agent 调 calendar MCP → 返回明天的事件列表
- "帮我明天3点创建1小时的团队周会" → Agent 创建事件并返回确认

---

### Day 3：微信通道增强 + 新建 communication.md

**目标**：微信能发图片/文件，并有通信场景 system prompt。

1. 在 `WechatMessageSender.java` 中新增：
   ```java
   public void sendImage(String toUser, String imagePath) { /* 调 iLink 图片 API */ }
   public void sendFile(String toUser, String filePath) { /* 调 iLink 文件 API */ }
   ```

2. 在 `WechatToolRegistry` 中注册 `wechat_send_file` 工具。

3. 新建 `src/main/resources/prompts/modes/communication.md`：
   ```markdown
   你是 PaiCLI 通信助手，专注于邮件处理、日历管理和消息通信。
   
   ## 邮件处理规范
   - 读取邮件：优先摘要形式，附发件人/时间/主题
   - 发送邮件：起草前确认收件人和主题，发送前展示草稿供用户确认
   - 不主动转发含隐私信息的邮件
   
   ## 日历操作规范
   - 创建事件前：确认时间、时长、参与者
   - 删除/修改前：先展示当前事件详情，用户确认后执行
   
   ## 微信通信规范
   - 发送文件前确认收件人和文件路径
   ```

**验收**：
1. 微信通道下，Agent 发送图片 → iLink 正常推送图片消息
2. `/mode communication` → 切换为通信助手模式
3. "帮我起草一封邮件" → Agent 展示草稿，确认后发送

---

## 5. 文档联动

- [ ] `AGENTS.md`：新增邮件/日历 MCP 配置说明，新增 `wechat_send_file` 工具描述
- [ ] `README.md`：新增"通信能力"章节
- [ ] `ROADMAP.md`：标记第 27 期完成
- [ ] `.env.example`：新增邮件环境变量
