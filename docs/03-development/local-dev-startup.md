# PaiCLI 本地开发启动指南

本文档说明如何在本地启动 PaiCLI 项目的**后端服务**与**前端静态页面**，适用于 Windows / macOS / Linux。

---

## 1. 项目结构概览

PaiCLI 不是典型的 React + Spring Boot 全栈 Web 应用，而是 **Java Agent CLI 产品** + 若干配套模块：

| 模块 | 路径 | 类型 | 默认端口 | 说明 |
|------|------|------|----------|------|
| **PaiCLI 主程序（CLI）** | 根目录 `pom.xml` | Java 17 + Maven | — | 交互式终端 Agent，默认启动方式 |
| **Runtime API** | `src/main/java/com/paicli/runtime/api/` | 内嵌 HTTP/SSE | `8080` | 无头 HTTP 接口，供外部系统调用 Agent |
| **Demo 后端** | `demo/` | Spring Boot 3.2 | `8080` | 示例 REST API，供 Agent 工具测试 |
| **产品官网** | `docs/website/` | 静态 HTML/CSS/JS | 任选 | 产品介绍页，无需构建 |
| **Landing 页** | `landing/` | 静态 HTML | 任选 | 简洁落地页 |
| **演示 PPT** | `ppt/` | 静态 HTML | 任选 | 幻灯片演示页 |

> **注意**：Runtime API 与 Demo 后端默认都占用 `8080`，不能同时启动。下文会说明如何改端口。

---

## 2. 环境准备

### 2.1 必需

| 依赖 | 版本要求 | 用途 |
|------|----------|------|
| **JDK** | 17+ | 编译与运行 Java |
| **Maven** | 3.6+ | 构建项目 |
| **LLM API Key** | 至少一个 | 调用大模型（见 `.env.example`） |

支持的 API Key（任选其一写入 `.env`）：

- `GLM_API_KEY`
- `DEEPSEEK_API_KEY`
- `STEP_API_KEY`
- `KIMI_API_KEY` / `MOONSHOT_API_KEY`
- `FREELLMAPI_API_KEY`
- `XFYUN_MAAS_API_KEY`

### 2.2 推荐（可选）

| 依赖 | 用途 |
|------|------|
| **ripgrep** (`rg`) | `grep_code` 工具优先使用，未安装时自动回退 Java 扫描 |
| **Node.js + npx** | Chrome DevTools MCP 首次启动会拉取 `chrome-devtools-mcp` |
| **Ollama** | RAG 向量索引（`/index`、`/search`），默认模型 `nomic-embed-text:latest` |
| **Google Chrome** | 浏览器 MCP、SPA 页面抓取 |

### 2.3 首次配置

在项目根目录执行：

```powershell
# Windows PowerShell
Copy-Item .env.example .env
# 编辑 .env，填入至少一个 API Key
```

```bash
# macOS / Linux
cp .env.example .env
# 编辑 .env，填入至少一个 API Key
```

---

## 3. 后端启动

### 3.1 PaiCLI 主程序（交互式 CLI）

这是项目的**默认启动方式**，进入终端 TUI 与 Agent 对话。

**步骤 1：编译**

```powershell
# 在项目根目录
mvn clean package
```

默认跳过测试，优先产出可运行 jar。需要回归测试时：

```powershell
mvn test -Pquick
```

**步骤 2：启动**

```powershell
java -jar target/paicli-1.0-SNAPSHOT.jar
```

启动成功后出现 π 主题 Banner 和 `* ` 输入提示符，可直接输入任务或斜杠命令（如 `/plan`、`/model`、`/mcp`）。

**Windows 上 `java` 不在 PATH 时**

如果 `java -version` 报"找不到 java"，但 `mvn clean package` 能跑通，说明 JDK 已装只是没加到 PATH。先查 JDK 路径：

```powershell
where javac
# 或：mvn -version
# 输出里 "runtime: ..." 那行就是 JDK 根目录
```

