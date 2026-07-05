# PaiCLI 前端架构与 Web 控制台 MVP 设计

> 本文是 PaiCLI 图形化前端的最小可行方案。目标不是立刻重做一个庞大的 IDE，而是基于 Runtime API 做出一个能真实使用、能继续演进的 Web 控制台。

---

## 1. 结论

PaiCLI 现在不是没有前端，而是前端形态主要集中在两层：

- **终端前端**：JLine inline TUI、底部状态栏、Markdown 渲染、输入高亮、补全。
- **Web 雏形**：仓库已有 `frontend/`，当前是 Vue 3 + Vite 的轻量聊天界面，已经开始对接 Runtime API，但还不应视为最终技术栈约束。

推荐路线：

```text
短期：保留 Java CLI 核心 + Runtime API，补齐 React Web 控制台 MVP
中期：Web 控制台扩展为 Agent 工作台
长期：按需把 Web 控制台包成 Tauri / Electron 桌面端
```

本期目标技术栈推荐使用 **React + TypeScript + Vite**。已有 Vue/Vite 前端可以作为接口调用和页面布局参考，但如果要把 Web 控制台作为后续 Agent 工作台的长期主线，应从 MVP 起统一到 React 技术路线，避免后续再迁移一次。

---

## 2. 为什么不是继续 Vue

这里要区分两个问题：

```text
最快把现有 demo 跑起来：继续 Vue 成本最低
长期做 Agent 工作台：React 更适合作为主线
```

之前看到仓库里已有 `frontend/` 是 Vue/Vite，我把方案收敛成“沿用 Vue”。这个判断适合**抢救现有 demo**，但不适合你刚才问的“我们应该怎么样做一个前端，用什么技术和架构”。对 PaiCLI 这种会长期演进为复杂 Agent 面板的产品，推荐仍然是 React。

React 的优势不在“能不能做聊天框”，而在后续复杂度：

- Agent 消息流、tool call、审批、任务、MCP、Memory、文件 diff 都适合组件化拆分。
- TypeScript 能把 Runtime API 事件契约管起来，避免事件类型越来越多以后靠猜。
- TanStack Query 很适合 REST + 事件轮询 / SSE 的混合状态。
- React 生态里 Monaco、xterm.js、虚拟列表、数据表格、可访问组件都更成熟。
- 后续如果做桌面壳，React + Vite 也能平滑进入 Tauri / Electron。

所以本文按 **React 主线** 写。现有 Vue 只作为历史雏形或参考实现。

---

## 3. 目标与不做

### 3.1 MVP 目标

交付一个本地 Web 控制台，用户打开浏览器后可以：

1. 配置 Runtime API 地址和 API Key。
2. 创建一个会话 thread。
3. 输入消息并提交给 PaiCLI Agent。
4. 看到 Agent 输出、运行状态和失败信息。
5. 看到基础事件流：`turn.started`、`message.delta`、`turn.completed`、`turn.failed`。
6. 保留后续扩展工具调用、审批、文件 diff、Memory、MCP 面板的位置。

### 3.2 明确不做

MVP 阶段不做：

- 不替换 CLI / JLine TUI，Web 是新入口，不是替代入口。
- 不让浏览器直接访问 LLM Provider。
- 不让浏览器直接读写本地文件。
- 不绕过 PathGuard、CommandGuard、HITL、AuditLog。
- 不做完整 IDE，不内置 Monaco diff 编辑器。
- 不做云端多用户账号体系。
- 不做 Tauri / Electron 打包。
- 不把现有 Vue 雏形继续扩成长期工作台；旧 Vue demo 直接删除，React 主线原地接管 `frontend/`。

---

## 4. 技术选型

### 4.1 推荐 MVP 技术栈

```text
React
TypeScript
Vite
TanStack Query
Zustand
marked
highlight.js
```

选择理由：

- **React**：适合长期演进为复杂 Agent 工作台，组件生态、调试生态、招聘和协作成本都更低。
- **TypeScript**：Runtime API 的事件类型会持续扩展，`turn`、`tool_call`、`approval`、`usage` 这类结构适合尽早类型化。
- **Vite**：轻量、启动快，适合本地 Web 控制台和后续桌面壳打包。
- **TanStack Query**：适合管理 REST 请求、事件轮询、失败重试、缓存失效和后台刷新。
- **Zustand**：适合保存 UI 本地状态，比如侧栏、当前 thread、面板展开状态、输入草稿。
- **marked + highlight.js**：承担 Markdown 和代码块渲染。

