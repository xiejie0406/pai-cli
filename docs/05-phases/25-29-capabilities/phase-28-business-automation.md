# 第 28 期开发任务：业务自动化（Business Automation）

> **开工前必读**：`AGENTS.md` / `phase-25-information-retrieval.md`（同目录，电商检索基础）
>
> **核心定位**：本期让 PaiCLI 从"帮你找信息"升级到"自动执行业务任务"——定时监控、批量处理、规则触发。

---

## 1. 目标与产出物

**一句话目标**：让 PaiCLI 能够自动执行重复性业务任务，包括竞品价格监控、批量数据处理、定时报告推送。

### 用户场景

```
场景 1：电商竞品监控
用户："每天早上8点帮我监控竞品A的产品价格，有变化就通过微信告诉我"
→ 定时任务 + 爬取价格 + 对比历史 + 微信推送

场景 2：批量处理
用户："把这个文件夹里的100个产品描述文件，都翻译成英文，保存到 output/ 目录"
→ 批量读文件 → 逐个翻译 → 批量写文件 → TodoWrite 进度

场景 3：规则触发报警
用户："监控 app.log，如果1分钟内 ERROR 超过10次就告诉我"
→ 持续监控 + 规则判断 + 通知

场景 4：自动化报告
用户："每周五下午5点，自动汇总这周的销售数据发给我邮件"
→ 定时触发 + 数据读取 + 报告生成 + 邮件发送
```

### 最终交付

- [ ] 定时任务系统 `schedule_task`（cron 表达式，持久化跨会话）
- [ ] 批量处理工具 `batch_process`（文件夹级别操作，进度可见）
- [ ] 持续监控工具 `monitor_watch`（文件/URL 变化检测）
- [ ] 规则触发工具 `monitor_rule`（条件触发 + 通知）
- [ ] 业务自动化 system prompt（`/mode automation`）

**明确不做**：
- 不做分布式任务调度（单机 cron 足够 MVP）
- 不做任务失败重试策略复杂配置（简单重试3次即可）
- 不做跨机器的任务协调

---

## 2. 技术调研

### 2.1 定时任务方案

| 方案 | 技术 | 优点 | 缺点 |
|------|------|------|------|
| **方案 A（推荐）** | `ScheduledExecutorService` + SQLite 持久化 | 零依赖，跨重启持久 | 需自研调度逻辑 |
| 方案 B | Quartz Scheduler | 功能完整 | 引入新依赖，过重 |
| 方案 C | 系统 cron + `-p` 无头模式 | 最简单 | 依赖 Phase P0-2 完成 |

**推荐方案 A**：复用第 20 期已有的 `DurableTaskManager`（SQLite 持久化），扩展 cron 触发能力。

现有基础设施：
- `DurableTaskManager.java`：已有后台任务队列 + SQLite 持久化
- `/task` 命令：已有任务状态查看

只需扩展：定时触发逻辑 + `schedule_task` 工具暴露给 Agent 调用。

### 2.2 批量处理设计

```
batch_process(source_dir, pattern, task, output_dir)
↓
glob_files(source_dir, pattern) → 文件列表
↓
todo_write([文件名1, 文件名2, ...]) → 显示进度
↓
for each file:
  todo_update(id, "in_progress")
  执行 task（翻译/分析/转换）
  write_file(output_dir/filename, result)
  todo_update(id, "done")
↓
返回汇总：成功N个，失败M个
```

复用已有的 `todo_write` / `todo_update`（Phase 26），批量处理的进度可见性由此保证。

### 2.3 持续监控方案

| 监控目标 | 实现方式 | 轮询间隔 |
|---------|---------|---------|
| 文件变化 | Java `WatchService` | 实时（OS 事件） |
| URL 内容变化 | 定时 `web_fetch` + 哈希对比 | 可配置，默认 5 分钟 |
| 日志规则触发 | 定时读取文件尾部 + 正则匹配 | 可配置，默认 30 秒 |

监控结果通过**通知通道**发出——优先微信（已有），其次终端提示。

---

## 3. 模块拆分

```
改动范围（≤ 6 个文件）：

src/main/java/com/paicli/
├── task/
│   ├── DurableTaskManager.java   （修改：新增 cron 触发支持）
│   └── ScheduledTask.java        （新建：定时任务数据模型）
└── tool/
    └── ToolRegistry.java         （修改：新增 schedule_task / batch_process / monitor_watch）

src/main/resources/prompts/modes/
└── automation.md                 （新建：业务自动化 system prompt）
```

