# PaiCLI MCP 实现原理与测试指南

> 本文档解释 `com.paicli.mcp` 模块如何把 Model Context Protocol (MCP) 接入 PaiCLI 的 Agent 工具层，
> 并给出可执行的单元测试、Mock server 搭建与手工验收步骤。
> 配套阅读：`docs/05-phases/10-24-platform/phase-10-mcp-core.md`（核心协议）、`docs/05-phases/10-24-platform/phase-11-mcp-advanced.md`（resources / prompts / 通知）、
> `AGENTS.md`（仓库级约束）。

## 1. 一句话总结

PaiCLI 把每个 MCP server 当成"动态工具源"：启动期按配置 spawn / HTTP 连上去，
把 server 暴露的 `tools/list` 注册成 `mcp__{server}__{tool}` 命名的内置工具，
LLM 在 ReAct / Plan / Team 路径里调这些工具时，PaiCLI 把 JSON 参数转给 server 的 `tools/call`，
再把结果（text / image / resource）原样送回 LLM。所有 MCP 工具自动走 `HITL` 审批 + `AuditLog` 审计 + `BrowserGuard`（若涉及浏览器）。

## 2. 模块结构（29 文件，约 3k 行）

```text
src/main/java/com/paicli/mcp/
├── McpClient.java              单 server 的 RPC 门面（list/call/read/listResources/...）
├── McpServer.java              单 server 状态：name / config / status / tools / errorMessage
├── McpServerManager.java       多 server 生命周期 + 与 ToolRegistry 的桥
├── McpServerStatus.java        enum: STARTING / READY / DISABLED / ERROR
├── config/
│   ├── McpConfigFile.java      { mcpServers: { name -> McpServerConfig } }
│   ├── McpServerConfig.java    command / url 二选一 + env / headers / disabled
│   └── McpConfigLoader.java    合并用户级 + 项目级；${VAR} 展开；step_search 自动注入
├── jsonrpc/
│   ├── JsonRpcClient.java      请求 / 响应 / 通知路由，per-request 超时
│   ├── JsonRpcMessage.java     record: Request / Response / Notification / Error
│   └── JsonRpcException.java   JSON-RPC error code 包装
├── transport/
│   ├── McpTransport.java       接口：send / onReceive / close + stderrLines/processId/transportName
│   ├── StdioTransport.java     ProcessBuilder + 三流（stdin 同步、stdout/stderr 各起 daemon）
│   └── StreamableHttpTransport.java  OkHttp + SSE 解析 + Mcp-Session-Id 维护
├── protocol/
│   ├── McpInitializeRequest.java   protocolVersion = 2025-03-26
│   ├── McpInitializeResult.java / McpCapabilities.java
│   ├── McpToolDescriptor.java   record: serverName / name / namespacedName (mcp__{server}__{tool})
│   ├── McpCallToolRequest.java / McpCallToolResult.java
│   ├── McpContent.java          text / image / resource 的 union record
│   └── McpSchemaSanitizer.java  清 $ref / anyOf / oneOf + 截断超长 description
├── resources/
│   ├── McpResourceDescriptor.java
│   ├── McpResourceContent.java
│   ├── McpResourceCache.java    server / uri 粒度的 staleness 标记
│   └── McpResourceTool.java     虚拟工具：list_resources / read_resource
├── mention/
│   ├── AtMentionParser.java     正则匹配 `@server:proto://path`
│   ├── AtMentionExpander.java   展开成 `<resource>...</resource>` XML 块
│   └── AtMentionCompleter.java  JLine 补全器（输入 `@` 时触发）
└── notifications/
    └── NotificationRouter.java  单线程 daemon 派发 handler，避免自死锁
