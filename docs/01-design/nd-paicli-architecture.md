# PaiCLI 架构文档

## 1. 项目概述

PaiCLI 是一个面向商业使用的 Java Agent CLI 产品,对标 Claude Code。项目采用 Java 17 + Maven 构建,通过交互式终端提供 AI Agent 能力。

**核心定位**:
- 提供多种 Agent 执行模式(ReAct/Plan/Multi-Agent)
- 支持工具调用和 MCP 协议扩展
- 内置代码理解、联网搜索、RAG 检索等能力
- 提供人工审批(HITL)和安全策略机制

**技术栈**:
- 主程序: Java 17 + Maven
- 渲染层: JLine 4 终端交互
- 向量检索: Ollama + nomic-embed-text
- Runtime API: 内嵌 HTTP/SSE(端口 8080)
- 前端: 纯静态 HTML/CSS/JS(无构建步骤)

**当前版本**: v16.1.0(已完成 23 期迭代)

---

## 2. 总体架构图

```
┌─────────────────────────────────────────────────────────────────┐
│                         用户交互层                                │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │ CLI 终端入口  │  │ Runtime API  │  │ 微信 iLink   │          │
│  │ (JLine 4)    │  │ (HTTP/SSE)   │  │ 通道         │          │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘          │
└─────────┼──────────────────┼──────────────────┼─────────────────┘
          │                  │                  │
┌─────────┼──────────────────┼──────────────────┼─────────────────┐
│         ▼                  ▼                  ▼  Agent 执行层    │
│  ┌───────────────────────────────────────────────────────┐      │
│  │              命令解析与路由 (Main.java)                │      │
│  └───────────────────┬───────────────────────────────────┘      │
│                      │                                           │
│       ┌──────────────┼──────────────┐                           │
│       ▼              ▼              ▼                           │
│  ┌─────────┐  ┌──────────────┐  ┌──────────────┐              │
│  │ ReAct   │  │ Plan-Execute │  │ Multi-Agent  │              │
│  │ Agent   │  │ Agent        │  │ Orchestrator │              │
│  └────┬────┘  └──────┬───────┘  └──────┬───────┘              │
│       │              │                  │                       │
│       └──────────────┼──────────────────┘                       │
└────────────────────┬─┼──────────────────────────────────────────┘
                     │ │
┌────────────────────┼─┼──────────────────────────────────────────┐
│                    ▼ ▼            工具与服务层                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │                    ToolRegistry (工具注册表)              │  │
│  │  ┌────────────┐  ┌────────────┐  ┌────────────┐          │  │
│  │  │ 内置工具    │  │ MCP 工具    │  │ HITL 审批  │          │  │
│  │  │ (12个)     │  │ (动态)     │  │ 策略       │          │  │
│  │  └────────────┘  └────────────┘  └────────────┘          │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
│  │ Memory      │  │ RAG/Code    │  │ Web/Browser │            │
│  │ Manager     │  │ Index       │  │ Session     │            │
│  └─────────────┘  └─────────────┘  └─────────────┘            │
└──────────────────────────────────────────────────────────────────┘
                                │
┌───────────────────────────────┼──────────────────────────────────┐
│                               ▼          基础设施层               │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │ LLM Client  │  │ Snapshot    │  │ LSP Manager │             │
│  │ Factory     │  │ Service     │  │             │             │
│  └─────────────┘  └─────────────┘  └─────────────┘             │
│                                                                   │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │ PathGuard   │  │ AuditLog    │  │ Skill       │             │
│  │ CommandGuard│  │             │  │ Registry    │             │
│  └─────────────┘  └─────────────┘  └─────────────┘             │
└───────────────────────────────────────────────────────────────────┘
```

---

## 3. 核心功能模块

### 3.1 Agent 执行层

#### 3.1.1 ReAct Agent (默认模式)

**功能说明**:
ReAct Agent 是默认的单轮对话驱动模式,实现经典的 Reasoning + Acting 循环。Agent 接收用户输入后,通过 LLM 推理决策需要调用哪些工具,执行工具后将结果反馈给 LLM,循环往复直到任务完成。

**核心实现**: `com.paicli.agent.Agent.java`

**应用场景**:
- 简单代码查询和修改
- 文件读写操作
- 命令执行
- 单步问题解答

**工作流程**:
1. 用户输入 → 构建 system prompt + 对话历史
2. LLM 推理 → 决定是否调用工具
3. 工具执行 → 返回结果
4. LLM 继续推理或给出最终答案
5. 支持并行工具调用(最多 4 个并发)

**验证点**:
```bash
# 启动 PaiCLI
java -jar target/paicli-1.0-SNAPSHOT.jar

# 测试简单查询
> 读取 README.md 文件的前 10 行

# 测试工具调用
> 在当前目录创建一个 test.txt 文件,内容是"Hello World"

# 测试并行工具调用(会同时执行多个工具)
> 同时读取 AGENTS.md 和 README.md 的第一行
```

#### 3.1.2 Plan-and-Execute Agent (规划模式)

**功能说明**:
Plan-and-Execute 模式适用于复杂多步骤任务。先由 Planner 将任务拆解为带依赖关系的执行计划(DAG 图),用户确认后按依赖顺序执行。支持并行执行独立任务,大幅提升效率。

**核心实现**: `com.paicli.plan.PlanExecuteAgent.java`, `com.paicli.plan.Planner.java`, `com.paicli.plan.ExecutionPlan.java`

**应用场景**:
- 多文件重构任务
- 分步骤功能开发
- 复杂数据处理流程
- 需要明确依赖关系的任务

**工作流程**:
1. 用户通过 `/plan` 命令触发
2. Planner 分析任务生成 DAG 执行计划
3. 展示计划给用户确认(Enter 执行/Ctrl+O 展开/ESC 取消/I 重新规划)
4. 按拓扑排序执行任务
5. 同一批次内的独立任务并行执行
6. 每步完成后更新状态,失败时标记并继续

