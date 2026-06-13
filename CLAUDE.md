# CLAUDE.md

本文件为 Claude Code（claude.ai/code）在此仓库中工作时提供指引。

---

## 开发规范（最高优先级，必须遵守）

**完整规范见 [`docs/superpowers/specs/2026-06-13-dev-guidelines.md`](docs/superpowers/specs/2026-06-13-dev-guidelines.md)**

**语言要求**：所有回复、代码注释、文档内容必须使用**中文**。

**总原则**：先理解需求，再动手开发。需求不明确时主动提问，不要猜测。

**方案讨论规范**：
- 拿到需求后，**一次性**列出所有可选方案（含权衡），同时给出推荐项和理由，**不要逐步追问**。
- 讨论维度要完整：实现思路、改动范围（文件数）、风险点、兼容性、性能影响。
- 用户回复"执行"或"确认"后**立即开始编码**，无需再确认。
- **改动 ≤ 10 个文件**：在对话中直接给出方案，不写设计文档，直接编码。
- **改动 > 10 个文件**：先写设计文档（`docs/superpowers/specs/YYYY-MM-DD-<topic>-design.md`）并提交，用户确认后再编码。

**测试规范**：不编写自动化测试用例，由开发者手动启动程序验收。

**编译规范**：不主动执行 `mvn`、`java -jar` 等构建/启动命令。完成改动后口头告知命令，由用户决定是否执行。后端项目由用户在 IDEA 中自行启动。

**Git 提交规范**：每完成一个独立任务后立即自动提交，无需询问用户。使用 `git add <具体文件> && git commit -m "类型(范围): 描述"`，禁止 `git add -A`。

---

> **首要参考文件是 `AGENTS.md`**，请在本文件之前先读它。信息优先级：代码实际行为 > `AGENTS.md` > `PAI.md` > `README.md` > 本文件。

## 构建与测试

```bash
cp .env.example .env          # 首次初始化，至少填写一个 API Key
mvn clean package             # 构建 target/paicli-1.0-SNAPSHOT.jar（默认跳过测试）
java -jar target/paicli-1.0-SNAPSHOT.jar

# 测试 profile
mvn test -Pquick                                    # 常规回归
mvn test -Pphase16-smoke                            # TUI / 终端相关测试
mvn test -Dtest=XxxTest -DskipTests=false           # 针对单个测试类
mvn test -DskipTests=false                          # 全量回归
```

按模块运行测试：

| 模块 | 命令 |
|------|------|
| 代码搜索工具 | `mvn test -Dtest=ToolRegistryTest,CodeSearchGoldenSetTest,ApprovalPolicyTest` |
| 命令解析 | `mvn test -Dtest=CliCommandParserTest,PlanReviewInputParserTest,MainInputNormalizationTest` |
| DAG / Plan | `mvn test -Dtest=ExecutionPlanTest` |
| Multi-Agent | `mvn test -Dtest=AgentRoleTest,AgentMessageTest,AgentOrchestratorTest` |
| RAG | `mvn test -Dtest=CodeChunkerTest,CodeAnalyzerTest,VectorStoreTest,CodeIndexTest` |

## 架构概览

**三条执行路径**，共享 `ToolRegistry`、`MemoryManager`、`SnapshotService`：

| 路径 | 入口类 | 触发方式 |
|------|--------|---------|
| ReAct（默认） | `Agent.java` | 普通输入 |
| Plan-and-Execute | `PlanExecuteAgent.java` | `/plan` |
| Multi-Agent | `AgentOrchestrator.java` | `/team` |

**11 个内置工具：** `read_file`、`write_file`、`list_dir`、`glob_files`、`grep_code`、`execute_command`、`create_project`、`search_code`、`web_search`、`web_fetch`、`revert_turn`

**动态 MCP 工具**命名格式为 `mcp__{server}__{tool}`。配置合并用户级 `~/.paicli/mcp.json` 与项目级 `.paicli/mcp.json`；支持 `${VAR}` 展开（环境变量 / 系统属性 / `.env`）。

**代码搜索策略：** `glob_files` 找候选文件 → `grep_code` 精确定位符号（优先用 `ripgrep`，不可用时回退 Java 扫描）→ `read_file` 按需读取具体行段。`search_code` 是 RAG 语义辅助，仅在关键词搜索无果或检索范围模糊时使用。