```

测试在 `src/test/java/com/paicli/mcp/`，10 个测试类覆盖全部子包（详见第 11 节）。

## 3. 端到端数据流

```text
  用户 (CLI)                      PaiCLI                            MCP server
  ─────────────                  ──────────                         ──────────
  启动 CLI
        │  读 ~/.paicli/mcp.json + .paicli/mcp.json
        │  ├─ 缺文件? 写入默认 chrome-devtools 配置
        │  └─ STEP_API_KEY? 自动注入 step_search
        │
        │   McpServerManager.startAll(8s)
        ├──────────────────────────────────► StdioTransport / StreamableHttpTransport
        │   ├─ createTransport()
        │   ├─ JsonRpcClient.request("initialize", ...)
        │   ├─ sendNotification("notifications/initialized")
        │   ├─ request("tools/list")
        │   ├─ 若 capability.resources → 追加 request("resources/list")
        │   ├─ 若 capability.prompts   → 追加 request("prompts/list")
        │   ├─ ToolRegistry.replaceMcpToolsForServer(serverName, ...)
        │   │     └─ 注册 mcp__{server}__{tool}、list_resources、read_resource
        │   └─ server.status = READY
        │
  输入 `/mcp` ──────► 列出所有 server 的状态、tool 数、elapsed、logs 摘要
  输入 `@filesystem:file:///README.md`
        │
        │   AtMentionExpander.expand(userInput)
        │     └─ 调用 serverManager.readResourceForMention(name, uri)
        │     └─ 替换为 <resource server="filesystem" uri="file://..." mimeType="...">…</resource>
        │
  Agent 触发模型 ───► 模型产出 tool_call(name="mcp__filesystem__read_file", args={path})
        │
        │   ToolRegistry.executeTool(name, args)
        │     ├─ 命中 mcp__ 前缀 → 走 mcpTools 表，找 invoker
        │     ├─ BrowserGuard.check()（如果工具涉及浏览器）
        │     ├─ AuditLog.allowByMention / error 记录（脱敏 token / key / Authorization / Bearer）
        │     ├─ invoker.apply(args) → McpClient.callToolOutput(tool, args)
        │     │     └─ JsonRpcClient.request("tools/call", params, 60s)
        │     └─ McpCallToolResult → toToolOutput()
        │           ├─ text  → 直接拼接
        │           ├─ image → ImageProcessor 处理 → 附到下一轮 user message 的 image_url
        │           └─ isError → 文本前缀 "MCP 工具返回错误"
        │
  server 主动推 notifications/tools/list_changed
        │
        │   NotificationRouter 在 daemon executor 上跑 handler
        │     ├─ 重新 buildToolList + replaceTools（原子替换）
        │     └─ server.tools(newList)
        │
  Ctrl+C / 退出 ────► Runtime shutdown hook → McpServerManager.close()
        │   └─ 每个 server:  unregisterTools() + client.close()
        │         ├─ stdio: stdin EOF → waitFor(1s) → destroy() → destroyForcibly()
        │         └─ http : DELETE Mcp-Session-Id (5s 超时，best-effort)
