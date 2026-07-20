# PaiCLI React Web 控制台 MVP 手测清单

> 本清单用于验收 `frontend/` React + TypeScript + Vite MVP。按仓库规则，Agent 不主动执行启动、构建或测试命令；以下命令由验收人手动执行。

---

## 1. 启动准备

### 1.1 Runtime API

```bash
PAICLI_RUNTIME_API_KEY=test java -jar target/paicli-1.0-SNAPSHOT.jar serve --http --port 8080
```

预期：

- Runtime API 在 `http://localhost:8080` 可访问。
- API Key 为 `test`。

### 1.2 前端开发服务

```bash
cd frontend
npm install
npm run dev
```

预期：

- Vite dev server 启动。
- 默认访问地址为 `http://localhost:3000`。
- 如果 3000 已被其他项目占用，可改用 `npm run dev -- --port 3001`，访问 `http://localhost:3001`。
- `/v1` 请求通过 Vite proxy 转发到 `http://localhost:8080`。

---

## 2. 连接页

### 2.1 首次打开

操作：

1. 打开 `http://localhost:3000`。
2. 不填写 Runtime API URL。
3. API Key 填 `test`。
4. 点击 `Connect`。

预期：

- 前端使用相对路径 `/v1`。
- 通过 Vite proxy 连接 Runtime API。
- 创建 thread 成功后进入三栏主界面。

### 2.2 API Key 错误

操作：

1. API Key 填 `wrong-key`。
2. 点击 `Connect`。

预期：

- 页面展示 `HTTP 401` 或 `unauthorized`。
- 不进入主界面。
- Connect 按钮恢复可用。

### 2.3 Runtime API 未启动

操作：

1. 停止 Runtime API。
2. API Key 填任意非空值。
3. 点击 `Connect`。

预期：

- 页面展示连接失败信息。
- 不进入主界面。
- 不永久停留在 connecting 状态。

---

## 3. 主界面

### 3.1 三栏布局

操作：

1. 成功连接后观察页面。

预期：

- 左侧显示 Sessions。
- 中间显示 Chat。
- 右侧显示 Runtime Events。
- 底部显示状态栏。
- 中文显示正常，无乱码。
- 没有 Vue demo 页面残留。

### 3.2 新建会话

操作：

1. 点击 Sessions 右上角 `+`。

预期：

- 新 thread 创建成功。
- 左侧新增会话。
- 新会话成为当前 active session。
- 事件列表为空或只显示当前会话事件。

---

## 4. 聊天流程

### 4.1 提交普通消息

操作：

1. 在输入框输入 `你好，简单介绍一下 PaiCLI`。
2. 按 Enter 或点击 Send。

预期：

- 用户消息立即出现在消息区。
- assistant 消息进入 streaming 状态。
- 输入框在运行期禁用。
- 状态栏显示 `running`。

### 4.2 `message.delta` 追加

操作：

1. 等待 Runtime API 返回事件。

预期：

- `message.delta` 的 `content` 被追加到 assistant 消息。
- Markdown 正常渲染。
- 代码块如果存在，使用 highlight.js 高亮。

### 4.3 `turn.completed`

操作：

1. 等待本轮完成。

预期：

- assistant 消息退出 streaming 状态。
- 输入框恢复可用。
- 状态栏回到 `idle`。
- 右侧事件时间线显示 `turn.completed`。

### 4.4 `turn.failed`

操作：

1. 构造一个会导致 Runtime API 失败的场景，或断开后端后提交消息。

预期：

- assistant 消息展示错误。
- 输入框恢复可用。
- 状态栏显示 `failed`。
- 页面不永久 loading。

---

## 5. 事件时间线

### 5.1 基础事件展示

操作：

1. 完成一轮普通消息。
2. 查看右侧 Runtime Events。

预期：

- 至少能看到 `turn.started`、`message.delta`、`turn.completed`。
- 每个事件显示 seq 和 type。
- 展开事件可看到 JSON data。

### 5.2 未知事件兼容

操作：

1. 如果后端返回未知 event type，观察右侧事件时间线。

预期：

- 页面不崩溃。
- 未知 event 仍显示 seq、type 和 raw JSON data。

---

## 6. 刷新与本地配置

### 6.1 localStorage 配置

操作：

1. 成功连接后刷新页面。
2. 回到连接页。

预期：

- Runtime API URL 和 API Key 从 localStorage 回填。
- 注意：这里只保存 Runtime API Key，不保存任何 LLM Provider API Key。

---

## 7. 收尾检查

- [ ] `frontend/src` 下不存在 `.vue` 文件。
- [ ] `frontend/package.json` 不包含 `vue` 或 `@vitejs/plugin-vue`。
- [ ] `frontend/vite.config.ts` 使用 `@vitejs/plugin-react`。
- [ ] README 包含 Runtime API + Web 前端启动说明。
- [ ] AGENTS.md 未把 Web 控制台标记为正式稳定能力。
- [ ] 没有提交 `node_modules/`、`dist/` 或真实 API Key。