**验证点**:
```bash
# 启动规划模式
> /plan

# 输入复杂任务
> 创建一个新的 Java 类 UserService,包含 CRUD 方法,然后编写对应的单元测试

# 查看生成的执行计划(DAG 依赖图)
# 确认后按 Enter 执行

# 观察并行执行效果
> /plan
> 同时读取 src/main/java 下所有 .java 文件并统计代码行数
```

#### 3.1.3 Multi-Agent Orchestrator (多智能体协作)

**功能说明**:
Multi-Agent 采用主从架构,通过编排器协调三个角色:Planner(规划者)、Worker(执行者)、Reviewer(检查者)。规划者拆解任务,执行者并行执行,检查者审查质量。审查不通过时带反馈重试,最多 2 次。

**核心实现**: `com.paicli.agent.AgentOrchestrator.java`, `com.paicli.agent.SubAgent.java`

**应用场景**:
- 需要质量把控的开发任务
- 多模块协同开发
- 需要代码审查的功能实现
- 复杂重构任务

**工作流程**:
1. 用户通过 `/team` 命令触发
2. Planner 子代理拆解任务为步骤列表
3. Orchestrator 解析依赖关系
4. Worker 池(默认 2 个)并行执行独立步骤
5. 每步完成后 Reviewer 审查质量
6. 通过则进入下一步,不通过则重试(最多 2 次)
7. 所有步骤完成后汇总结果

**验证点**:
```bash
# 启动多智能体模式
> /team

# 输入需要审查的任务
> 实现一个简单的计算器类,包含加减乘除方法,并编写完整的单元测试

# 观察协作过程
# - Planner 输出计划
# - Worker 并行执行
# - Reviewer 审查代码质量
# - 不通过时的重试流程
```

---

### 3.2 工具系统

#### 3.2.1 内置工具集(12个核心工具)

**功能说明**:
ToolRegistry 管理所有内置工具,提供统一的工具注册、调用、并发执行和审计机制。内置 12 个核心工具覆盖文件操作、代码搜索、命令执行、联网等场景。

**核心实现**: `com.paicli.tool.ToolRegistry.java`

**工具列表**:

| 工具名 | 功能 | 典型用途 |
|--------|------|---------|
| `read_file` | 读取文件内容(支持行段限制) | 查看源码、配置文件 |
| `write_file` | 写入文件内容(新建或覆盖) | 创建新文件、生成代码 |
| `edit_file` | 局部编辑(字符串精确替换) | 修改现有代码 |
| `list_dir` | 列出目录内容 | 浏览项目结构 |
| `glob_files` | 通配符搜索文件 | 查找特定类型文件 |
| `grep_code` | 正则搜索代码(优先 ripgrep) | 定位函数、变量 |
| `execute_command` | 执行 shell 命令 | 编译、测试、Git 操作 |
| `create_project` | 初始化新项目 | 脚手架生成 |
| `search_code` | RAG 语义搜索 | 模糊概念检索 |
| `web_search` | 联网搜索 | 查询最新信息 |
| `web_fetch` | 抓取网页内容 | 获取文档、API 信息 |
| `revert_turn` | 回滚上一轮操作 | 撤销错误修改 |

**应用场景**:
- 代码理解: `glob_files` → `grep_code` → `read_file` 三步定位
- 文件修改: `edit_file` 精确替换(优先) 或 `write_file` 整体重写
- 命令执行: `execute_command` 调用 Maven、Git 等工具
- 语义检索: `search_code` 处理自然语言模糊查询

**验证点**:
```bash
# 测试代码搜索链路
> 查找项目中所有的 Agent 相关类

# 测试文件编辑
> 将 Main.java 中的 VERSION 常量改为 "2.0.0"

# 测试命令执行
> 执行 git status 查看仓库状态
```

#### 3.2.2 MCP 协议扩展

**功能说明**:
通过 Model Context Protocol(MCP) 动态加载外部工具服务器。支持 stdio 和 HTTP 两种 transport,自动将 MCP 工具注册为 `mcp__{server}__{tool}` 格式。支持环境变量展开和配置合并。

**核心实现**: `com.paicli.mcp.McpServerManager.java`, `com.paicli.mcp.McpClient.java`

**应用场景**:
- 集成浏览器自动化(Chrome DevTools MCP)
- 接入搜索引擎(StepSearch MCP)
- 数据库查询工具
- 自定义业务工具

**配置方式**:
```json
// ~/.paicli/mcp.json 或 .paicli/mcp.json
{
  "mcpServers": {
    "chrome-devtools": {
      "command": "npx",
      "args": ["-y", "@paicli/chrome-devtools-mcp"],
      "env": {}
    },
    "step_search": {
      "url": "https://api.stepfun.com/v1/mcp",
      "transport": "streamable-http",
      "headers": {
        "Authorization": "Bearer ${STEP_API_KEY}"
      }
    }
  }
}
```

**工作流程**:
1. 启动时加载配置(用户级 + 项目级合并)
2. 启动 MCP server 进程或连接 HTTP 端点
3. 调用 `initialize` 和 `tools/list` 获取工具列表
4. 动态注册到 ToolRegistry
5. Agent 调用时转发请求到对应 MCP server
6. 支持 resources 虚拟工具和 mention 语法

**验证点**:
```bash
# 查看已加载的 MCP 工具
> /mcp

# 测试 Chrome DevTools MCP
> 打开 https://www.baidu.com 并截图

# 测试 StepSearch MCP(需配置 STEP_API_KEY)
> 搜索"2026年人工智能最新进展"
```

---

### 3.3 记忆与上下文管理

#### 3.3.1 Memory Manager (记忆管理器)

**功能说明**:
MemoryManager 管理短期记忆(当前会话)和长期记忆(跨会话持久化)。短期记忆存储对话历史和工具结果,长期记忆通过 `/save` 或模型主动调用 `save_memory` 保存关键事实。支持项目级和全局作用域。

**核心实现**: `com.paicli.memory.MemoryManager.java`, `com.paicli.memory.LongTermMemory.java`