```

## 4. 分层职责

### 4.1 Transport（`com.paicli.mcp.transport`）

- **接口** `McpTransport`：屏蔽底层 IO，统一语义 `send(JsonNode)` / `onReceive(Consumer<JsonNode>)` / `close()`。
  还暴露 `stderrLines()` / `processId()` / `transportName()` 给 `/mcp logs <name>` 与状态栏使用。
- **StdioTransport**：用 `ProcessBuilder` 拉起子进程，启动两个 daemon 线程分别读 stdout / stderr。
  - stdout reader 按 newline 解析 JSON-RPC，空行跳过，EOF 时静默退出。
  - stderr reader 写进 200 行的 ring buffer，避免 OS pipe buffer 满 → 子进程阻塞 → 死锁。
  - 发送端走 `BufferedWriter + flush()`，主线程同步写。
  - 关闭顺序：关 stdin（让 server 读到 EOF 自然退出）→ 等 1s → `destroy()` → 等 2s → `destroyForcibly()`。
- **StreamableHttpTransport**：单 endpoint POST，支持两种响应：
  - `Content-Type: application/json` → 一次返回单个 JSON-RPC 响应。
  - `Content-Type: text/event-stream` → 按 `data:` 行解析，可能包含多条消息（典型 SSE batch）。
  - 把响应头 `Mcp-Session-Id` 缓存下来，后续请求带上；关闭时发 `DELETE /<url>` 释放 server 端 session（5s 超时）。
  - server 返回 202 + 空 body（典型 notification-only 路径）会被 swallow，避免 Jackson 抛 `MismatchedInputException`。

### 4.2 JSON-RPC（`com.paicli.mcp.jsonrpc`）

- `JsonRpcClient.request(method, params, timeout)`：
  - ID 由 `AtomicLong` 自增（仅 long，不支持 string id 以简化）。
  - 注册到 `ConcurrentHashMap<Long, CompletableFuture<JsonNode>>`。
  - `ScheduledExecutorService` 守护线程按 `timeout` 秒超时清理 future。
  - `transport.send(message)` 之后 `future.get(timeout + 1)` 阻塞拿结果。
  - 收到响应后，匹配 id、取出 future；error 字段非空则包成 `JsonRpcException(code, message)` 让上层处理。
- 通知（无 id 的消息）走单独的 `Consumer<JsonNode>` listener 列表，避免与请求 future 冲突。

### 4.3 McpClient（单 server 门面）

- 构造时拿一个 `McpTransport`，内部包 `JsonRpcClient`。
- `initialize()`：发 `initialize`（默认 60s 超时，可用 `paicli.mcp.initialize.timeout.seconds` / `PAICLI_MCP_INITIALIZE_TIMEOUT_SECONDS` 调）
  → 把返回的 `capabilities` 缓存到 `serverCapabilities` → 发 `notifications/initialized`。
- `listTools()`：调 `tools/list`（30s），对每个 tool 的 `inputSchema` 走 `McpSchemaSanitizer.sanitize()`，
  然后用 `McpToolDescriptor.namespaced(serverName, name)` 算 `mcp__{server}__{tool}`。
- `callTool(name, args)`：用 `McpCallToolRequest.toJson` 组包 → `tools/call`（60s）→ 反序列化为 `McpCallToolResult`。
- `callToolOutput(...)` 返回 `ToolOutput`，统一携带 text + imageParts。
- `listResources()` / `readResource(uri)` 仅在 server 声明 `resources` capability 时调用。
- `listPrompts()` 调 `prompts/list`；`method not found`（-32601）静默吞掉，返回空列表。
- `close()`：**不再**发 shutdown notification（server 卡死时会拖慢 PaiCLI 退出 60s），关闭语义交给 transport 层。
- 还提供 `formatResources` / `formatResourceContents` 两个静态方法，给 mention expander / 虚拟工具拼字符串。

### 4.4 McpServerManager（多 server 调度 + ToolRegistry 桥）

- `loadConfiguredServers()`：清空 + 用 `McpConfigLoader.load()` 重新生成 `McpServer` 实例。
  注意 `load()` 不做 `${VAR}` 展开，单 server 的展开推迟到 `prepare(config)`，
  这样**单个 server 缺环境变量不会阻塞其他 server**（见第 6 节）。
- `startAll()`：三套重载。
  - 无参：阻塞等待所有 server 启动完成（测试 / 内部调用）。
  - 带 `PrintStream progressOut`：每 5s 打印一次 STARTING 中 server 的进度（生产代码路径不走这里）。
  - 带 `maxWait: Duration`：超过时间后保留未完成 server 为 `STARTING` 并后台继续初始化（CLI 启动路径用这个）。
- `start(server)` 单 server 流程：
  - `createTransport(config)`：command 走 stdio，url 走 HTTP。
  - `configLoader.prepare(config)`：展开 `${VAR}` 并校验 command / url 二选一。
  - `client.initialize()` + `registerNotificationHandlers(server, client)` 注册 tools_changed / resources_changed。
  - `buildToolList(server, client)`：若 server 声明 `resources`，**额外**注入两个虚拟工具 `mcp__{server}__list_resources` / `mcp__{server}__read_resource`。
  - `replaceTools(server, client, tools)` → `ToolRegistry.replaceMcpToolOutputsForServer(...)` 原子替换。
- `close()`：每个 server 先 `unregisterTools()`（从 `ToolRegistry` 移除 `mcp__{server}__*`），再 `client.close()`。

### 4.5 NotificationRouter（防自死锁）

- server 推 `notifications/tools/list_changed` 时，handler 内部要再发 `tools/list` 拉新工具表。
  如果在 stdout reader 线程上同步跑 handler，handler 阻塞等响应，stdout reader 也阻塞，整个进程卡死。
- 解法：handler 全部丢进单线程 `daemon executor` 异步执行。
  失败只记日志，不影响 transport。
- 当前注册的三种通知：
  - `notifications/tools/list_changed` → 重新 `buildToolList` + `replaceTools`。
  - `notifications/resources/list_changed` → 标整个 server 的资源缓存为 stale，下次访问时重拉。
  - `notifications/resources/updated` → 标具体 URI stale。

### 4.6 resources / mention

- `McpResourceCache`：双层 staleness（server 整体 + 单 URI）。
  `markResourceFresh` 在成功 `readResource` 后调用清掉 stale 标记。
- `McpResourceTool`：把 `list_resources` / `read_resource` 实现成两个虚拟工具，跟普通 MCP 工具走一样的注册路径（享受 HITL + AuditLog）。
- `AtMentionParser`：正则 `@([a-zA-Z][\w-]*):([a-z]+)://([^\s@]+)`；支持跳过引号内的逻辑（`@` 在 "..." 或 '...' 里不算 mention）。
- `AtMentionExpander`：在 Agent 真正看到输入前调用 `expand(userInput)`，从后往前替换，
  把 `token.raw()` 替换成 `<resource server="..." uri="..." mimeType="...">...</resource>` 块，
  失败则保留原文 + 追加 `<resource_error>` 块；单 resource 超 200k 字符会被截断并标注。
