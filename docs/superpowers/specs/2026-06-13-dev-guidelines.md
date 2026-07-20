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

详细说明见 [`docs/03-development/local-dev-startup.md`](../../03-development/local-dev-startup.md)。

---

## 六、Git 提交规范

### 6.1 自动提交原则

**完成每一个独立任务后，必须立即自动提交，无需询问用户。**

- 每完成一个功能模块、修复、文档更新，直接执行 `git add` + `git commit`
- 不要等待用户确认，不要询问"是否提交"，做完即提交
- 提交是开发流程的一部分，不是可选步骤

### 6.2 提交时机

以下情况必须立即提交（无需等待指示）：

| 完成事项 | 提交时机 |
|----------|---------|
| 新增/修改源代码文件 | 改动完成后立即提交 |
| 新增/修改测试文件 | 测试写完后立即提交 |
| 新增/修改文档/规范 | 文档写完后立即提交 |
| 完成一个计划中的 Task | 该 Task 所有步骤完成后立即提交 |
| 完成整个开发阶段 | 最终汇总提交 |

### 6.3 提交消息规范

使用中文，格式：`<类型>(<范围>): <描述>`

| 类型 | 含义 |
|------|------|
| `feat` | 新功能 |
| `fix` | Bug 修复 |
| `docs` | 文档变更 |
| `refactor` | 重构（不影响功能） |
| `test` | 测试相关 |
| `chore` | 构建/配置/规范等杂项 |

示例：
```
feat(tool): 新增 edit_file str-replace 工具
fix(hitl): 修复 TerminalHitlHandler 重复输入不拒绝的问题
docs(spec): 更新开发规范，补充 Git 提交规则
```

### 6.4 提交命令格式

```bash
git add <具体文件>           # 优先指定文件，避免误提交
git commit -m "类型(范围): 描述"
```

**禁止**：
- `git add -A` 或 `git add .`（可能误提交 `.env`、`target/` 等）
- 使用 `--amend`（除非用户明确要求）
- 跳过 hooks（`--no-verify`）
- 强制推送 main/master

### 6.5 不提交的内容

- `.env` 及任何含真实 API Key 的文件
- `target/` 目录下的构建产物
- 临时文件、IDE 配置文件（`.idea/`、`*.iml` 等）


- 不提交 `.env` 或任何真实 API Key
- 不提交 `target/` 目录下的构建产物
- `PathGuard` 限制文件访问在项目根内，不要绕过
- 长期记忆只通过 `/save` 或用户明确要求保存，不自动提取

---

## 七、文档编写规范

### 7.1 核心原则：够用即止，避免过度设计

**文档是手段，不是目的。** 不要为了"看起来完整"而写文档。

### 7.2 何时写设计文档

| 条件 | 是否写设计文档 |
|------|--------------|
| 改动文件 **≤ 10 个** | ❌ 不写，直接开发 |
| 改动文件 **> 10 个** | ✅ 写设计文档 |
| 用户明确要求写文档 | ✅ 写 |
| 简单 bug 修复 | ❌ 不写 |
| 单一功能新增（文件 ≤ 10） | ❌ 不写 |
| 跨模块重构 / 新增子系统 | ✅ 写 |

### 7.3 禁止写文档的情形

- 单个文件的小改动
- 参数调整、文案修改、样式微调
- 已有代码的小 bug 修复
- 任务本身已经是文档更新（比如改 README）

### 7.4 文档内容要求

必须写时，文档只包含**真正有决策价值的内容**：

- 为什么这样设计（而不是另一种方案）
- 模块间的接口约定
- 不显而易见的约束与注意事项

**不要写**：
- 代码已经能表达的实现细节
- 罗列文件名或类名（读代码就能知道）
- 步骤说明（写计划文档时已覆盖）
- 空泛的"架构概述"

### 7.5 文档位置

| 文档类型 | 位置 |
|----------|------|
| 设计文档（大型功能） | `docs/superpowers/specs/YYYY-MM-DD-<主题>.md` |
| 实现计划 | `docs/superpowers/plans/YYYY-MM-DD-<功能>.md` |
| 用户手册 / 命令说明 | `AGENTS.md` 或 `README.md` |