**应用场景**:
- 跨会话记住项目规则
- 记住用户偏好设置
- 保存重要技术决策
- 积累项目知识库

**记忆类型**:

| 类型 | 存储位置 | 作用域 | 生命周期 |
|------|---------|--------|---------|
| 短期记忆 | 内存 | 当前会话 | 进程结束清空 |
| 长期记忆 | `~/.paicli/memory/` | 项目级/全局 | 持久化存储 |
| 项目记忆 | `PAI.md` | 项目级 | 启动自动注入 |

**工作流程**:
1. 短期记忆: 对话历史累积 → 接近预算时自动压缩
2. 长期记忆: 用户 `/save` 或 Agent 调用 `save_memory` → 写入磁盘
3. 项目记忆: 启动时加载 `PAI.md` → 注入 system prompt
4. 记忆检索: 根据当前任务相关性注入上下文

**验证点**:
```bash
# 保存长期记忆
> /save 项目使用 Java 17 和 Maven 构建

# 查看记忆列表
> /memory list

# 搜索记忆
> /memory search Java

# 删除记忆
> /memory delete <id>

# 测试记忆跨会话
# 1. 保存记忆后退出
# 2. 重新启动 PaiCLI
# 3. 询问之前保存的信息,验证记忆已恢复
```

#### 3.3.2 对话历史压缩

**功能说明**:
ConversationHistoryCompactor 在对话历史接近上下文窗口限制时自动触发压缩。大窗口(如 200k)预留 33k token,小窗口按比例缩小。压缩保留最近轮次和工具调用边界,确保对话连贯性。

**核心实现**: `com.paicli.memory.ConversationHistoryCompactor.java`

**应用场景**:
- 长时间对话不中断
- 复杂任务持续执行
- 避免上下文溢出错误

**压缩策略**:
- 保留最近 1 个 user 消息
- 保留完整的 tool_call/tool_result 边界
- 早期对话摘要为精简文本
- 触发阈值: 200k 窗口约 167k, 1M 窗口约 967k

**工作流程**:
1. 每轮对话后检查 token 用量
2. 超过阈值触发压缩
3. 调用 LLM 摘要早期对话
4. 保留最近轮次原文
5. 更新 conversationHistory

**验证点**:
```bash
# 手动触发压缩
> /compact

# 长对话测试
# 1. 连续提问 20+ 轮
# 2. 观察底部状态栏 ctx 百分比
# 3. 达到阈值时自动压缩
# 4. 继续对话验证上下文连贯性
```

---

### 3.4 代码理解与检索

#### 3.4.1 RAG 语义检索

**功能说明**:
基于向量数据库的代码语义检索系统。将代码分块(文件/类/方法粒度)后 embedding,存入 SQLite 向量库。支持自然语言查询,通过余弦相似度返回最相关代码片段。

**核心实现**: `com.paicli.rag.CodeIndex.java`, `com.paicli.rag.CodeRetriever.java`, `com.paicli.rag.VectorStore.java`

**应用场景**:
- 模糊概念查询("认证相关的代码")
- 跨文件关联分析
- 代码知识图谱构建
- 大型项目代码理解

**技术栈**:
- Embedding: Ollama nomic-embed-text 或远程 API
- 存储: SQLite + 向量扩展
- 分块: JavaParser AST 解析
- 检索: 余弦相似度 Top-K

**工作流程**:
1. `/index` 扫描项目代码文件
2. JavaParser 解析为 AST,按类/方法分块
3. 调用 Embedding API 向量化
4. 存入 SQLite 向量库
5. `search_code` 查询时向量化 query
6. 计算余弦相似度返回 Top-K 结果

**验证点**:
```bash
# 索引当前项目
> /index

# 语义搜索测试
> /search 认证和授权相关的代码

# 查看代码关系图谱
> /graph Agent

# 测试自然语言查询
> 查找处理用户输入的代码
```

#### 3.4.2 精确代码搜索

**功能说明**:
通过 `glob_files` + `grep_code` + `read_file` 三步实现精确代码定位。`grep_code` 优先调用本机 `ripgrep`,不可用时回退 Java 扫描。支持正则表达式、上下文行数、结果分页。

**核心实现**: `ToolRegistry.java` 中的 `grep_code` 工具

**应用场景**:
- 查找函数定义
- 搜索变量引用
- 定位配置项
- 追踪调用链

**搜索策略**:
```
1. glob_files: 找候选文件(如 "**/*.java")
2. grep_code: 精确定位符号(如 "class Agent")
3. read_file: 读取具体行段
```

**验证点**:
```bash
# 测试 glob 搜索
> 查找所有 Java 测试文件

# 测试 grep 精确搜索
> 搜索 Agent 类的定义

# 测试搜索链路
> 找到 ToolRegistry 中的 executeTools 方法并显示代码
```

---

### 3.5 安全与审批机制

#### 3.5.1 HITL (Human-in-the-Loop) 审批

**功能说明**:
危险操作在执行前拦截并请求人工审批。通过 HitlToolRegistry 识别高危工具(execute_command/write_file/create_project/revert_turn),用户可批准/拒绝/修改参数/全部放行。

**核心实现**: `com.paicli.hitl.HitlToolRegistry.java`, `com.paicli.hitl.ApprovalPolicy.java`

**应用场景**:
- 防止误删文件
- 审查危险命令
- 控制外部调用
- 保护生产环境

**危险等级**:
- **高危**: `execute_command` (可执行任意命令)
- **中危**: `write_file`, `create_project` (文件写入)
- **低危**: MCP 工具(动态审计)

**工作流程**:
1. Agent 调用工具 → HitlToolRegistry 拦截
2. 判断是否危险操作
3. 终端展示工具调用详情
4. 用户选择: Y(批准)/N(拒绝)/A(全部放行)/E(修改参数)
5. 批准后执行,拒绝则返回拒绝消息