- `AtMentionCompleter`：JLine `Completer`，在 LineReader 输入 `@` 时弹出候选（来自 `McpResourceCache.all()`）。

### 4.7 与 ToolRegistry 的桥（`com.paicli.tool.ToolRegistry`）

- `mcpTools: Map<String, McpRegisteredTool>` 与 `tools: Map<String, Tool>` 同步维护。
- 注册 / 替换入口：
  - `registerMcpTool(descriptor, invoker)` / `registerMcpToolOutput(descriptor, invoker)`
  - `unregisterMcpTool(namespacedName)`
  - `replaceMcpToolsForServer(serverName, newTools, invokerFactory)`
  - `replaceMcpToolOutputsForServer(serverName, newTools, invokerFactory)` — McpServerManager 实际用这个，支持 `ToolOutput`（携带 imageParts）。
- 执行路径 `executeTool(name, args)`：检测到 `name.startsWith("mcp__")` → 走 `mcpTool.invoker().apply(args)`，绕过老的 `Map<String,String>` 入口。
- 审计：`shouldAudit(name)` 把 `mcp__*` 一律视为 audit 工具，写入 `AuditLog`。
- LLM 看到的工具描述被拼成 `<原始描述> (MCP server: <name>, tool: <tool>)`，让模型能区分同名工具。
- 内置 `web_search` / `web_fetch` 在模型为 `step-3.7-flash*` 且 `step_search` MCP 已就绪时会**优先**转调到 `mcp__step_search__web_search` / `mcp__step_search__web_fetch`，未就绪 / 失败回退到原 `SearchProvider` / `WebFetcher`。

## 5. 协议要点（实现侧）

| 项 | PaiCLI 实现 |
|---|---|
| 协议版本 | `protocolVersion = "2025-03-26"` |
| JSON-RPC 版本 | 2.0 |
| 请求 ID | `AtomicLong` 自增 long，**不**支持 string id |
| 超时 | `initialize` 60s / `tools/list` 30s / `resources/list` 30s / `prompts/list` 30s / `tools/call` 60s（可改环境变量） |
| 错误码 | 直接包 JSON-RPC 的 `-32601` method_not_found / `-32603` internal_error 等，listPrompts 显式吞掉 `-32601` |
| schema 清洗 | 删除 `$schema` / `$id` / `$ref`；`anyOf` / `oneOf` 降级为 `description` 注释；`description > 1000` 字符截断 |
| tools/call 结果 | text → 直接拼接（多 item 用 `\n\n`）；image → `ImageProcessor.fromBase64` → 下轮 user 消息附 image_url；其他 type → fallback 文案 |
| isError 透传 | true 时返回 `"MCP 工具返回错误: <text>"` 文本，前缀供 LLM 识别 |
| 资源缓存失效 | list_changed → 整 server stale；updated → 单 URI stale |
| 通知自洽 | handler 全部异步到 `NotificationRouter` 的单线程 daemon executor |

## 6. 配置文件

### 6.1 位置与优先级

