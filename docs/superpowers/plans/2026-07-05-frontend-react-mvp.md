# PaiCLI React Web 控制台 MVP 实施计划

> 本计划承接 `docs/superpowers/specs/2026-07-05-frontend-mvp-design.md`。
>
> **执行约束**：
> - 先确认计划，再编码。
> - 用户已确认：删除现有 Vue demo，不归档。
> - 用户已确认：包管理器固定使用 npm。
> - 用户已确认：MVP 不引 UI 组件库，先用纯 CSS。
> - 用户已确认：本地跨域通过 Vite proxy 处理。
> - 用户已确认：README 必更，AGENTS.md 暂不更新为正式能力。
> - 用户已确认：MVP 不新增 Runtime API 事件协议，只消费已有事件。
> - 按 AGENTS.md 规则：不主动运行 `npm install`、`npm run build`、`mvn test`、`mvn package`，除非用户明确要求。
> - 每天完成后都要更新当天对应文档记录：目标、产物、验收结果、遗留问题。

---

## 1. 目标

把 PaiCLI 的 Web 前端主线切到：

```text
React + TypeScript + Vite + TanStack Query + Zustand
```

最终交付一个最小可用的本地 Web 控制台：

- 能连接 PaiCLI Runtime API。
- 能创建 thread。
- 能提交 turn。
- 能轮询并解析 Runtime events。
- 能展示用户消息、Agent 回复、运行状态、失败信息。
- 能展示基础事件时间线。
- 删除旧 Vue demo，避免前端主线混乱。

---

## 2. 成功标准

- [ ] `frontend/` 是 React + TypeScript + Vite 主线。
- [ ] 旧 Vue demo 已删除，不再作为默认前端入口。
- [ ] 页面中文无乱码。
- [ ] Runtime API URL / API Key 可配置。
- [ ] `POST /v1/threads` 可创建会话。
- [ ] `POST /v1/threads/{id}/turns` 可提交用户输入。
- [ ] `GET /v1/threads/{id}/events?after={seq}` 可轮询事件。
- [ ] `message.delta` 能追加到 assistant 消息。
- [ ] `turn.completed` / `turn.failed` 都能正确结束 loading。
- [ ] 未知 event 不会导致页面崩溃。
- [ ] README 或开发文档说明如何启动前端和 Runtime API。

---

## 3. 预计改动范围

### 删除

| 路径 | 处理 |
|------|------|
| `frontend/src/App.vue` | 删除 |
| `frontend/src/main.js` | 删除 |
| `frontend/src/api.js` | 迁移为 React 主线的 `src/api/runtime.ts` |
| `frontend/src/components/*.vue` | 删除 |
| `frontend/src/style.css` | 参考后重写为 React 主线样式 |

### 新增 / 重写

| 路径 | 职责 |
|------|------|
| `frontend/package.json` | React/Vite 依赖与脚本 |
| `frontend/tsconfig.json` | TypeScript 配置 |
| `frontend/vite.config.ts` | Vite React 配置 |
| `frontend/src/main.tsx` | React 入口 |
| `frontend/src/App.tsx` | 应用根布局与状态编排 |
| `frontend/src/api/runtime.ts` | Runtime API client |
| `frontend/src/types/runtime.ts` | Thread / Turn / Event 类型 |
| `frontend/src/store/ui.ts` | Zustand UI 状态 |
| `frontend/src/hooks/useRuntimeEvents.ts` | 事件轮询与消息拼装 |
| `frontend/src/components/ConnectPanel.tsx` | Runtime API 连接配置 |
| `frontend/src/components/Sidebar.tsx` | 会话列表 |
| `frontend/src/components/ChatView.tsx` | 对话主区域 |
| `frontend/src/components/MessageBubble.tsx` | 消息渲染 |
| `frontend/src/components/EventTimeline.tsx` | 事件时间线 |
| `frontend/src/components/StatusBar.tsx` | 状态展示 |
| `frontend/src/styles.css` | 全局样式 |
| `docs/04-testing/frontend-react-mvp-manual-test.md` | 手测清单 |

### 可能联动

| 路径 | 条件 |
|------|------|
| `README.md` | 必须新增前端启动说明 |
| `AGENTS.md` | MVP 暂不更新为正式能力，等验收后再纳入项目快照 |
| `docs/superpowers/specs/2026-07-05-frontend-mvp-design.md` | 如果实施中调整架构决策 |

---

## 4. 每日计划

### Day 1：清理旧 Vue demo，建立 React 主线骨架