### 4.2 现有 Vue 雏形如何处理

仓库已有 `frontend/` 是 Vue 3 + Vite。它的价值是：

- 已经验证了 Runtime API 的基本调用路径。
- 已经有聊天布局、配置页、消息气泡、会话侧栏的雏形。
- 可以帮助确认 MVP 的交互范围。

但它不建议继续作为长期主线：

- 产品架构推荐 React 作为 Agent 工作台目标栈。
- 复杂面板、事件时间线、审批、文件 diff、任务列表、多路状态管理会让前端复杂度明显上升。
- 现在迁移成本低；等 Vue 版本继续堆功能后再迁 React，成本更高。

处理建议：

```text
删除旧 Vue 实现
用 React + TypeScript + Vite 原地重建 frontend/
```

旧 Vue 代码已用于确认 Runtime API 调用形态，实施时不再归档，避免仓库长期存在双前端入口。

### 4.3 后续可升级技术

当页面扩展到 Agent 工作台时，可以再引入：

```text
Monaco Editor         文件查看、diff、局部编辑
xterm.js              命令输出、终端日志、后台任务日志
React Router          多页面工作台：Chat / Tasks / MCP / Memory / Settings
Radix UI / shadcn     可访问性好的基础组件和设计系统
虚拟列表              长会话、长日志、长事件流性能优化
```

桌面端候选：

| 方案 | 适合阶段 | 取舍 |
|------|----------|------|
| Tauri | Web 控制台稳定后 | 轻量，但引入 Rust 和系统 WebView 差异 |
| Electron | 需要最快桌面交付时 | 生态成熟，但包体和内存更重 |
| JavaFX | 不推荐 | 和 Web UI 生态割裂，迭代慢 |

---

## 5. 总体架构

```text
Browser Web Console
  |
  | HTTP + event-stream replay
  v
PaiCLI Runtime API
  |
  | TaskRunner / Headless Agent
  v
PaiCLI Core
  |
  +-- Agent / Plan / Multi-Agent
  +-- ToolRegistry
  +-- MemoryManager
  +-- MCP Server Manager
  +-- HITL / Policy / Audit
  +-- SnapshotService
```

### 5.1 前后端边界

前端负责：

- 页面布局。
- 本地 UI 状态。
- Runtime API 配置。
- 消息输入与展示。
- 事件流解析。
- 错误提示。
- 可视化工具调用、审批、任务状态。

后端负责：

- API Key 校验。
- 会话创建。
- Agent 执行。
- 工具调用。
- 权限策略。
- 文件系统边界。
- 命令执行边界。
- 审计记录。
- 事件持久化和回放。

浏览器永远不直接做危险动作，只表达用户意图。

---

## 6. Runtime API 契约

当前代码已有主路径：

```text
POST /v1/threads
POST /v1/threads/{threadId}/turns
GET  /v1/threads/{threadId}/events?after={seq}
```

认证头：

```text
Authorization: Bearer <key>
X-PaiCLI-API-Key: <key>
```

MVP 事件类型：

| 事件 | 用途 |
|------|------|
| `thread.created` | thread 创建成功 |
| `turn.started` | 一轮 Agent 执行开始 |
| `message.delta` | Agent 输出增量或一次性结果 |
| `turn.completed` | 当前轮结束 |
| `turn.failed` | 当前轮失败 |

后续建议扩展事件：

| 事件 | 用途 |
|------|------|
| `thinking.delta` | reasoning / thinking 展示 |
| `tool.call` | 工具调用开始 |
| `tool.result` | 工具调用结果 |
| `approval.requested` | 需要人工审批 |
| `approval.resolved` | 审批完成 |
| `usage.updated` | token / cost / elapsed |
| `context.compacted` | 上下文压缩发生 |

### 6.1 MVP 轮询策略

现阶段 `GET /events` 是事件回放式 SSE，不是持续阻塞长连接。前端 MVP 可以继续轮询：

```text
send turn
  -> 每 500-800ms 拉取 events?after=lastSeq
  -> 根据 event id 更新 lastSeq
  -> 收到 turn.completed / turn.failed 后停止
```

后续如果 Runtime API 改为真正的长连接 SSE，前端只需要把 `fetchEvents` 替换为 `EventSource` 或 fetch streaming，页面状态模型不用大改。

---

## 7. 前端目录建议

推荐用 React 主线原地接管 `frontend/`：