**验证点**:
```bash
# 启用 HITL
> /hitl on

# 测试高危命令拦截
> 删除 test.txt 文件

# 测试文件写入拦截
> 创建一个新文件 dangerous.txt

# 测试批量放行
> 连续执行 3 个文件操作,第一个选择 A(全部放行)

# 关闭 HITL
> /hitl off
```

#### 3.5.2 PathGuard 路径保护

**功能说明**:
PathGuard 强制所有文件操作限定在项目根目录内。绝对路径、符号链接、`..` 逃逸等都会被拒绝。即使用户批准 HITL 也无法绕过 PathGuard。

**核心实现**: `com.paicli.policy.PathGuard.java`

**保护机制**:
- 路径规范化检查
- 符号链接解析
- 父目录逃逸检测
- 绝对路径拦截

**验证点**:
```bash
# 测试路径逃逸拦截
> 读取 /etc/passwd 文件
# 预期: 被 PathGuard 拒绝

# 测试相对路径逃逸
> 写入 ../../outside.txt
# 预期: 被 PathGuard 拒绝

# 测试正常路径
> 读取 README.md
# 预期: 成功执行
```

#### 3.5.3 审计日志

**功能说明**:
AuditLog 记录所有工具调用(特别是危险操作)的详细信息,包括工具名、参数、执行结果、时间戳。支持事后审计和问题追溯。

**核心实现**: `com.paicli.policy.AuditLog.java`

**记录内容**:
- 工具名称
- 调用参数(敏感信息脱敏)
- 执行结果
- 时间戳
- 审批决策(HITL 场景)

**应用场景**:
- 安全审计
- 问题排查
- 合规要求
- 行为分析

**验证点**:
```bash
# 执行一些操作后查看审计日志
> 执行几个文件操作和命令

# 查看审计日志文件
# 位置: ~/.paicli/audit.log 或项目根目录
```

---

### 3.6 多模型适配

#### 3.6.1 LLM Client 抽象

**功能说明**:
通过 LlmClient 接口和 AbstractOpenAiCompatibleClient 基类实现多模型适配。已内置 GLM、DeepSeek、Step、Kimi、FreeLlmApi、Xfyun、MiniMax 七个 provider。支持运行时切换模型。

**核心实现**: `com.paicli.llm.LlmClientFactory.java`, `com.paicli.llm.AbstractOpenAiCompatibleClient.java`

**支持模型**:

| Provider | 模型示例 | 特点 |
|----------|---------|------|
| GLM | glm-5.1, glm-5v-turbo | 智谱 AI,支持视觉 |
| DeepSeek | deepseek-chat, deepseek-v4 | 超长上下文,支持 thinking |
| Step | step-3.7-flash, step-4-turbo | 阶跃星辰,集成搜索 |
| Kimi | moonshot-v1-* | 月之暗面,长上下文 |
| FreeLlmApi | - | 免费 API 聚合 |
| Xfyun | 讯飞星辰 MaaS | 支持微调模型 |
| MiniMax | MiniMax-M3 | 1M 上下文窗口 |

**工作流程**:
1. 配置 API Key 到 `.env` 或环境变量
2. `/model <provider>` 或 `/model <具体模型>` 切换
3. LlmClientFactory 创建对应 Client 实例
4. 配置持久化到 `~/.paicli/config.json`

**验证点**:
```bash
# 查看当前模型
> /model

# 切换到 DeepSeek
> /model deepseek

# 切换到 GLM 5.1
> /model glm-5.1

# 测试模型响应
> 你好,请介绍一下你自己
```

---

### 3.7 联网能力

#### 3.7.1 Web Search (网络搜索)

**功能说明**:
通过 SearchProvider 接口抽象搜索引擎。内置智谱 Web Search(默认)、SerpAPI、SearXNG 三个实现。当前模型为 step-3.7-flash* 且配置了 StepSearch MCP 时,自动优先走 MCP 路由。

**核心实现**: `com.paicli.web.SearchProvider.java`, `com.paicli.web.SearchProviderFactory.java`

**支持引擎**:

| 引擎 | 类型 | 费用 | 特点 |
|------|------|------|------|
| 智谱 Web Search | 国内 | 0.01-0.05元/次 | 与 GLM 共用 Key |
| SerpAPI | 国际 | 付费 | 结果稳定 |
| SearXNG | 开源 | 免费 | 需自托管 |
| StepSearch MCP | 国内 | 按 API 计费 | 集成 Step 模型 |

**应用场景**:
- 查询最新资讯
- 技术文档检索
- 实时数据获取
- 趋势分析

**工作流程**:
1. Agent 识别时效性问题("最新"/"2026年")
2. 调用 `web_search` 工具
3. SearchProvider 转发请求
4. 返回标题、摘要、链接
5. Agent 提取关键信息回答

**验证点**:
```bash
# 测试实时搜索
> 2026年最新的 AI 技术进展

# 测试技术文档搜索
> 搜索 Java 17 新特性文档

# 测试 StepSearch MCP(需配置)
> 查询今天的新闻热点
```

#### 3.7.2 Web Fetch (网页抓取)

**功能说明**:
WebFetcher 抓取指定 URL 的 HTML 内容,通过 HtmlExtractor 提取正文并转为 Markdown。内置安全策略屏蔽内网/loopback 地址,限制响应大小和超时时间。

**核心实现**: `com.paicli.web.WebFetcher.java`, `com.paicli.web.HtmlExtractor.java`

**应用场景**:
- 获取 API 文档
- 阅读技术博客
- 提取网页内容
- 文档整理

**安全限制**:
- 屏蔽 `file://` 协议
- 拒绝内网/loopback 地址
- 30 秒超时
- 5MB 响应上限
- 每分钟 30 次限流

**工作流程**:
1. 验证 URL 安全性(NetworkPolicy)
2. OkHttp 发起 HTTP 请求
3. Jsoup 解析 HTML
4. 简易 readability 提取正文
5. 转换为 Markdown 返回

