# PaiCLI 对标 Claude Code 能力需求文档

> 本文档是 PaiCLI 对标 Claude Code 的**产品级能力对标 + 需求规格**，不是单期开发任务书。
>
> 目的：盘清 Claude Code 的完整能力面，映射 PaiCLI 当前进度，标出差距，给出分级需求和设计建议。
>
> 信息基线：
> - PaiCLI 现状以 `AGENTS.md` / `README.md` / `ROADMAP.md` 记录的已交付 23 期为准（代码实际行为优先）。
> - Claude Code 能力面以其公开产品形态为准。
> - 编写日期：2026-06-13。

---

## 1. 结论先行

PaiCLI 已经覆盖了 Claude Code 的**绝大部分核心 Agent 能力**：ReAct 循环、Plan-and-Execute、Multi-Agent、记忆系统、RAG、HITL 审批、并行工具、多模型、联网、MCP（核心 + resources + prompts）、Chrome DevTools、Skill 系统、inline TUI、LSP 诊断、Git 快照回滚、Prompt 分层、Runtime API、图片输入。

对标 Claude Code，真正的差距集中在**日常使用体验**这条主路径，而不是 Agent 内核。差距可归为四类：

| 差距类别 | 严重度 | 说明 |
|----------|--------|------|
| 局部编辑工具（`edit_file` / `str_replace`） | **高** | PaiCLI 只有整文件覆盖 `write_file`，大文件改动费 token、易误改 |
| 会话恢复（`--continue` / `--resume`） | **高** | 默认 inline 模式不写存档，关掉终端就丢上下文 |
| 无头一次性模式（`-p` / `--print`） | **高** | 没有 CLI 入口跑单轮后退出，CI/脚本无法集成 |
| 权限规则持久化（`settings.json`） | **中** | HITL 全放行只在会话内有效，重启要重复审批 |
| 自定义斜杠命令 / Subagent / Hooks | **中** | Claude Code 支持 `.claude/commands`、`.claude/agents`、Hooks，PaiCLI 暂无 |
| 后台长进程 / 任务清单（TodoWrite） | **低** | PaiCLI 有后台 Task Manager，但缺 `run_in_background` 与 TODO 式进度可视化 |
| 容器/VM 沙箱 | **低**（有意不做） | 两边默认都不做，PaiCLI 走 HITL + 路径围栏 + 审计的安全模型 |

第 24 期（ROADMAP 已规划）已把前四项中的 P0-1~P0-4 列入，本文档在其基础上补全能力全景、给出更细的设计建议与验收口径。

---

## 2. Claude Code 能力全景 × PaiCLI 现状映射

按能力域逐项对照。状态标记：✅ 已交付 / ⚠️ 部分覆盖 / ❌ 缺失。

### 2.1 Agent 内核

| Claude Code 能力 | PaiCLI 现状 | 状态 |
|------------------|-------------|------|
| ReAct 工具循环 | `Agent.java` 默认模式 | ✅ |
| 复杂任务规划 | `/plan` Plan-and-Execute + DAG | ✅ |
| 子任务/多角色协作 | `/team` Multi-Agent（规划者/执行者/检查者） | ✅ |
| 并行工具调用 | 统一 `executeTools()`，默认 4 并发 | ✅ |
| 上下文压缩/记忆 | 短期+长期记忆、自动摘要、`/compact` | ✅ |
| 长上下文（200k–1M） | `ContextProfile` short/balanced/long + prompt cache | ✅ |

**结论：内核能力完整对齐，无差距。**

### 2.2 文件与代码操作