## 关键源码位置

```
src/main/java/com/paicli/
├── agent/     Agent.java, PlanExecuteAgent.java, SubAgent.java, AgentOrchestrator.java
├── cli/       Main.java, CliCommandParser.java, PlanReviewInputParser.java
├── llm/       *Client.java, LlmClientFactory.java  (GLM/DeepSeek/Step/Kimi/FreeLlmApi/Xfyun)
├── tool/      ToolRegistry.java
├── mcp/       McpClient.java, McpServerManager.java
├── memory/    MemoryManager.java, LongTermMemory.java, ConversationHistoryCompactor.java
├── hitl/      HitlToolRegistry.java, ApprovalPolicy.java
├── policy/    PathGuard.java, CommandGuard.java
├── render/    Renderer.java, InlineRenderer.java, RendererFactory.java
├── rag/       CodeIndex.java, CodeRetriever.java, VectorStore.java
├── prompt/    PromptAssembler.java, PromptRepository.java
├── plan/      Planner.java, ExecutionPlan.java
└── snapshot/  SideGitManager.java, SnapshotService.java
```

按任务导航：

| 任务 | 先看 |
|------|------|
| CLI 命令 | `Main.java` + `CliCommandParser.java` |
| 规划 / DAG | `PlanExecuteAgent.java` + `Planner.java` + `ExecutionPlan.java` |
| 工具调用 | `ToolRegistry.java` + `Agent.java` |
| 模型 / API | `llm/*Client.java` + `LlmClientFactory.java` |
| MCP | `McpServerManager.java` + `McpClient.java` |
| TUI / 渲染 | `render/Renderer.java` + `RendererFactory.java` |

## 改动联动规则

修改某处时需同步更新：

- **CLI 命令入口** → `Main.java` + `CliCommandParser.java` + 测试 + `README.md` + `AGENTS.md`
- **工具集** → `ToolRegistry.java` + agent/plan 提示词模板 + 文档
- **模型 / provider** → 对应 `*Client.java` + `LlmClientFactory.java` + `.env.example` + 文档
- **HITL / 策略** → `policy/` + `ToolRegistry` + `HitlToolRegistry` + 提示词 + `.env.example` + 文档 + 测试
- **MCP** → `mcp/` + `ToolRegistry` + HITL + `AuditLog` + 提示词 + 文档 + 测试
- **行为变更** → 同步 `AGENTS.md` / `README.md` / `ROADMAP.md`

## Agent 行为约束

- **不主动编译 / 构建 / 测试**（`mvn clean package`、`mvn test`、启动 jar 等）。完成代码或文档改动后口头给出命令，等用户决定是否执行。
- **长期记忆**只通过 `/save` 或用户明确要求保存，不自动提取事实。
- **HITL 拦截顺序：** `HitlToolRegistry` → `ToolRegistry` → `PathGuard`/`CommandGuard`。用户无法批准策略拒绝的请求；`PathGuard` 强制所有文件操作限定在项目根内。
- **并行工具：** 三条路径均走 `executeTools()`，不手写 for-loop。默认最多 4 个并发，结果保持原始顺序。
- 未识别的 `/xxx` 命令在 CLI 层直接报"未知命令"，不回退给 Agent。

## Provider 特殊说明

- **DeepSeek V4 / Kimi thinking：** assistant tool-call 消息中的 `reasoning_content` 必须随下一轮请求历史一并带回。
- **DeepSeek SSE：** 强制 HTTP/1.1，避免部分网关下 HTTP/2 长流被重置（`INTERNAL_ERROR`）。
- **讯飞星辰 MaaS（`xfyun`）：** Base URL 为 `https://maas-api.cn-huabei-1.xf-yun.com/v2`；`model` 必须使用服务管控页的 `modelId`，不能用公开模型名。微调模型需 `/config provider xfyun --lora-id <resourceId>`。
- **StepSearch MCP：** 设置 `STEP_API_KEY` 后自动启用；当模型为 `step-3.7-flash*` 时，`web_search`/`web_fetch` 优先经此路由。

## 不提交到仓库

`.env`、真实 API Key、`target/` 构建产物。