**目标**：明确 `frontend/` 的默认前端入口是 React，不再让 Vue demo 和新主线混在一起。

**开发产物**：

- 旧 Vue demo 删除。
- 新建 React + TypeScript + Vite 基础工程。
- 页面能渲染静态布局：左侧会话栏、中间聊天区、右侧 Runtime 面板。
- 不接真实 API，只完成前端工程骨架和视觉结构。

**文档产物**：

- 更新本计划 Day 1 执行记录。
- 新增或更新 `docs/04-testing/frontend-react-mvp-manual-test.md`，写入 Day 1 手测项。

**验收**：

```text
手动打开前端页面
预期：看到三栏 Web 控制台骨架，无 Vue 页面残留，无中文乱码
```

**建议命令（由用户决定是否执行）**：

```bash
cd frontend
npm install
npm run dev
```

---

### Day 2：Runtime API Client 与连接页

**目标**：完成前端与 PaiCLI Runtime API 的最小连接闭环。

**开发产物**：

- `src/api/runtime.ts`
  - `setRuntimeConfig`
  - `getRuntimeConfig`
  - `createThread`
  - `sendTurn`
  - `fetchEvents`
- `src/types/runtime.ts`
  - `RuntimeEvent`
  - `RuntimeThread`
  - `RuntimeTurn`
  - `RuntimeConfig`
- `ConnectPanel.tsx`
  - Runtime API URL 输入
  - API Key 输入
  - 连接按钮
  - 连接失败错误展示
- 配置保存到 `localStorage`，但不保存任何 LLM Provider API Key。
- Vite proxy 把 `/v1` 转发到 `http://localhost:8080`，前端默认使用相对路径 `/v1`，避免本地开发跨域。

**文档产物**：

- 更新 `docs/04-testing/frontend-react-mvp-manual-test.md` 的连接测试步骤。
- 如连接方式和设计文档不一致，同步更新设计文档。

**验收**：

```text
输入 Runtime API URL 和 API Key 后点击 Connect
预期：成功时创建 thread 并进入主界面；失败时展示 HTTP 状态或错误信息
```

**建议命令（由用户决定是否执行）**：

```bash
PAICLI_RUNTIME_API_KEY=test java -jar target/paicli-1.0-SNAPSHOT.jar serve --http --port 8080
cd frontend
npm run dev
```

---

### Day 3：Chat 主流程与事件轮询

**目标**：用户能发消息，并看到 Agent 返回内容。

**开发产物**：

- `ChatView.tsx`
  - 消息列表
  - 输入框
  - 发送按钮
  - busy 状态禁用输入
- `MessageBubble.tsx`
  - user / assistant 样式区分
  - Markdown 渲染
  - 代码块高亮
- `useRuntimeEvents.ts`
  - 每 500-800ms 轮询 `events?after=lastSeq`
  - 维护 `lastSeq`
  - 处理 `message.delta`
  - 处理 `turn.completed`
  - 处理 `turn.failed`

**文档产物**：

- 更新 `docs/04-testing/frontend-react-mvp-manual-test.md` 的聊天流程测试。
- 记录事件类型和 UI 映射关系。

**验收**：

```text
提交一条普通消息
预期：用户消息立即出现；assistant 消息进入 streaming；收到 message.delta 后追加内容；完成后输入框恢复可用
```

**建议命令（由用户决定是否执行）**：

```bash
cd frontend
npm run dev
```

---

### Day 4：事件时间线、错误态与未知事件兼容

**目标**：用户能看懂一轮 Agent 的运行过程，异常时页面不会卡死。

**开发产物**：

- `EventTimeline.tsx`
  - 展示 `seq`
  - 展示 event type
  - 展示简化后的 data
  - 未知事件展示 raw JSON
- `StatusBar.tsx`
  - `idle`
  - `connecting`
  - `running`
  - `failed`
- 错误处理
  - 连接失败
  - 发送失败
  - 轮询失败
  - `turn.failed`
  - JSON 解析失败

**文档产物**：

- 更新 `docs/04-testing/frontend-react-mvp-manual-test.md` 的错误态测试。
- 如新增事件展示约定，同步更新设计文档的 Runtime API 契约章节。

**验收**：

```text
断开 Runtime API 或填错 API Key
预期：页面展示错误，停止 loading，输入框状态可恢复

接收未知 event
预期：页面不崩溃，事件时间线展示 raw data
```

---

### Day 5：文档联动、收尾与交付检查