**验证点**:
```bash
# 测试网页抓取
> 抓取 https://docs.oracle.com/en/java/ 的内容

# 测试安全拦截
> 抓取 http://localhost:8080
# 预期: 被 NetworkPolicy 拒绝

# 测试 fallback
> 抓取 https://www.example-spa.com
# 预期: 返回空正文 + 提示使用浏览器 MCP
```

---

### 3.8 交互与渲染

#### 3.8.1 JLine 4 终端交互

**功能说明**:
基于 JLine 4 实现的富交互终端界面。支持输入高亮、自动补全、历史记录、底部状态栏、实时 thinking 预览。提供优雅的终端体验。

**核心实现**: `com.paicli.render.InlineRenderer.java`, `com.paicli.cli.Main.java`

**核心功能**:
- **输入高亮**: slash 命令、`@`引用、敏感词实时标记
- **自动补全**: `/model`、`/mcp`、`/skill`、`@path`、`@image:` 补全
- **历史记录**: 持久化到 `~/.paicli/history/input.history`
- **底部状态栏**: 显示模式、模型、token、cost、elapsed、cwd
- **Live thinking**: 流式显示推理过程(灰色竖线)

**应用场景**:
- 日常命令行交互
- 实时查看 Agent 思考过程
- 快速输入路径和命令
- 查看系统状态

**状态栏信息**:
```
上层: [模式] MCP: 2/3 | Skill: 5
下层: model: glm-5.1 | ctx: 45% | in/out/cache: 2k/1k/500 | cost: ¥0.05 | 3.2s | d:/project
```

**验证点**:
```bash
# 启动后观察首屏 Banner
java -jar target/paicli-1.0-SNAPSHOT.jar

# 测试输入高亮
# 输入: /model deepseek (观察高亮效果)

# 测试自动补全
# 输入: /mo<Tab> (自动补全为 /model)

# 测试 @path 补全
# 输入: @src/m<Tab> (补全路径)

# 测试历史记录
# 按上下箭头浏览历史输入
```

#### 3.8.2 Renderer 抽象

**功能说明**:
Renderer 提供统一的输出抽象,支持 inline(终端交互)、plain(无头模式)、测试模式三种实现。所有模块输出统一走 `Renderer.stream()`,避免直接争抢 stdout。

**核心实现**: `com.paicli.render.Renderer.java`, `com.paicli.render.RendererFactory.java`

**渲染模式**:

| 模式 | 实现 | 使用场景 |
|------|------|---------|
| inline | InlineRenderer | 交互式终端 |
| plain | PlainRenderer | 无头模式/CI |
| test | TestRenderer | 单元测试 |

**工作流程**:
1. Main 启动时创建对应 Renderer
2. Agent/Plan/Orchestrator 绑定 Renderer
3. 输出通过 `stream()` 方法统一路由
4. inline 模式使用 `printAbove` 避免覆盖输入行
5. plain 模式直接写 stdout

**验证点**:
```bash
# 测试 inline 模式(默认)
java -jar target/paicli-1.0-SNAPSHOT.jar
> 你好

# 测试 plain 模式(无头一次性)
java -jar target/paicli-1.0-SNAPSHOT.jar -p "帮我列出当前目录的文件"

# 观察输出差异
```

---

### 3.9 快照与回滚

#### 3.9.1 Snapshot Service (快照服务)

**功能说明**:
SnapshotService 基于 Side-Git 机制实现轻量级快照。每轮操作前自动创建快照,记录文件状态。支持查看快照列表、对比差异、回滚操作。

**核心实现**: `com.paicli.snapshot.SnapshotService.java`, `com.paicli.snapshot.SideGitManager.java`

**应用场景**:
- 撤销错误修改
- 查看历史变更
- 实验性改动保护
- 版本对比

**快照机制**:
- 存储位置: `.paicli/snapshots/`
- 快照粒度: 每轮 Agent 操作
- 包含信息: 文件内容、时间戳、操作描述
- 回滚方式: `revert_turn` 工具或 `/snapshot restore`

**工作流程**:
1. Agent 开始执行前自动快照
2. 工具调用修改文件
3. 快照记录变更
4. 用户可查看 `/snapshot list`
5. 回滚时恢复到指定快照状态

**验证点**:
```bash
# 查看快照列表
> /snapshot list

# 执行一些修改
> 修改 README.md 的第一行

# 查看最近快照
> /snapshot list

# 对比差异
> /snapshot diff <快照ID>

# 回滚操作
> /snapshot restore <快照ID>
# 或使用工具
> 回滚上一轮的修改 (Agent 调用 revert_turn)
```

---

### 3.10 扩展能力

#### 3.10.1 Skill System (技能系统)

**功能说明**:
Skill 提供可插拔的能力扩展机制。每个 Skill 是独立的 Markdown 文件,包含 prompt 指令和使用说明。Agent 可通过 `load_skill` 动态加载 Skill,下一轮对话前注入 system prompt。

**核心实现**: `com.paicli.skill.SkillRegistry.java`, `com.paicli.skill.SkillContextBuffer.java`

**应用场景**:
- 专业领域知识注入
- 特定任务模板
- 工作流程指导
- 代码规范约束

**Skill 结构**:
```markdown
---
name: code-review
description: 代码审查技能
---

# Code Review Skill

当用户要求代码审查时:
1. 检查代码风格
2. 识别潜在 bug
3. 提出改进建议
...
```

**工作流程**:
1. Skill 文件放在 `.paicli/skills/` 或 `~/.paicli/skills/`
2. 启动时扫描并索引(最多 20 个,4KB 上限)
3. Agent 调用 `load_skill` 或用户 `/skill load`
4. 写入 SkillContextBuffer
5. 下一轮 user message 前注入

**验证点**:
```bash
# 查看已加载技能
> /skill list

# 加载特定技能
> /skill load code-review

# 使用技能
> 请审查 Agent.java 的代码质量

# 卸载技能
> /skill unload code-review
```

#### 3.10.2 Runtime API (异步任务与远程调用)