拿到 JDK 路径后，先 `cd` 到项目根让 jar 能读到 `.env`，再调 `java.exe`：

```powershell
cd /d D:\2025Ai\26-05-23\paicli-main && "C:\Users\admin\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.10.7-hotspot\bin\java.exe" -jar target/paicli-1.0-SNAPSHOT.jar
```

> 把 `C:\Users\admin\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.10.7-hotspot` 替换为你自己机器的 JDK 根目录。

**永久解决**：把 JDK 的 `bin` 加到 PATH，之后直接 `java -jar ...` 即可：

```powershell
# 当前会话生效
set PATH=%PATH%;C:\Users\admin\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.10.7-hotspot\bin

# 永久生效（新开窗口才生效）
setx PATH "%PATH%;C:\Users\admin\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.10.7-hotspot\bin"
```

**替代启动（开发调试）**

```powershell
mvn clean compile exec:java -Dexec.mainClass="com.paicli.cli.Main"
```

**常用环境变量**

| 变量 | 说明 |
|------|------|
| `PAICLI_RENDERER=inline` | 默认 inline 流式 TUI（Claude Code 风格） |
| `PAICLI_RENDERER=lanterna` | 全屏三栏 TUI |
| `PAICLI_RENDERER=plain` | 纯文本输出，无状态栏 |
| `PAICLI_LOG_LEVEL=DEBUG` | 调试日志级别 |

---

### 3.2 Runtime API（HTTP 后端）

适合无头调用、外部系统集成、自动化脚本对接 Agent。

**步骤 1：编译**（若尚未执行 `mvn clean package`）

**步骤 2：配置 API Key 并启动**

```powershell
# Windows PowerShell
$env:PAICLI_RUNTIME_API_KEY = "your_local_api_key"
java -jar target/paicli-1.0-SNAPSHOT.jar serve --http --port 8080
```

```bash
# macOS / Linux
export PAICLI_RUNTIME_API_KEY=your_local_api_key
java -jar target/paicli-1.0-SNAPSHOT.jar serve --http --port 8080
```

启动成功输出：

```text
✅ PaiCLI Runtime API 已启动: http://127.0.0.1:8080
   认证: Authorization: Bearer <PAICLI_RUNTIME_API_KEY>
```

**安全约束**

- 仅监听 `127.0.0.1`（本机）
- 必须配置 `PAICLI_RUNTIME_API_KEY` 或 `-Dpaicli.runtime.api.key=xxx`

**主要端点**

| 方法 | 路径 | 说明 |
|------|------|------|
| `POST` | `/v1/threads` | 创建 thread |
| `POST` | `/v1/threads/{id}/turns` | 提交一轮 Agent 输入（异步） |
| `GET` | `/v1/threads/{id}/events` | SSE 格式回放事件 |

**请求认证头（二选一）**

```http
Authorization: Bearer your_local_api_key
```

或

```http
X-PaiCLI-API-Key: your_local_api_key
```

**快速验证（PowerShell）**

```powershell
$headers = @{ Authorization = "Bearer your_local_api_key"; "Content-Type" = "application/json" }
Invoke-RestMethod -Uri "http://127.0.0.1:8080/v1/threads" -Method POST -Headers $headers -Body "{}"
```

详细说明见 [`docs/05-phases/10-24-platform/phase-20-runtime-api.md`](05-phases/10-24-platform/phase-20-runtime-api.md)。

---

### 3.3 Demo Spring Boot 后端

`demo/` 是一个独立的 Spring Boot 示例项目，提供简单 REST 接口，可用于 Agent 的 `execute_command` / 代码理解测试。

**步骤 1：进入 demo 目录并编译**

```powershell
cd demo
mvn clean package
```

**步骤 2：启动（默认端口 8080）**

```powershell
mvn spring-boot:run
```

或运行打包后的 jar：