1. 用户级 `~/.paicli/mcp.json`
2. 项目级 `<project>/.paicli/mcp.json`（**按 server 名覆盖**用户级同名条目）
3. 内置：`STEP_API_KEY` 存在且未显式配置 `step_search` 时，自动注入
   `{ url: "https://api.stepfun.com/step_plan/v1/mcp/web_search/mcp", headers: { Authorization: "Bearer ${STEP_API_KEY}" } }`

启动期若 `~/.paicli/mcp.json` 不存在，会自动创建一份默认配置（`Main.ensureDefaultMcpConfig`），
仅启用 `chrome-devtools`（`npx -y chrome-devtools-mcp@latest --isolated=true`）。

### 6.2 文件格式（与 Claude Code `claude_desktop_config.json` 兼容）

```json
{
  "mcpServers": {
    "filesystem": {
      "command": "npx",
      "args": ["-y", "@modelcontextprotocol/server-filesystem", "${PROJECT_DIR}"],
      "env": {"LOG_LEVEL": "info"}
    },
    "step_search": {
      "url": "https://api.stepfun.com/step_plan/v1/mcp/web_search/mcp",
      "headers": {"Authorization": "Bearer ${STEP_API_KEY}"}
    },
    "remote": {
      "url": "https://mcp.example.com/sse",
      "headers": {"X-Tenant": "${TENANT_ID}"},
      "disabled": false
    }
  }
}
```

- `command` 与 `url` 二选一；都填 / 都不填 `prepare()` 会抛 `IllegalArgumentException`，单 server 转 ERROR 状态不影响其他 server。
- `disabled: true` 直接进入 `DISABLED` 状态，跳过启动。

### 6.3 `${VAR}` 解析顺序

`McpConfigLoader.readConfiguredValue` 优先级：

1. `System.getenv(name)`
2. `System.getProperty(name)`
3. `<project>/.env`（项目根）
4. `~/.env`（用户家目录）

只支持 `${NAME}`（`[A-Za-z_][A-Za-z0-9_]*`）和两个内置 `${PROJECT_DIR}` / `${HOME}`。
未解析到会抛 `IllegalArgumentException`，单 server 转 ERROR。

### 6.4 启动期关键超时

| 变量 | 系统属性 | 默认 | 含义 |
|---|---|---|---|
| `PAICLI_MCP_STARTUP_WAIT_SECONDS` | `paicli.mcp.startup.wait.seconds` | 8 | CLI 首屏最多等这么久，超时未启动的 server 标 STARTING 并后台继续 |
| `PAICLI_MCP_INITIALIZE_TIMEOUT_SECONDS` | `paicli.mcp.initialize.timeout.seconds` | 60 | 单 server initialize 单步超时（npx 冷启动可能需要） |

## 7. CLI 命令

```text
/mcp                              列出所有 server 状态、tool 数、uptime、stderr 摘要
/mcp restart <name>               重启指定 server（重置 client + 重新 tools/list）
/mcp logs <name>                  打印 server 的最近 200 行 stderr（stdio 限定）
/mcp disable <name>               标记 disabled，下次重启生效；立即 unregisterTools
/mcp enable <name>                反之
/mcp resources <name>             列出 server 的 resources（server 必须声明 resources capability）
/mcp prompts <name>               列出 server 的 prompts（仅展示名 / 标题 / 描述，不执行）
```

所有命令在 `CliCommandParser` 注册；缺失的 server 会回 `未找到 ...` 文案。

## 8. 工具命名与 @ 引用

### 8.1 命名空间

工具名固定格式 `mcp__{server}__{tool}`，由 `McpToolDescriptor.namespaced(serverName, toolName)` 生成。
同 server 内 tool 重名会让 `validateNoDuplicateTools` 抛错；跨 server 同名不冲突。

### 8.2 `@-mention`

- 语法：`@<serverName>:<scheme>://<path-or-id>`
- 例子：`@filesystem:file:///README.md`、`@docs:https://docs.example.com/api`
- 实现位置：`com.paicli.mcp.mention.AtMentionParser`（解析）/ `AtMentionExpander`（展开）/ `AtMentionCompleter`（补全）
- 触发时机：用户提交输入 → `AtMentionExpander.expand` → 进入 Agent 前替换为 `<resource>` XML 块
- 失败处理：保留原文 + 追加 `<resource_error>` 块，LLM 仍能看到原 mention