**功能说明**:
Runtime API 提供无头 HTTP/SSE 接口,支持远程调用 Agent 能力。内置异步任务管理器,可提交长时间任务并通过 SSE 流式获取进度和结果。

**核心实现**: `com.paicli.runtime.api.RuntimeApiServer.java`, `com.paicli.runtime.task.DurableTaskManager.java`

**接口列表**:

| 端点 | 方法 | 功能 |
|------|------|------|
| `/api/chat` | POST | 同步对话 |
| `/api/chat/stream` | POST | 流式对话(SSE) |
| `/api/tasks` | POST | 提交异步任务 |
| `/api/tasks/{id}` | GET | 查询任务状态 |
| `/api/tasks/{id}/stream` | GET | 流式获取任务进度(SSE) |

**应用场景**:
- Web 前端集成
- 微服务调用
- 批处理任务
- 第三方集成

**工作流程**:
1. 启动 Runtime API 服务(默认端口 8080)
2. HTTP POST 提交任务到 `/api/tasks`
3. 返回 `task_id`
4. SSE 连接 `/api/tasks/{id}/stream` 获取实时进度
5. 任务完成后获取完整结果

**验证点**:
```bash
# 启动 Runtime API(独立进程)
java -jar target/paicli-1.0-SNAPSHOT.jar --runtime-api

# 测试同步调用
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "列出当前目录"}'

# 测试异步任务
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"prompt": "索引当前项目并搜索 Agent 相关代码"}'

# 测试 SSE 流式
curl -N http://localhost:8080/api/tasks/<task_id>/stream
```

#### 3.10.3 微信 iLink 通道

**功能说明**:
通过微信 iLink 协议接入微信消息通道,支持通过微信与 Agent 交互。内置非交互式审批策略,只读工具默认允许,写入和命令需要白名单。支持单实例文件锁防冲突。

**核心实现**: `com.paicli.wechat.*` 包

**应用场景**:
- 移动端 Agent 访问
- 远程任务提交
- 消息通知推送
- 协作场景

**安全机制**:
- 只读工具默认允许
- `execute_command` 白名单匹配
- MCP 工具白名单控制
- 文件写入限定项目根
- `revert_turn` 默认拒绝

**工作流程**:
1. `wechat setup` 或 `/wechat` 扫码绑定
2. 配置命令白名单和 MCP 白名单
3. 账号信息存储到 `~/.paicli/wechat/accounts/`
4. `wechat start` 启动 daemon 或 autostart 自动拉起
5. 微信发送消息 → iLink 接收 → Agent 处理 → 回复微信

**验证点**:
```bash
# 绑定微信账号
java -jar target/paicli-1.0-SNAPSHOT.jar wechat setup

# 启动微信通道
java -jar target/paicli-1.0-SNAPSHOT.jar wechat start

# 在微信中发送消息
# "读取 README.md" (只读,默认允许)
# "列出当前目录" (只读,默认允许)
# "删除 test.txt" (写入,需审批策略)

# 停止微信通道
java -jar target/paicli-1.0-SNAPSHOT.jar wechat daemon stop
```

---

## 4. 数据流与执行流程

### 4.1 ReAct 模式执行流程

```
用户输入
   ↓
Main.java (命令解析)
   ↓
Agent.java
   ↓
构建 System Prompt
(PromptAssembler + Memory + Skill + Project Context)
   ↓
LLM Client 推理
   ↓
返回 assistant message
   ├─→ 纯文本回复 → 渲染输出 → 结束
   └─→ tool_calls → ToolRegistry.executeTools()
           ↓
       HitlToolRegistry (HITL 审批)
           ↓
       PathGuard/CommandGuard (安全检查)
           ↓
       并行执行工具(最多 4 个)
           ↓
       返回 tool_results
           ↓
       追加到 conversationHistory
           ↓
       继续 LLM 推理 (循环)
```

### 4.2 Plan-and-Execute 执行流程

```
用户输入 (/plan + 任务描述)
   ↓
Planner.java 生成执行计划
   ↓
解析为 DAG (ExecutionPlan)
   ↓
Main.java 展示计划并等待用户确认
(Enter 执行 / Ctrl+O 展开 / ESC 取消 / I 重新规划)
   ↓
用户确认后 PlanExecuteAgent 执行
   ↓
拓扑排序获取执行批次
   ↓
逐批执行:
   ├─→ 单任务: 直连流式输出
   └─→ 多任务: 并行执行 + 缓冲 + 按序 flush
       ↓
   每任务完成后更新状态
       ↓
   所有批次完成后汇总结果
```

### 4.3 Multi-Agent 执行流程

```
用户输入 (/team + 任务描述)
   ↓
AgentOrchestrator 创建团队
(Planner + Worker池 + Reviewer)
   ↓
Planner SubAgent 拆解任务
   ↓
Orchestrator 解析步骤依赖
   ↓
按批次执行:
   ├─→ 从 Worker 池获取空闲 Worker
   ├─→ Worker SubAgent 执行步骤
   └─→ 完成后 Reviewer SubAgent 审查
       ├─→ 通过: 标记完成,进入下一步
       └─→ 不通过: 带反馈重试(最多 2 次)
           ↓
       所有步骤完成后释放 Worker
           ↓
       Orchestrator 汇总最终结果
```

---

## 5. 关键设计决策

### 5.1 为什么选择 ReAct 作为默认模式?

**优势**:
- 实现简单,调试容易
- 适合 80% 的日常任务
- LLM 自主决策,灵活性高
- 用户无需理解复杂概念

**权衡**:
- 复杂任务可能陷入循环
- 缺乏全局规划视角
- 依赖模型推理能力

**结论**: ReAct 作为默认入口降低使用门槛,Plan 和 Multi-Agent 作为高级模式按需使用。

### 5.2 为什么工具并发限制为 4?

**原因**:
- 平衡并发效率与资源占用
- 避免过多进程导致系统卡顿
- 4 个并发已能覆盖大部分场景
- 超过 4 个通常是任务拆分不合理

**可配置**: 可通过环境变量 `PAICLI_MAX_PARALLEL_TOOLS` 调整。