```powershell
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

**步骤 3：验证接口**

```powershell
# 若与 Runtime API 端口冲突，先改 demo 端口（见下文）
Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/hello"
# 期望返回: Hello, Spring Boot!

Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/hello2ge"
# 期望返回: Hello, 二哥!
```

**修改 Demo 端口（避免与 Runtime API 冲突）**

编辑 `demo/src/main/resources/application.properties`：

```properties
server.port=8081
```

然后重新启动 Demo，访问 `http://127.0.0.1:8081/api/hello`。

---

## 4. 前端启动

项目前端均为**纯静态页面**，无 `package.json`、无 npm 构建步骤。任选一种本地静态服务器即可。

### 4.1 产品官网（推荐）

路径：`docs/website/`

**方式 A：Python 内置 HTTP 服务**

```powershell
# 在项目根目录
cd docs/website
python -m http.server 3000
```

浏览器打开：<http://127.0.0.1:3000>

**方式 B：直接用浏览器打开**

双击 `docs/website/index.html` 也可预览，但部分相对路径资源在 `file://` 协议下可能受限，建议用 HTTP 服务。

---

### 4.2 Landing 落地页

路径：`landing/index.html`

```powershell
cd landing
python -m http.server 3001
```

浏览器打开：<http://127.0.0.1:3001>

---

### 4.3 演示 PPT

路径：`ppt/index.html`

```powershell
cd ppt
python -m http.server 3002
```

浏览器打开：<http://127.0.0.1:3002>  
操作：`←` `→` 翻页，`ESC` 打开索引，`B` 切换动效模式。

---

### 4.4 其他静态服务方式

若未安装 Python，可使用 Node.js：

```powershell
npx --yes serve docs/website -p 3000
```

或使用 VS Code / Cursor 的 **Live Preview** 插件打开对应 HTML 文件。

---

## 5. 典型联调场景

### 场景 A：CLI 日常开发（最常用）

```powershell
# 终端 1：只需主程序
mvn clean package
java -jar target/paicli-1.0-SNAPSHOT.jar
```

无需启动前端；PaiCLI 本身就是终端 UI。

---

### 场景 B：Runtime API + 自建前端

```powershell
# 终端 1：HTTP 后端
$env:PAICLI_RUNTIME_API_KEY = "dev-key-123"
java -jar target/paicli-1.0-SNAPSHOT.jar serve --http --port 8080

# 终端 2：你的前端（示例：静态页）
cd docs/website
python -m http.server 3000
```

前端通过 `fetch('http://127.0.0.1:8080/v1/threads', ...)` 调用 API，请求头携带 `Authorization: Bearer dev-key-123`。

> 当前仓库未内置对接 Runtime API 的 Web 前端；`docs/website/` 仅为产品介绍页。

---

### 场景 C：Agent 操作 Demo 后端

```powershell
# 终端 1：Demo 后端（改端口避免冲突）
cd demo
# application.properties 中 server.port=8081
mvn spring-boot:run

# 终端 2：PaiCLI CLI
cd ..   # 回到项目根
java -jar target/paicli-1.0-SNAPSHOT.jar
```

在 CLI 中输入例如：

```text
帮我调用 http://127.0.0.1:8081/api/hello 看看返回什么
```

---

### 场景 D：全栈演示（官网 + Runtime API + CLI）

| 终端 | 命令 | 地址 |
|------|------|------|
| 1 | `java -jar ... serve --http --port 8080` | API |
| 2 | `python -m http.server 3000`（在 `docs/website/`） | 官网 |
| 3 | `java -jar ...`（CLI 模式） | 终端 Agent |

---

## 6. 可选依赖服务

### 6.1 Ollama（RAG 向量索引）

使用 `/index`、`/search` 或 Agent 语义检索时需要：

```powershell
# 安装 Ollama 后
ollama pull nomic-embed-text:latest
ollama serve
```

`.env` 默认配置：