**目标**：把 MVP 变成可交付状态，补齐用户和执行 Agent 能读懂的文档。

**开发产物**：

- 清理未使用文件、未使用依赖、旧 Vue 残留。
- 确认 `frontend/` 默认入口只有 React 主线。
- 确认页面文案、错误提示、空状态完整。

**文档产物**：

- `docs/04-testing/frontend-react-mvp-manual-test.md`
  - 完整手测清单
  - 每项操作和预期结果
- `README.md`
  - Runtime API + Web 前端启动说明
  - API Key 配置说明
- `AGENTS.md`
  - MVP 暂不更新；验收后如果 Web 控制台成为稳定能力，再更新项目快照和常用命令
- 本计划文档
  - 更新完成状态、风险、遗留问题

**验收**：

```text
按 README 启动 Runtime API 和前端
预期：能完成连接、发消息、展示回复、展示事件、错误恢复
```

**建议命令（由用户决定是否执行）**：

```bash
cd frontend
npm run build
```

---

## 5. 手测清单要求

`docs/04-testing/frontend-react-mvp-manual-test.md` 至少包含：

1. 首次打开前端，未配置 Runtime API。
2. API Key 错误。
3. Runtime API 未启动。
4. Runtime API 连接成功。
5. 新建 thread。
6. 提交普通消息。
7. `message.delta` 正常追加。
8. `turn.completed` 后输入框恢复。
9. `turn.failed` 后展示错误。
10. 未知 event 展示 raw data。
11. 页面刷新后读取 localStorage 配置。
12. 中文显示无乱码。

---

## 6. 风险与回滚

| 风险 | 说明 | 应对 |
|------|------|------|
| Vue demo 删除后丢参考 | 旧代码包含 Runtime API 调用样例 | 删除前已阅读并迁移 API 调用形态到 `src/api/runtime.ts` |
| Runtime API 事件不够细 | 当前只有基础事件，tool call / thinking 不完整 | MVP 先展示已有事件，后续扩展事件协议 |
| SSE 不是长连接 | 当前是事件回放式 SSE | 前端先用轮询封装，后续替换实现不改 UI |
| API Key 存 localStorage | 本地控制台可接受，但有泄露风险 | 文档明确仅保存 Runtime API Key，不保存 Provider Key |
| 前端改动超过 10 文件 | 本计划预计会超过 10 文件 | 已先写设计文档和实施计划，确认后再编码 |

---

## 7. 提交建议

如果分阶段提交，建议：

```text
docs(frontend): add React Web console MVP plan
feat(frontend): scaffold React TypeScript Web console
feat(frontend): connect Runtime API and thread creation
feat(frontend): add chat flow and event polling
feat(frontend): add event timeline and error states
docs(frontend): add Web console manual test guide
```

如果用户要求一次性提交，则按 AGENTS.md 规则一次提交本次相关改动，不使用 `git add -A`。

---

## 8. 后续验收步骤

当前实现已完成，后续由用户按手测清单验收：

1. 启动 Runtime API。
2. 启动 `frontend/` Vite dev server。
3. 按 `docs/04-testing/frontend-react-mvp-manual-test.md` 逐项验收。
4. 如验收通过，再决定是否把 Web 控制台写入 `AGENTS.md` 项目快照。

---

## 9. 本轮执行记录

用户已确认本计划中的关键决策后，本轮已按 Day 1 至 Day 5 一次性完成 MVP 实施：

- Day 1：已删除旧 Vue 入口和组件，`frontend/` 已切换为 React + TypeScript + Vite。
- Day 2：已实现 `src/api/runtime.ts`、`src/types/runtime.ts` 和连接页，默认通过 Vite proxy 使用 `/v1`。
- Day 3：已实现 Chat 主流程、消息气泡、Markdown 渲染、highlight.js 代码高亮和事件轮询 hook。
- Day 4：已实现事件时间线、运行状态栏、失败态处理和未知事件 raw data 展示。
- Day 5：已新增 `docs/04-testing/frontend-react-mvp-manual-test.md`，并在 `README.md` 补充 Runtime API + Web 前端启动说明。

未执行的验证：

- 未运行 `npm install`。
- 未运行 `npm run dev`。
- 未运行 `npm run build` 或 `npm run typecheck`。
- 未运行 `mvn` 相关命令。

原因：AGENTS.md 明确要求用户未明确要求时不主动安装依赖、构建、启动或跑测试；本轮仅做代码和文档改动，等待用户验收。