| Claude Code 能力 | PaiCLI 现状 | 状态 |
|------------------|-------------|------|
| 读文件 | `read_file` | ✅ |
| 整文件写 | `write_file`（5MB 上限 + diff 渲染） | ✅ |
| **局部精确编辑** `Edit`/`str_replace` | **无 `edit_file`，只能整文件覆盖** | ❌ |
| 文件名 glob | `glob_files` | ✅ |
| 内容搜索 grep | `grep_code`（ripgrep 优先，回退 Java 扫描） | ✅ |
| 语义检索 | `search_code`（RAG 辅助） | ✅ |
| 代码关系图谱 | `/graph`（extends/implements/calls） | ✅（超出 Claude Code） |
| LSP 编译诊断注入 | 第 17 期 post-edit 诊断（当前仅 `write_file` 触发） | ⚠️ |

**关键差距：`edit_file`。** 这是 Claude Code 日常最高频工具，缺它会让大文件改动整文件重写，浪费 token 且容易误伤未触及代码。

### 2.3 执行与终端

| Claude Code 能力 | PaiCLI 现状 | 状态 |
|------------------|-------------|------|
| 执行 Shell 命令 | `execute_command`（60s 超时 + 命令黑名单） | ✅ |
| **后台长进程** `run_in_background` | **无；命令固定 60s 超时** | ❌ |
| 后台任务队列 | 第 20 期 `DurableTaskManager` + `/task` | ✅（形态不同，偏异步任务而非进程托管） |
| **TODO 式任务清单**（TodoWrite） | **无进度清单可视化** | ❌ |

### 2.4 会话与可用性

| Claude Code 能力 | PaiCLI 现状 | 状态 |
|------------------|-------------|------|
| **无头一次性** `-p "prompt"` | **`runHeadlessTask` 已存在，但 `main()` 无 `-p` 分支** | ❌（基础设施已具备） |
| **续聊** `--continue` | **默认 inline 模式不写存档** | ❌ |
| **会话选择恢复** `--resume` | 存档能力存在（`ConversationSnapshot`），但只被 Lanterna TUI 使用 | ❌（默认模式未接） |
| 导出会话 | `/export` 导出 Markdown（含 system prompt） | ✅ |
| 清空/压缩上下文 | `/clear` / `/compact` | ✅ |
| 项目记忆文件 | `PAI.md` / `.paicli/PAI.md` + `/init` | ✅（对齐 CLAUDE.md） |

### 2.5 权限与安全

| Claude Code 能力 | PaiCLI 现状 | 状态 |
|------------------|-------------|------|
| 危险操作人工审批 | `/hitl` 三级危险 + 五种决策 | ✅ |
| 路径围栏 | `PathGuard` 限定项目根内 | ✅ |
| 命令黑名单 | `CommandGuard` fast-fail | ✅ |
| 操作审计 | `AuditLog` JSONL 按天 | ✅（超出 Claude Code） |
| **权限规则持久化** `settings.json` allow/deny | **全放行仅会话内有效，重启丢失** | ❌ |
| 容器/VM 沙箱 | 有意不做（同 Claude Code） | —（设计取舍） |

### 2.6 扩展机制

| Claude Code 能力 | PaiCLI 现状 | 状态 |
|------------------|-------------|------|
| MCP（stdio + HTTP） | 第 10 期核心 + 11 期 resources/prompts/通知 | ✅ |
| Skill 系统 | 第 15 期三层加载 + `load_skill` | ✅ |
| **自定义斜杠命令** `.claude/commands/*.md` | **无** | ❌ |
| **自定义 Subagent** `.claude/agents/` | Multi-Agent 角色硬编码，无用户自定义 | ❌ |
| **Hooks** `PreToolUse`/`PostToolUse` 外部脚本 | **无** | ❌ |
| 浏览器操控 | 第 13/14 期 Chrome DevTools MCP + CDP 复用 | ✅ |
| 图片输入 | 第 21 期 base64 / `@image:` | ✅ |

### 2.7 部署与集成