```env
EMBEDDING_PROVIDER=ollama
EMBEDDING_MODEL=nomic-embed-text:latest
EMBEDDING_BASE_URL=http://localhost:11434
```

不启动 Ollama 不影响 CLI 基本对话，仅 RAG 相关功能不可用。

---

### 6.2 FreeLLMAPI 本地网关（可选）

若使用 `/model freellmapi`，需本地运行 FreeLLMAPI 网关（默认 `http://localhost:5173/v1`）：

```env
FREELLMAPI_API_KEY=your_key
FREELLMAPI_BASE_URL=http://localhost:5173/v1
FREELLMAPI_MODEL=auto
```

---

### 6.3 Chrome DevTools MCP（浏览器工具）

首次启动 PaiCLI 时，若 `~/.paicli/mcp.json` 不存在会自动创建 chrome-devtools 配置。需要本机已安装 **Node.js** 和 **Chrome**。

查看 MCP 状态：

```text
/mcp
/mcp logs chrome-devtools
```

---

## 7. 端口一览

| 服务 | 默认端口 | 冲突说明 |
|------|----------|----------|
| Runtime API | 8080 | 与 Demo 冲突，二选一或改端口 |
| Demo Spring Boot | 8080 | 建议改为 8081 |
| 产品官网 | 3000（示例） | 自定义 |
| Landing | 3001（示例） | 自定义 |
| PPT | 3002（示例） | 自定义 |
| Ollama | 11434 | — |
| FreeLLMAPI | 5173 | — |

**改 Runtime API 端口：**

```powershell
java -jar target/paicli-1.0-SNAPSHOT.jar serve --http --port 9090
```

---

## 8. 常见问题

### Q1：`未找到可用的 API Key`

检查项目根目录 `.env` 是否配置了至少一个 Key，或设置对应环境变量后重启。

### Q2：`Runtime API 需要配置 PAICLI_RUNTIME_API_KEY`

`serve --http` 模式必须设置：

```powershell
$env:PAICLI_RUNTIME_API_KEY = "your_key"
```

### Q3：8080 端口被占用

- Runtime API 改用 `--port 9090`
- 或 Demo 改 `application.properties` 中的 `server.port`

### Q4：MCP chrome-devtools 启动慢

首次 `npx` 拉包可能需要 20–30 秒。CLI 首屏最多等待 8 秒后会进入交互，后台继续初始化。用 `/mcp` 查看状态。

### Q5：Windows 终端中文乱码

建议使用 Windows Terminal，并确保 UTF-8 编码：

```powershell
chcp 65001
```

### Q6：前端页面样式/脚本加载异常

不要用 `file://` 直接打开多资源页面，请用 `python -m http.server` 或 `npx serve` 启动本地 HTTP 服务。

---

## 9. 验证清单

启动完成后，可按以下项自检：

- [ ] `mvn clean package` 成功，产出 `target/paicli-1.0-SNAPSHOT.jar`
- [ ] CLI 模式：输入任意问题，Agent 正常回复
- [ ] Runtime API：`POST /v1/threads` 返回 200（带正确 Bearer Token）
- [ ] Demo 后端：`GET /api/hello` 返回 `Hello, Spring Boot!`
- [ ] 官网：`http://127.0.0.1:3000` 页面正常渲染
- [ ] （可选）Ollama 运行中，`/index` 可建立代码索引

---

## 10. 相关文档

- [`README.md`](../README.md) — 项目总览与功能说明
- [`AGENTS.md`](../AGENTS.md) — Agent 协作入口与架构快照
- [`.env.example`](../.env.example) — 完整环境变量说明
- [`docs/05-phases/10-24-platform/phase-20-runtime-api.md`](05-phases/10-24-platform/phase-20-runtime-api.md) — Runtime API 详细设计
- [`docs/reference/agents-reference.md`](../reference/agents-reference.md) — 实现细节参考