### 5.3 为什么 PathGuard 不可绕过?

**原因**:
- 文件逃逸是最严重的安全风险
- HITL 审批可能误批准
- PathGuard 作为最后防线必须强制
- 符合最小权限原则

**例外**: 无。所有文件操作必须在项目根内。

### 5.4 为什么代码搜索优先 grep 而不是 RAG?

**原因**:
- 精确搜索(grep)速度快,结果准确
- RAG 适合模糊概念,不适合精确定位
- ripgrep 性能极高,适合实时查询
- RAG 需要预索引,有维护成本

**策略**: `glob_files` → `grep_code` → `read_file` 作为主线,`search_code` 作为语义辅助。

### 5.5 为什么内置多个 LLM Provider?

**原因**:
- 不同模型各有优势(上下文/速度/价格)
- 避免单点依赖(API 故障/限流)
- 国内外网络环境差异
- 满足不同用户需求

**实现**: 通过抽象接口 + OpenAI 兼容协议降低适配成本。

---

## 6. 性能与扩展性

### 6.1 上下文管理策略

| 窗口大小 | 触发阈值 | 预留空间 | 说明 |
|---------|---------|---------|------|
| 200k | 167k | 33k | Claude 大窗口 |
| 1M | 967k | 33k | 超长上下文 |
| 128k | 102k | 26k | 标准窗口 |
| 32k | 22k | 10k | 小窗口 |

**压缩策略**:
- 保留最近 1 个 user 消息
- 保留完整 tool_call/tool_result 边界
- 早期对话摘要为精简文本
- 长期记忆独立存储,按需注入

### 6.2 并发执行优化

**工具并发**:
- 最多 4 个工具并行
- 结果按原始顺序返回
- 统一超时与取消机制
- 避免死锁和资源竞争

**Plan 并发**:
- 同一依赖批次内并行
- 单步批次直连流式输出
- 多步批次缓冲后按序 flush
- Worker 池化避免重复创建

**Multi-Agent 并发**:
- Worker 池(默认 2 个)并行执行
- BlockingQueue 池化分配
- Reviewer 按步即时创建
- 避免对话历史竞争

### 6.3 MCP 启动优化

**问题**: MCP server 启动慢会阻塞首屏。

**解决方案**:
- 最多等待 8 秒(可配置)
- 超时后标记为 STARTING
- daemon 线程后台继续初始化
- `/mcp` 查看最新状态

**效果**: 首屏不被 MCP 绑架,启动体验流畅。

---

## 7. 安全与合规

### 7.1 安全边界

| 层级 | 机制 | 不可绕过 |
|------|------|---------|
| 1 | PathGuard 路径限制 | ✓ |
| 2 | CommandGuard 命令黑名单 | ✓ |
| 3 | NetworkPolicy 网络白名单 | ✓ |
| 4 | HITL 人工审批 | ✗ (用户可关闭) |
| 5 | AuditLog 审计日志 | ✓ |

### 7.2 敏感数据保护

**不提交到仓库**:
- `.env` (API Key)
- `target/` (构建产物)
- `.idea/` (IDE 配置)
- `~/.paicli/` (用户配置)

**脱敏机制**:
- 审计日志中 API Key 脱敏
- 明显的 Bearer Token 不记入历史
- base64 图片数据不持久化

### 7.3 微信通道安全

**非交互式策略**:
- 只读工具默认允许
- 写入工具拒绝(除非白名单)
- 命令执行白名单精确匹配
- MCP 工具白名单控制
- `revert_turn` 默认拒绝

**单实例保护**:
- 文件锁防止多进程并发
- 同一微信号同一时间只能一个进程

---

## 8. 测试与验证

### 8.1 测试策略

**三层测试**:

| 层级 | 类型 | 何时写 | 验证方式 |
|------|------|--------|---------|
| 1 | 单元测试 | 纯逻辑必写 | `mvn test` |
| 2 | 集成测试 | 可选 | `@EnabledIfEnvironmentVariable` |
| 3 | 手测清单 | 交互必写 | 人工逐条验证 |

**测试命令**:
```bash
mvn test -Pquick                    # 常规回归
mvn test -Pphase16-smoke            # TUI 冒烟
mvn test -Dtest=XxxTest             # 单个测试类
mvn test -DskipTests=false          # 全量回归
```

### 8.2 Golden Set 测试

**代码搜索 Golden Set**:
- 预定义典型查询场景
- 验证 `glob_files` / `grep_code` 准确性
- 回归测试防止搜索能力退化

**测试文件**: `CodeSearchGoldenSetTest.java`

### 8.3 手测清单示例

**ReAct 模式验证**:
- [ ] 简单问答正常响应
- [ ] 文件读写工具调用
- [ ] 命令执行工具调用
- [ ] 并行工具调用(同时调用 3+ 工具)
- [ ] 错误处理(工具调用失败)

**Plan 模式验证**:
- [ ] 复杂任务生成 DAG 计划
- [ ] 计划展示与用户确认
- [ ] 按依赖顺序执行
- [ ] 并行执行独立任务
- [ ] 失败任务标记与继续

**Multi-Agent 验证**:
- [ ] Planner 拆解任务
- [ ] Worker 并行执行
- [ ] Reviewer 审查质量
- [ ] 审查不通过重试
- [ ] 最终结果汇总

---

## 9. 部署与运维

### 9.1 本地开发环境

**依赖**:
```bash
# 必需
Java 17+
Maven 3.8+

# 可选
ripgrep (grep_code 优先使用)
Ollama + nomic-embed-text (RAG 本地向量化)
```

**配置**:
```bash
# 1. 复制环境变量模板
cp .env.example .env

# 2. 配置至少一个 API Key
# GLM_API_KEY=your-key
# DEEPSEEK_API_KEY=your-key
# STEP_API_KEY=your-key

# 3. 构建
mvn clean package

# 4. 运行
java -jar target/paicli-1.0-SNAPSHOT.jar
```