### 8.3 长上下文模式

Phase 12 起，在长上下文模式下，`McpServerManager.resourceIndexForPrompt()` 会把所有 server 的 resource
URI / 描述注入 system prompt 的 `project_context` 段（最多 20 条），便于模型"知道有什么 resource 可用"。
不会自动注入 resource 正文，避免噪音。

## 9. 启动时序（CLI）

```text
Main.main
 ├─ 构造 HitlToolRegistry、AuditLog
 ├─ 构造 McpServerManager(hitlToolRegistry, Path.of("."))
 ├─ 构造 InlineRenderer、LineReader（PaiCliCompleter 注入 AtMentionCompleter）
 ├─ renderer.start() → 显示首屏
 ├─ ensureDefaultMcpConfig(userHome)            // 缺文件? 写默认 chrome-devtools
 ├─ mcpServerManager.loadConfiguredServers()     // 读 JSON + step_search 自动注入
 ├─ mcpServerManager.startAll(ui, 8s)             // 限 8s，未完成后台继续
 ├─ Runtime.addShutdownHook("paicli-mcp-shutdown")
 ├─ AtMentionExpander、LocalPathMentionExpander 准备
 └─ Agent 启动 → 提交任务前 expander 先跑一轮
```

## 10. 安全 / HITL / 审计

- **HITL**：`McpServerManager` 拿到的是 `HitlToolRegistry`（不是裸 `ToolRegistry`），
  所有 `mcp__*` 工具自动走 `ApprovalPolicy` + `BrowserGuard` 拦截链。
- **微信 iLink 通道**：无人工面板，必须命中 `mcp__*` 白名单才能调，否则默认拒绝。
- **审计**：`AuditLog` 把 `mcp__*` 与内置 `write_file` / `execute_command` 等一视同仁，
  参数里 `token` / `key` / `password` / `Authorization` / `Bearer` 会被脱敏成 `<redacted>`。
- **路径 / 网络**：MCP 工具本身不做额外限制；命令 / 网络约束仍由 `PathGuard` / `NetworkPolicy` 兜底。
  这意味着 filesystem MCP server 仍要靠 server 自己 + OS 权限来限制访问范围。

## 11. 测试

PaiCLI 给 MCP 模块写了 11 个测试类，全部基于 JUnit 5 + 已有的 `mockwebserver` 依赖（无需新增 Maven 依赖）。

### 11.1 测试清单

| 测试 | 覆盖点 | 文件 |
|---|---|---|
| `McpClientTest` | initialize / tools/list / tools/call / resources/list / resources/read / prompts/list / schema 清洗 / 超时 / close | `src/test/java/com/paicli/mcp/McpClientTest.java` |
| `McpServerManagerTest` | 多 server 启动 / 单 server 失败隔离 / bounded wait / restart / 找不到 server 友好提示 | `src/test/java/com/paicli/mcp/McpServerManagerTest.java` |
| `McpToolRegistrationTest` | `ToolRegistry.registerMcpTool` / `unregisterMcpTool` / `replaceMcpToolsForServer` / 异常不崩 / image output | `src/test/java/com/paicli/mcp/McpToolRegistrationTest.java` |
| `McpConfigLoaderTest` | 用户级 vs 项目级覆盖 / `${VAR}` 展开顺序 / STEP_API_KEY 自动注入 / 缺变量抛错 | `src/test/java/com/paicli/mcp/config/McpConfigLoaderTest.java` |
| `McpCallToolResultTest` | `McpCallToolResult.toToolOutput`（text / image / isError） | `src/test/java/com/paicli/mcp/protocol/McpCallToolResultTest.java` |
| `McpSchemaSanitizerTest` | 删 `$ref` / 降级 anyOf / 截断长 description | `src/test/java/com/paicli/mcp/protocol/McpSchemaSanitizerTest.java` |
| `McpResourceCacheTest` | server / URI 粒度 staleness / `markResourceFresh` | `src/test/java/com/paicli/mcp/resources/McpResourceCacheTest.java` |
| `StdioTransportTest` | 用 `sh -c "while read line; do echo $line; done"` 做最简 echo server | `src/test/java/com/paicli/mcp/transport/StdioTransportTest.java`（Windows 上 `@DisabledOnOs(WINDOWS)`） |
| `AtMentionParserTest` | 正则 + 引号跳过 | `src/test/java/com/paicli/mcp/mention/AtMentionParserTest.java` |
| `AtMentionExpanderTest` | 替换 / 失败 / 200k 截断 | `src/test/java/com/paicli/mcp/mention/AtMentionExpanderTest.java` |
| `AtMentionCompleterTest` | JLine `Completer` 候选生成 | `src/test/java/com/paicli/mcp/mention/AtMentionCompleterTest.java` |