```text
frontend/
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── src/
    ├── main.tsx
    ├── App.tsx
    ├── api/
    │   └── runtime.ts          Runtime API client
    ├── types/
    │   └── runtime.ts          Thread / Turn / Event 类型
    ├── store/
    │   └── ui.ts               Zustand UI 状态
    ├── hooks/
    │   └── useRuntimeEvents.ts 事件轮询与状态拼装
    ├── components/
    │   ├── ConnectPanel.tsx    API 地址和 Key 配置
    │   ├── Sidebar.tsx         会话列表
    │   ├── ChatView.tsx        对话主区域
    │   ├── MessageBubble.tsx   消息渲染
    │   ├── EventTimeline.tsx   事件/工具调用时间线
    │   └── StatusBar.tsx       当前运行状态
    └── styles.css
```

---

## 8. 页面草图

### 8.1 首次连接页

```text
┌────────────────────────────────────────────────────────────┐
│ PaiCLI Web Console                                         │
│                                                            │
│ Runtime API URL                                            │
│ [ http://localhost:8080                                  ] │
│                                                            │
│ API Key                                                    │
│ [ ****************************************************** ] │
│                                                            │
│ [ Connect ]                                                │
│                                                            │
│ 状态：未连接                                               │
└────────────────────────────────────────────────────────────┘
```

连接页只做三件事：

- 保存 `baseUrl`。
- 保存 `apiKey`。
- 调用 `POST /v1/threads` 验证连通性。

### 8.2 MVP 主界面

```text
┌───────────────┬────────────────────────────────────────────┬────────────────────┐
│ Sessions      │ Chat                                       │ Runtime            │
│               │                                            │                    │
│ + New         │ PaiCLI                                     │ status: idle       │
│               │                                            │ model: unknown     │
│ 新对话 1       │ > 用户输入                                 │ thread: xxx        │
│ 新对话 2       │                                            │ last seq: 42       │
│               │ < Agent 输出                               │                    │
│               │                                            │ Events             │
│               │ [ tool / event timeline placeholder ]       │ - turn.started     │
│               │                                            │ - message.delta    │
│               │                                            │ - completed        │
│               │                                            │                    │
│               │ [ 输入消息...                         ][>] │                    │
└───────────────┴────────────────────────────────────────────┴────────────────────┘
```

### 8.3 移动端布局

移动端不做复杂三栏，采用：

```text
顶部：当前会话 + 状态
中间：消息流
底部：输入框
抽屉：Sessions / Runtime / Events
```

---

## 9. 前端状态模型

MVP 预置 TanStack Query，后续用于更多 REST 服务端状态；当前最小事件轮询由 `useRuntimeEvents` 封装。Zustand 管本地 UI 状态。根状态可以先保持很薄：

```ts
type RuntimeState = {
  connected: boolean
  baseUrl: string
  apiKey: string
  status: 'idle' | 'connecting' | 'running' | 'failed'
}

type SessionState = {
  activeSessionId: string | null
  sessions: Array<{
    id: string
    threadId: string
    title: string
    lastSeq: number
    busy: boolean
    messages: Message[]
    events: RuntimeEvent[]
  }>
}
```

消息结构：

```ts
type Message = {
  role: 'user' | 'assistant' | 'system'
  content: string
  streaming: boolean
  error?: string | null
  events?: RuntimeEvent[]
  toolCalls?: ToolCall[]
}
```

事件结构：

```ts
type RuntimeEvent = {
  seq: number
  type: string
  data: unknown
  createdAt?: string | null
}
```

后续扩展工具调用时，不要把工具调用硬塞进纯文本，应该作为 message 的结构化子项：

```ts
type ToolCall = {
  id: string
  name: string
  args: unknown
  status: 'running' | 'completed' | 'failed'
  result?: unknown
}
```

---

## 10. MVP 实施步骤

### Day 1：建立 React MVP 骨架

目标：建立 React + TypeScript + Vite 的 Web 控制台主线。

改动建议：

1. 删除当前 Vue 雏形。
2. 新建 React + TypeScript + Vite 前端主线。
3. 建立 `api/runtime.ts`，封装 Runtime API。
4. 建立 `types/runtime.ts`，定义 thread、turn、event 类型。
5. 实现连接页，连接失败时显示可读错误，不只 `alert`。

验收：

```text
手动打开前端页面，输入 Runtime API URL 和 API Key
预期：连接成功后进入主界面；连接失败时展示 HTTP 状态或错误信息
```