| Claude Code 能力 | PaiCLI 现状 | 状态 |
|------------------|-------------|------|
| 多模型/Provider | GLM/DeepSeek/Step/Kimi/FreeLLMAPI/Xfyun/MiniMax | ✅ |
| HTTP/SSE API | 第 20 期 Runtime API（OpenAI Assistants 兼容） | ✅ |
| IM 通道 | 第 23 期微信 iLink（Claude Code 无对应，属差异化） | ✅（超出） |

---

## 3. 差距分级需求

按「收益/成本比」和「日常使用频率」排优先级。P0 = 必须补齐，P1 = 重要，P2 = 可延后。

### P0-1 局部编辑工具 `edit_file`

**需求**：新增 `edit_file(path, old_string, new_string, replace_all?)`，语义对齐 Claude Code 的精确字符串替换。

**验收标准**：
- `old_string` 在文件中唯一才允许替换，否则报错并提示「加上下文使其唯一」。
- `replace_all=true` 时替换全部出现。
- 复用 `write_file` 的安全链路：`PathGuard.resolveSafe` 路径围栏、5MB 上限、`writeFileObserver` 行内 diff、`runPostEditLspHook`。
- 纳入 `ApprovalPolicy.DANGEROUS_TOOLS`（中危）与 `AUDIT_TOOLS`，HITL 弹窗展示 old/new 局部 diff 而非整文件。
- 三套 Agent 提示词说明：改已存在文件优先 `edit_file`，仅新建/整体重写才用 `write_file`。

**联动**：`ToolRegistry.java` + `ApprovalPolicy.java` + `prompts/` + 测试 + `AGENTS.md` + `README.md`。

### P0-2 无头一次性模式 `-p` / `--print`

**需求**：`java -jar paicli.jar -p "帮我..."` 跑完一轮 ReAct 输出到 stdout 后退出。

**验收标准**：
- `main()` 新增 `-p` / `--print` 分支，直接复用现有 `runHeadlessTask`。
- 支持 `paicli -p -` 或管道从 stdin 读 prompt。
- 非 0 退出码表示失败。
- HITL 走非交互默认策略（参考微信通道约定：只读放行、`execute_command` 命中白名单、其余默认拒绝），不弹审批面板。

**联动**：`Main.java` + `CliCommandParser.java` + 测试 + `README.md` + `AGENTS.md`。

### P0-3 会话恢复 `--continue` / `--resume`

**需求**：默认 inline ReAct 路径接入会话存档与恢复。

**验收标准**：
- 每轮结束把 `Agent.exportHistory()` 落到 `~/.paicli/history/session_*.jsonl`（复用 `ConversationSnapshot`）。
- `paicli --continue` 加载最近一个会话续聊。
- `paicli --resume` 列出会话供选择后加载。
- `Agent.importHistory(List<Message>)` 回填 `conversationHistory`（system prompt 重建在前，历史消息在后）。

**成本提示**：因默认模式当前**不写**存档，本项需同时做「存档写入接入」+「恢复链路」。

### P0-4 权限规则持久化 `settings.json`

**需求**：引入 `~/.paicli/settings.json`，持久化 allow/deny 规则。

**验收标准**：
- 规则格式对齐 Claude Code 语义，如 `Bash(mvn test:*)`、`mcp__chrome-devtools__*`。
- HITL 弹窗新增「永久放行 / 永久拒绝」选项，写入 settings.json。
- `SwitchableHitlHandler` 拦截时先查持久化规则，命中则跳过弹窗。
- 持久化只放宽 HITL 弹窗，**不放宽** `PathGuard` / `CommandGuard` 硬围栏。

### P1-1 自定义斜杠命令 `.claude/commands/*.md`（建议改名 `.paicli/commands/`）

**需求**：用户可在项目内放 Markdown 定义自定义斜杠命令，命令体作为 prompt 模板注入。

**设计建议**：
- 接在第 19 期 Prompt 分层扩展点上，复用 `PromptAssembler`。
- 命令文件支持 `$ARGUMENTS` 占位符接收用户输入。
- CLI 层 `/xxx` 解析先查内置命令，再查自定义命令目录，未命中才报「未知命令」。