### 11.2 推荐测试命令

> 按 `AGENTS.md`，不要主动跑构建 / 测试；下面命令是给你手动验收时直接复制粘贴。

```bash
# 单类 - 客户端门面
mvn test -Dtest=McpClientTest -DskipTests=false

# 单类 - 多 server 调度 + MockWebServer HTTP 场景
mvn test -Dtest=McpServerManagerTest -DskipTests=false

# 单类 - ToolRegistry MCP 桥
mvn test -Dtest=McpToolRegistrationTest -DskipTests=false

# 单类 - 配置加载
mvn test -Dtest=McpConfigLoaderTest -DskipTests=false

# 单类 - schema 清洗
mvn test -Dtest=McpSchemaSanitizerTest -DskipTests=false

# 单类 - mention 解析 / 展开 / 补全
mvn test -Dtest=AtMentionParserTest,AtMentionExpanderTest,AtMentionCompleterTest -DskipTests=false

# 全部 MCP 测试
mvn test "-Dtest=com.paicli.mcp.*Test" -DskipTests=false

# 全部常规回归（quick profile 已含 MCP 路径）
mvn test -Pquick
```

### 11.3 端到端 Mock：手写一个 stdio echo server

不需要任何外部 npm 包，验证 transport 闭环最快的方式：

```bash
# shell 脚本 echo_server.sh（任意可执行位置）
#!/usr/bin/env bash
while IFS= read -r line; do
  echo "$line"
done
```

在 `~/.paicli/mcp.json` 配：

```json
{
  "mcpServers": {
    "echo": {
      "command": "/absolute/path/to/echo_server.sh"
    }
  }
}
```

启动 CLI，任何 `mcp__echo__*` 工具被调用都会原样回显（但 echo server 没声明 `tools/list`，所以一个工具都不会注册——这正好能用来验证 "不健康 server 不会污染 ToolRegistry"）。

更实用的做法：直接装一个真 stdio MCP server：

```bash
# filesystem（文件操作）
npx -y @modelcontextprotocol/server-filesystem /tmp

# fetch
npx -y mcp-server-fetch

# git
npx -y mcp-server-git --repository /path/to/repo
```

把对应 command 写进 `mcp.json`，重启 CLI，用 `/mcp` 看状态，再让 Agent 调用 `mcp__filesystem__read_file` 等工具验证。

### 11.4 端到端 Mock：手写一个 Streamable HTTP server（Python）

PaiCLI 的 `McpServerManagerTest` 用 `okhttp3.mockwebserver.MockWebServer`，写测试时直接 `webServer.enqueue(new MockResponse()...)`。
手工验证可以用 Python 起一个真实 HTTP server：

```python
# mock_mcp_server.py
import json, sys, http.server, socketserver, threading

class Handler(http.server.BaseHTTPRequestHandler):
    def do_POST(self):
        ln = int(self.headers.get("Content-Length", "0"))
        msg = json.loads(self.rfile.read(ln) or b"{}")
        method = msg.get("method", "")
        rid = msg.get("id")
        if method == "initialize":
            resp = {"jsonrpc": "2.0", "id": rid, "result": {
                "protocolVersion": "2025-03-26",
                "capabilities": {"resources": {"listChanged": True}},
                "serverInfo": {"name": "mock", "version": "0.0.1"}
            }}
        elif method == "tools/list":
            resp = {"jsonrpc": "2.0", "id": rid, "result": {"tools": [
                {"name": "echo", "description": "echo back",
                 "inputSchema": {"type": "object",
                                  "properties": {"text": {"type": "string"}}}},
            ]}}
        elif method == "tools/call":
            resp = {"jsonrpc": "2.0", "id": rid, "result": {"content": [
                {"type": "text", "text": "echoed: " + json.dumps(msg.get("params", {}))}
            ], "isError": False}}
        elif method == "resources/list":
            resp = {"jsonrpc": "2.0", "id": rid, "result": {"resources": [
                {"uri": "file://hello.txt", "name": "hello.txt",
                 "description": "demo resource", "mimeType": "text/plain"}
            ]}}
        elif method == "resources/read":
            resp = {"jsonrpc": "2.0", "id": rid, "result": {"contents": [
                {"uri": "file://hello.txt", "mimeType": "text/plain", "text": "hi from mock"}
            ]}}
        else:
            self.send_response(202); self.end_headers(); return
        body = json.dumps(resp).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Mcp-Session-Id", "mock-session")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)
    def log_message(self, *a): pass

with socketserver.ThreadingTCPServer(("127.0.0.1", 8765), Handler) as httpd:
    httpd.serve_forever()
```