### 9.2 Runtime API 部署

**独立进程模式**:
```bash
# 启动 Runtime API
java -jar target/paicli-1.0-SNAPSHOT.jar --runtime-api

# 配置端口(默认 8080)
java -Dpaicli.runtime.api.port=9000 -jar target/paicli-1.0-SNAPSHOT.jar --runtime-api
```

**Docker 部署**:
```dockerfile
FROM openjdk:17-slim
COPY target/paicli-1.0-SNAPSHOT.jar /app.jar
EXPOSE 8080
CMD ["java", "-jar", "/app.jar", "--runtime-api"]
```

### 9.3 微信通道部署

**daemon 模式**:
```bash
# 1. 绑定账号
java -jar target/paicli-1.0-SNAPSHOT.jar wechat setup

# 2. 启动 daemon
java -jar target/paicli-1.0-SNAPSHOT.jar wechat start

# 3. 自动启动(可选)
export PAICLI_WECHAT_AUTOSTART=true
java -jar target/paicli-1.0-SNAPSHOT.jar
```

**生产建议**:
- 使用 systemd/supervisor 管理进程
- 配置日志轮转
- 监控进程存活
- 文件锁自动清理

---

## 10. 常见问题

### 10.1 如何选择合适的执行模式?

| 场景 | 推荐模式 | 原因 |
|------|---------|------|
| 简单查询和修改 | ReAct | 快速灵活 |
| 多步骤有依赖 | Plan | 全局规划 |
| 需要质量把控 | Multi-Agent | 自动审查 |
| 实验性探索 | ReAct | 试错成本低 |

### 10.2 代码搜索找不到结果怎么办?

**排查步骤**:
1. 确认文件类型在搜索范围(不包含 `.git`, `target` 等)
2. 检查搜索关键词拼写
3. 尝试更宽泛的模糊搜索
4. 使用 RAG 语义搜索: `/search <自然语言描述>`
5. 手动 `glob_files` 确认文件存在

### 10.3 为什么 MCP 工具没有加载?

**排查步骤**:
1. `/mcp` 查看 server 状态
2. 检查配置文件路径: `~/.paicli/mcp.json` 或 `.paicli/mcp.json`
3. 验证环境变量(如 `STEP_API_KEY`)
4. 查看启动日志中的错误信息
5. 手动测试 MCP server 命令(如 `npx @paicli/chrome-devtools-mcp`)

### 10.4 上下文溢出怎么办?

**解决方案**:
1. `/compact` 手动压缩对话历史
2. `/clear` 清空当前会话重新开始
3. 长期记忆用 `/save` 保存关键信息
4. Plan 模式拆分大任务为小步骤
5. 切换更大上下文窗口的模型

### 10.5 工具调用被拒绝怎么办?

**检查顺序**:
1. PathGuard: 文件路径是否在项目根内?
2. CommandGuard: 命令是否在黑名单?
3. NetworkPolicy: URL 是否访问内网/loopback?
4. HITL: 是否启用了人工审批?(`/hitl` 查看状态)
5. 微信通道: 是否在白名单内?

---

## 11. 未来规划

### 11.1 已规划但未实现

- 容器/VM 沙箱隔离
- MCP OAuth 认证
- MCP sampling 协议
- MCP server 自动重启
- 浏览器会话持久化
- 图片 OCR 识别
- 语音输入输出

### 11.2 实验性功能

- LSP 诊断注入(Phase 17 MVP)
- 图片复制粘贴输入(Phase 21 MVP)
- 微信 iLink 通道(Phase 23 文本 MVP)

---

## 12. 参考资料

### 12.1 核心文档

- `AGENTS.md`: AI 协作总规则
- `README.md`: 项目介绍与快速开始
- `docs/specs/development-spec.md`: 工程实现规范；旧 `docs/03-development/development-guide.md` 暂作兼容细节参考
- `ROADMAP.md`: 演进路线图

### 12.2 源码入口

| 功能 | 入口文件 |
|------|---------|
| CLI 启动 | `com.paicli.cli.Main.java` |
| ReAct Agent | `com.paicli.agent.Agent.java` |
| Plan 模式 | `com.paicli.plan.PlanExecuteAgent.java` |
| Multi-Agent | `com.paicli.agent.AgentOrchestrator.java` |
| 工具注册 | `com.paicli.tool.ToolRegistry.java` |
| MCP 管理 | `com.paicli.mcp.McpServerManager.java` |

### 12.3 在线资源

- Model Context Protocol: https://modelcontextprotocol.io
- JLine 4 文档: https://github.com/jline/jline3
- Ollama 文档: https://ollama.com/docs

---

## 附录: 快速命令参考

```bash
# 启动相关
java -jar target/paicli-1.0-SNAPSHOT.jar              # 交互模式
java -jar target/paicli-1.0-SNAPSHOT.jar -p "任务"     # 无头一次性
java -jar target/paicli-1.0-SNAPSHOT.jar --continue   # 恢复会话
java -jar target/paicli-1.0-SNAPSHOT.jar --runtime-api # Runtime API

# 模式切换
/plan            # 进入规划模式
/team            # 进入多智能体模式
普通输入          # ReAct 模式(默认)

# 工具与配置
/model <name>    # 切换模型
/mcp             # 查看 MCP 状态
/skill list      # 查看技能列表
/hitl on         # 启用审批
/memory list     # 查看记忆

# 记忆管理
/save <事实>      # 保存长期记忆
/memory search   # 搜索记忆
/memory delete   # 删除记忆
/compact         # 手动压缩对话
/clear           # 清空会话

# 代码理解
/index           # 索引项目
/search <查询>   # 语义搜索
/graph <类名>    # 代码关系图

# 快照与回滚
/snapshot list   # 查看快照
/snapshot restore # 恢复快照

# 其他
/export          # 导出会话
/init            # 生成 PAI.md
/help            # 查看帮助
```

---

**文档版本**: v1.0  
**更新日期**: 2026-07-05  
**维护者**: PaiCLI 开发团队