### Day 2：补齐消息流与事件面板

目标：用户能看懂一轮 Agent 到底发生了什么。

改动建议：

1. 消息区显示 user / assistant。
2. 右侧显示 Runtime 状态：`idle`、`running`、`failed`。
3. 右侧显示事件列表，至少展示事件类型和 seq。
4. `message.delta` 追加到当前 assistant 消息。
5. `turn.completed` 停止 loading。
6. `turn.failed` 停止 loading 并展示错误。

验收：

```text
提交一条普通消息
预期：能看到用户消息、Agent 回复、事件列表，完成后输入框恢复可用
```

### Day 3：为工具调用和审批预留结构

目标：不实现完整 HITL，但 UI 架构不堵死后续扩展。

改动建议：

1. 增加 `EventTimeline`。
2. 对未知事件类型也能展示原始 JSON。
3. 预留 `tool.call` / `tool.result` 的展示逻辑。
4. 预留 `approval.requested` 的卡片位置，但不主动模拟审批。

验收：

```text
构造或接收未知 event
预期：页面不崩溃，事件面板展示 raw data
```

---

## 11. 安全边界

Web 控制台必须遵守 PaiCLI 原有安全模型：

- API Key 只用于连接本地 Runtime API。
- 前端不保存 Provider API Key。
- 前端不直接读 `.env`。
- 前端不直接执行 shell。
- 前端不直接读写本地文件。
- 所有工具调用必须继续经过后端 ToolRegistry。
- 文件访问必须继续经过 PathGuard。
- 命令执行必须继续经过 CommandGuard / HITL。
- 非交互场景下必须遵守默认拒绝策略。

Runtime API 绑定地址需要谨慎：

- 本地桌面使用建议绑定 `127.0.0.1`。
- 如果绑定 `0.0.0.0` 用于局域网访问，必须明确 API Key、安全提示和部署边界。
- 是否修改默认 bind 行为属于后端行为变更，应单独走代码和文档联动。

---

## 12. 和现有 CLI 的关系

Web 控制台不是新 Agent，而是 PaiCLI Core 的另一种入口。

```text
CLI Inline TUI
  -> Main
  -> Renderer
  -> Agent

Web Console
  -> Runtime API
  -> TaskRunner
  -> Agent
```

两边应该共享：

- Agent 执行链路。
- ToolRegistry。
- MemoryManager。
- MCP 配置。
- 权限策略。
- SnapshotService。

两边可以不同：

- 展示方式。
- 输入控件。
- 会话列表 UI。
- 事件可视化。
- 手工审批交互形态。

---

## 13. 后续演进路线

### 13.1 Agent 工作台

MVP 稳定后，Web 控制台可以扩展为：

```text
Chat
Tasks
Plan DAG
MCP Servers
Skills
Memory
Snapshots
Settings
```

### 13.2 文件与 diff

当后端 Runtime API 暴露安全文件视图后，再做：

- 文件树。
- 只读文件预览。
- Agent 修改 diff。
- Side-Git snapshot 浏览。
- 局部接受 / 拒绝变更。

注意：这些都必须走后端安全 API，不让浏览器直接碰本地路径。

### 13.3 桌面端

等 Web 控制台稳定后再判断：

```text
如果重点是轻量本地工具：Tauri
如果重点是最快交付和插件生态：Electron
如果只是本机使用：继续浏览器 + localhost
```

---

## 14. 最小完成标准

MVP 算完成需要满足：

- [ ] 前端能连接 Runtime API。
- [ ] 能创建 thread。
- [ ] 能提交 turn。
- [ ] 能轮询并解析 events。
- [ ] 能展示 assistant 输出。
- [ ] 失败时不会永久 loading。
- [ ] 页面中文不乱码。
- [ ] 不绕过后端权限策略。
- [ ] 文档说明如何手测。

建议手测命令由用户决定是否执行：

```bash
PAICLI_RUNTIME_API_KEY=test java -jar target/paicli-1.0-SNAPSHOT.jar serve --http --port 8080
cd frontend
npm install
npm run dev
```

---

## 15. 推荐下一步

下一步可以直接按 Day 1 推进：

1. 删除现有 Vue 雏形。
2. 新建 React + TypeScript + Vite 主线。
3. 实现 Runtime API 连接页和基础 Chat。
4. 把 Runtime API 事件展示成右侧时间线。
5. 只做一个能跑通的本地 Web 控制台，不先做桌面壳。