配置：

```json
{ "mcpServers": { "mock": { "url": "http://127.0.0.1:8765/mcp" } } }
```

启动 CLI → `/mcp` 应看到 `mock` READY 1 tool → 让 Agent 调 `mcp__mock__echo`。

## 12. 调试与故障排查

| 现象 | 检查项 |
|---|---|
| 启动后 `/mcp` 全是 STARTING / ERROR | 1. `~/.paicli/mcp.json` 语法（`mvn test -Dtest=McpConfigLoaderTest`）；2. 单 server 缺 `${VAR}` 会在 8s 超时后报 ERROR，看 `/mcp logs <name>`；3. 调 `PAICLI_MCP_INITIALIZE_TIMEOUT_SECONDS=90` 解决 npx 冷启动 |
| `mcp__xxx` 工具调不到 | `/mcp` 看 READY；`mcpDescription` 会在 system prompt 里拼 `(MCP server: xxx, tool: yyy)` 让模型识别；先让 Agent 执行 `/mcp` 查 list |
| @ 引用没生效 | 确认 mention 是非引号包裹的 `@server:proto://path`；检查正则 `^[a-zA-Z][\w-]*$` 限定 server 名，scheme 必须是 `https / file / 自定义` 等 |
| step_search 没注入 | 检查 `${STEP_API_KEY}` 是否在 `~/.env` / 项目 `.env` / 系统环境里；用户级 `mcp.json` 显式配了 `step_search` 时不会自动覆盖 |
| 改了 mcp.json 但 CLI 没生效 | 必须重启进程；`loadConfiguredServers` 只在启动期执行 |
| `mcp__chrome-devtools__*` 报错 | `--isolated=true` 默认每次新临时 user-data-dir；Chrome 144+ 想复用登录态需打开 `chrome://inspect/#remote-debugging` 并勾上 `Allow remote debugging for this browser instance`，或把 args 改成 `--autoConnect` |
| 进程退出卡住 | transport 的 close 是 best-effort；如果 server 把 stdin 当成响应 socket 反向读，stdio destroy 会失败；最多 3s 内强制 destroyForcibly |

## 13. 相关文档与代码索引

- 协议设计任务书：`docs/05-phases/10-24-platform/phase-10-mcp-core.md`、`docs/05-phases/10-24-platform/phase-11-mcp-advanced.md`
- 浏览器 MCP 接入：`docs/05-phases/10-24-platform/phase-13-chrome-devtools-mcp.md`、`docs/05-phases/10-24-platform/phase-14-cdp-session-reuse.md`
- 仓库级约束：`AGENTS.md`（修改 MCP 时联动 `mcp/` + `ToolRegistry` + HITL + AuditLog + `.env.example` + 文档）
- 关键代码锚点：
  - `src/main/java/com/paicli/mcp/McpServerManager.java`（多 server 调度主入口）
  - `src/main/java/com/paicli/mcp/McpClient.java`（单 server RPC 门面）
  - `src/main/java/com/paicli/tool/ToolRegistry.java`（`mcpTools` 字段 + `replaceMcpToolOutputsForServer`）
  - `src/main/java/com/paicli/cli/Main.java`（`ensureDefaultMcpConfig` + `mcpStartupWait` + shutdown hook）
  - `src/main/java/com/paicli/mcp/mention/AtMentionExpander.java`（@-mention 展开逻辑）