---

## 4. 实现步骤

### Day 1：定时任务工具 `schedule_task`

**目标**：Agent 能设置定时任务，重启后任务依然存在。

1. 新建 `ScheduledTask.java`：
   ```java
   public record ScheduledTask(
       String id,
       String cronExpr,      // "0 8 * * *" = 每天早8点
       String prompt,        // 到时间执行的 Agent prompt
       String notifyChannel, // "wechat" / "terminal"
       boolean enabled
   ) {}
   ```

2. 扩展 `DurableTaskManager`，新增 `scheduleTask` / `listScheduledTasks` / `cancelScheduledTask` 方法，用 SQLite 持久化。

3. 在 `ToolRegistry` 注册 `schedule_task`：
   ```java
   tools.put("schedule_task", new Tool(
       "schedule_task",
       "创建定时任务。cron_expr 使用标准5段 cron 表达式（如 '0 8 * * *' = 每天早8点）。",
       createParameters(
           new Param("name", "string", "任务名称", true),
           new Param("cron_expr", "string", "cron 表达式", true),
           new Param("prompt", "string", "到时间要执行的任务描述", true),
           new Param("notify", "string", "通知方式：wechat/terminal（默认terminal）", false)
       ),
       args -> scheduleTask(args)
   ));
   ```

**验收**：
- `schedule_task("早报", "0 8 * * *", "帮我总结今天的 AI 新闻", "wechat")` → 任务创建成功
- `/task` 命令 → 显示已创建的定时任务列表
- 等待触发时间 → 任务执行，结果通过微信推送

---

### Day 2：批量处理工具 `batch_process`

**目标**：`batch_process("docs/", "*.txt", "翻译成英文", "docs/en/")` 批量翻译100个文件。

1. 在 `ToolRegistry` 注册 `batch_process`：
   ```java
   tools.put("batch_process", new Tool(
       "batch_process",
       "批量处理文件夹中的文件。对每个匹配文件执行相同任务，显示实时进度。",
       createParameters(
           new Param("source_dir", "string", "源文件夹路径", true),
           new Param("pattern", "string", "文件匹配模式，如 *.txt", true),
           new Param("task", "string", "对每个文件执行的任务描述", true),
           new Param("output_dir", "string", "输出目录（可选）", false)
       ),
       args -> batchProcess(args)
   ));
   ```

2. `batchProcess` 实现：复用 `glob_files` 扫描文件列表，用 `todo_write` 写进度，逐文件处理，捕获每个文件的异常不中断整体。

**验收**：
- `batch_process("input/", "*.txt", "翻译成英文", "output/")` → 显示 TodoWrite 进度，逐个完成，输出目录有对应文件

---

### Day 3：持续监控工具 + automation.md

**目标**：`monitor_watch("https://jd.com/product/xxx", "5m")` 监控 URL 变化。

1. 注册 `monitor_watch` 工具：
   - 文件路径：用 Java `WatchService` 监听
   - URL：定时 `web_fetch` + MD5 哈希对比
   - 发现变化 → 触发通知

2. 注册 `monitor_rule` 工具：
   - 监控文件/URL + 正则规则 + 阈值
   - 满足条件 → 执行指定 Agent prompt

3. 新建 `automation.md` system prompt：
   ```markdown
   你是 PaiCLI 业务自动化助手，擅长：定时任务、批量处理、持续监控。
   
   ## 自动化任务规范
   - 设置定时任务前，确认 cron 表达式和通知方式
   - 批量处理前，先列出匹配文件数量，用户确认再执行
   - 监控任务启动后，告知用户如何取消（/task cancel <id>）
   - 长时间运行的批量任务使用 todo_write 实时展示进度
   ```

**验收**：
1. 定时任务到时间触发，微信收到通知
2. 批量100文件翻译，TodoWrite 逐步更新，全部完成后汇报
3. URL 监控发现变化，终端弹出提示

---

## 5. 文档联动

- [ ] `AGENTS.md`：新增 `schedule_task` / `batch_process` / `monitor_watch` 工具描述
- [ ] `README.md`：新增"业务自动化"章节
- [ ] `ROADMAP.md`：标记第 28 期完成
