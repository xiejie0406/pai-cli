# PaiCLI 开发规范

> 本文档为 PaiCLI 项目的开发规范，供 Claude 及开发者遵守。
> **所有回复、代码注释、文档内容必须使用中文。**

---

## 一、总原则

1. **先理解，再动手**：接到任务后，先阅读相关代码和文档，明确需求后再开发。
2. **需求不明确时主动提问**：不要猜测用户意图，有歧义直接问清楚再开始。
3. **最小改动原则**：只改动任务要求的部分，不做额外"优化"或"顺手重构"。
4. **改动前先读代码**：不要对没读过的代码提出修改建议或直接修改。

---

## 二、项目技术规范

### 2.1 技术栈

| 模块 | 技术 | 说明 |
|------|------|------|
| 主程序 | Java 17 + Maven | 交互式终端 Agent CLI |
| Runtime API | 内嵌 HTTP/SSE（Javalin） | 无头 HTTP 接口，端口 8080 |
| Demo 后端 | Spring Boot 3.2 | 示例 REST API，位于 `demo/` |
| 前端 | 纯静态 HTML/CSS/JS | 无 npm、无构建步骤 |
| 渲染层 | JLine 4 | TUI 终端交互 |
| 向量检索 | Ollama + nomic-embed-text | RAG 语义搜索（可选） |

### 2.2 代码结构

```
src/main/java/com/paicli/
├── agent/     核心 Agent 逻辑（ReAct / Plan / Multi-Agent）
├── cli/       命令行入口与解析
├── llm/       各 LLM 提供商客户端
├── tool/      工具注册与执行
├── mcp/       MCP 协议客户端与服务管理
├── memory/    记忆管理（短期 / 长期 / 压缩）
├── hitl/      人工审批拦截层
├── policy/    路径与命令安全策略
├── render/    TUI 渲染器
├── rag/       代码语义索引与检索
├── prompt/    提示词分层组装
├── plan/      规划器与 DAG 执行
└── snapshot/  Side-Git 快照服务
```

### 2.3 代码修改联动规则

修改某一模块时，必须同步更新以下关联文件：

| 改动类型 | 需同步更新 |
|----------|-----------|
| CLI 命令入口 | `Main.java` + `CliCommandParser.java` + `AGENTS.md` + `README.md` |
| 工具集 | `ToolRegistry.java` + Agent/Planner 提示词模板 + 文档 |
| LLM 提供商 | 对应 `*Client.java` + `LlmClientFactory.java` + `.env.example` + 文档 |
| HITL/策略 | `policy/` + `ToolRegistry` + `HitlToolRegistry` + 提示词 + 文档 |
| MCP | `mcp/` + `ToolRegistry` + `AuditLog` + 提示词 + 文档 |
| 行为变更 | 同步 `AGENTS.md` / `README.md` |

### 2.4 代码风格

- 注释、日志信息、错误提示一律使用**中文**
- 保持代码可读性，不过度抽象
- 并行工具调用走 `executeTools()`，不手写 for-loop
- 不提交 `.env`、真实 API Key、`target/` 产物

---

## 三、测试规范

1. **不编写自动化测试用例**：测试用例覆盖有限且维护成本高，本项目以开发者手动验收为主。
2. **手动测试方式**：改动完成后，由开发者启动程序，打开对应页面或执行对应命令，亲自验证功能是否正常。
3. **验收标准**：功能符合需求描述，无明显错误即可。
4. **例外**：已有的测试文件（`src/test/`）如果涉及改动模块，需确保不破坏现有测试，但不要为新功能新增测试用例。

---

## 四、编译与启动规范

### 4.1 核心约束：不主动编译，不主动启动

- **不要主动执行** `mvn clean package`、`mvn test`、`java -jar` 等命令
- 完成代码改动后，口头告知用户可运行的命令，由用户决定是否执行
- 后端项目由用户在 IDE（IntelliJ IDEA）中自行启动，用户需要查看日志
- 仅当用户**明确要求**「编译」「构建」「跑测试」「启动服务」时才执行对应命令

### 4.2 禁止主动执行的命令

```bash
mvn clean / mvn package / mvn compile / mvn install
mvn test（含 -Pquick、-Pphase16-smoke、-Dtest=... 等）
java -jar target/paicli-1.0-SNAPSHOT.jar
mvn spring-boot:run（Demo 后端）
```

### 4.3 本地启动参考（仅供用户执行）

| 模块 | 启动方式 |
|------|---------|
| PaiCLI 主程序 | IDEA 运行 `Main.java`，或 `java -jar target/paicli-1.0-SNAPSHOT.jar` |
| Demo 后端 | IDEA 运行 `demo/` 模块，或 `mvn spring-boot:run`（在 `demo/` 目录） |
| 前端静态页 | `python -m http.server 3000`（在 `docs/website/` 目录） |
| 编译 jar | `mvn clean package`（默认跳过测试） |

详细说明见 [`docs/local-dev-startup.md`](../local-dev-startup.md)。

---

## 五、不可触碰的边界

- 不提交 `.env` 或任何真实 API Key
- 不提交 `target/` 目录下的构建产物
- `PathGuard` 限制文件访问在项目根内，不要绕过
- 长期记忆只通过 `/save` 或用户明确要求保存，不自动提取