### P1-2 自定义 Subagent `.paicli/agents/`

**需求**：用户可定义自定义角色（名称 + 描述 + 工具白名单 + system prompt），供 Multi-Agent 或主 Agent 委派。

**设计建议**：
- 复用第 5 期 `SubAgent` + `AgentRole`，把硬编码角色改为可配置加载。
- frontmatter 走已有的手写 YAML 子集解析（同 Skill）。

### P1-3 Hooks 系统 `PreToolUse` / `PostToolUse`

**需求**：用户可配置工具调用前后执行的外部脚本（如 lint、格式化、自定义校验）。

**设计建议**：
- 挂在 `ToolRegistry.executeTool()` 的前后路径上，与第 17 期 LSP post-edit hook 共用扩展点。
- 脚本退出码非 0 时可阻断工具执行（PreToolUse）或仅记录（PostToolUse）。
- 走 HITL/审计，避免成为绕过安全策略的后门。

### P2-1 后台长进程 `run_in_background`

**需求**：`execute_command` 支持后台运行长进程（如 dev server），不被 60s 超时杀掉。

**设计建议**：
- 与第 20 期 `DurableTaskManager` 区分：Task Manager 是 Agent 任务队列，本项是进程级托管。
- 提供 `/bg list` / `/bg log <id>` / `/bg kill <id>` 管理后台进程。
- 优先级低，因 PaiCLI 已有后台任务机制覆盖大部分异步场景。

### P2-2 TODO 式任务清单

**需求**：长任务执行时展示可勾选的步骤清单（对标 TodoWrite）。

**设计建议**：
- Plan-and-Execute 已有 DAG 可视化，可在 inline renderer 复用其状态渲染。
- 收益偏体验，非功能阻塞，可延后。

---

## 4. 明确不做（设计取舍）

| 项 | 不做原因 |
|----|---------|
| 容器/VM 沙箱 | 本地 Agent CLI（Claude Code/Cursor/Aider）默认都不做；沙箱削弱能力、给虚假安全感。PaiCLI 走 HITL + 路径围栏 + 命令快速拒绝 + 审计。真正的 microVM 隔离是 Devin/Modal 级别的独立工程。 |
| 视频/音频输入、图像生成 | PaiCLI 是 Agent，不是多模态创作工具。 |
| MCP OAuth + sampling + server 自动重启 | 维持 P2，远程鉴权当前用 `headers` + 环境变量注入 Bearer。 |
| TUI sixel 图片预览 | 依赖终端协议支持，收益有限。 |

---

## 5. 建议实施顺序

```
第一批（P0，对齐日常主路径）：
  P0-1 edit_file ──► P0-3 会话恢复 ──► P0-2 无头模式 ──► P0-4 权限持久化
  （edit_file 优先，因为它是最高频工具且能落地 LSP post-edit hook）

第二批（P1，扩展机制）：
  P1-1 自定义斜杠命令 ──► P1-2 自定义 Subagent ──► P1-3 Hooks
  （三者共用 Prompt 分层 / SubAgent / ToolRegistry 扩展点，可一期内串起）

第三批（P2，体验增强）：
  P2-1 后台长进程 ──► P2-2 TODO 清单
```

第一批基本等同 ROADMAP 第 24 期已规划范围；第二、三批为后续期次储备。

---

## 6. 与现有文档的关系

- ROADMAP 第 24 期已列入 P0-1~P0-4，本文档补全了 Claude Code 全能力面对照、P1/P2 储备需求和分级口径。
- 单期开工时仍应按 `CLAUDE.md` 7.3 的 Phase 文档模板写 `docs/05-phases/<阶段组>/phase-NN-*.md` 开发任务书，本文档作为其上游需求依据。
- 涉及 > 10 文件的大型期次，按 `CLAUDE.md` 3.2 先写设计文档到 `docs/superpowers/specs/`。
