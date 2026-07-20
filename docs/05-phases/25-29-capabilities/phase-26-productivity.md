# 第 26 期开发任务：生产力能力（Productivity）

> **开工前必读**：`AGENTS.md` / `phase-25-information-retrieval.md`（同目录，第 25 期需先完成）
>
> **执行原则**：Day 顺序推进，每日验收后再进入下一日。

---

## 1. 目标与产出物

**一句话目标**：让 PaiCLI 能够帮用户生成文档、分析数据、撰写报告、执行翻译，成为真正的生产力助手。

### 用户场景

```
场景 1：文档生成
用户："帮我根据这份代码生成一份 API 文档"
用户："帮我把这个需求文档转成 Markdown 格式"

场景 2：数据分析
用户："这是一份 CSV 销售数据，帮我分析各省的销量分布"
用户："帮我统计这个日志文件里每种错误出现的次数"

场景 3：报告撰写
用户："帮我写一份关于电动牙刷市场的竞品分析报告"
用户："把刚才检索到的信息整理成一份 Word 风格的报告"

场景 4：翻译
用户："把这份英文技术文档翻译成中文"
用户："翻译这段 Python 注释"
```

### 最终交付

- [ ] CSV/JSON/文本数据分析工具 `analyze_data`
- [ ] 文档模板生成工具 `generate_doc`（Markdown / 报告 / API 文档）
- [ ] 多语言翻译工具 `translate`（复用现有 LLM，无需额外 API）
- [ ] 文件格式转换：纯文本/CSV/Markdown 互转（不依赖 Office）
- [ ] TodoWrite 任务清单可视化（本期最重要的体验升级）
- [ ] `assistant` 模式 system prompt 增强生产力指引

**明确不做**：
- 不做 Word/Excel 文件的读写（需要额外依赖库，留给 Phase 29）
- 不做 PDF 生成（依赖复杂，留后期）
- 不做在线协作（非 CLI 场景）

---

## 2. 技术调研

### 2.1 数据分析能力评估

| 需求 | 现有能力 | 方案 |
|------|---------|------|
| 读取 CSV 文件 | `read_file` 可读，但无结构化解析 | 新增 `analyze_data` 工具，内置 CSV 解析 |
| 统计计算 | 无 | 用 Java 的 `java.util.stream` + `execute_command python` 双路线 |
| 日志分析 | `grep_code` 可统计，但输出不结构化 | `analyze_data` 支持日志模式 |
| 大文件（>2000行） | `read_file` 有行数限制 | `analyze_data` 分块读取，汇总统计 |

**推荐路线**：`analyze_data(path, task)` 工具——对小文件（<5MB）用 Java 内置解析；对复杂分析任务，构造 Python 脚本通过 `execute_command` 执行，返回结果。

### 2.2 TodoWrite 设计（体验升级核心）

Claude Code 的 TodoWrite 让 Agent 主动维护任务清单，用户实时看到进度。实现方案：

```
Agent 在 system prompt 中被指示：
"接到多步骤任务时，先调用 todo_write 写任务清单，
每完成一步调用 todo_update 更新状态"

展示效果（在终端渲染）：
📋 当前任务：竞品分析报告
✅ 搜索京东电动牙刷 TOP10
✅ 抓取商品详情
⏳ 分析价格区间分布
⬜ 生成报告草稿
⬜ 导出 Markdown 文件
```

**实现路径**：在 `ToolRegistry` 新增 `todo_write` / `todo_update` / `todo_read` 三个工具，存储在内存（`Agent` 生命周期内有效），`Renderer` 渲染时在对话流中插入进度卡片。

### 2.3 翻译能力

翻译**不需要新工具**，直接复用现有 LLM：
- `translate` 工具实质上是把文本 + 目标语言组成 prompt，发给 LLM
- 优势：能处理专业术语、代码注释、文档格式保留
- 对大文本（>4000 字）分段翻译后合并

---

## 3. 模块拆分

```
改动范围（≤ 7 个文件）：

src/main/java/com/paicli/tool/
├── ToolRegistry.java          （修改：新增 analyze_data / todo_write / todo_update / todo_read / translate）
└── TodoStore.java             （新建：内存 Todo 清单存储）

src/main/java/com/paicli/render/
└── Renderer.java              （修改：新增 renderTodoCard 方法）

src/main/resources/prompts/
└── modes/assistant.md         （修改：增加生产力任务指引 + TodoWrite 使用说明）
```

---

## 4. 实现步骤

### Day 1：TodoWrite 任务清单

**目标**：Agent 能主动写清单，用户看到实时进度。

1. 新建 `TodoStore.java`：
   ```java
   // 内存存储，Agent 实例生命周期内有效
   public class TodoStore {
       public enum Status { PENDING, IN_PROGRESS, DONE }
       public record TodoItem(String id, String title, Status status) {}
       
       private final List<TodoItem> items = new ArrayList<>();
       
       public void write(List<String> tasks) { /* 初始化清单 */ }
       public void update(String id, Status status) { /* 更新单条 */ }
       public List<TodoItem> getAll() { return Collections.unmodifiableList(items); }
   }
   ```

2. 在 `ToolRegistry` 中注册三个工具：
   - `todo_write(tasks: string[])` — 写入任务清单（替换已有清单）
   - `todo_update(id: string, status: "in_progress"|"done")` — 更新状态
   - `todo_read()` — 读取当前清单（Agent 自检进度用）

3. 在 `Renderer` 中新增 `renderTodoCard(List<TodoItem>)`，每次 `todo_update` 调用后触发渲染。

4. 在 `assistant.md` 中加入 TodoWrite 使用指引：
   ```markdown
   ## 多步骤任务规范
   接到需要3步以上的任务时：
   1. 先调用 todo_write 写出所有子任务
   2. 开始每个子任务前调用 todo_update(id, "in_progress")
   3. 完成后调用 todo_update(id, "done")
   不要等全部完成再更新，实时更新让用户看到进度。
   ```

**验收**：
- 用户说"帮我分析这份数据，然后写一份报告" → Agent 先显示任务清单，逐步更新进度

---

### Day 2：数据分析工具

**目标**：`analyze_data("sales.csv", "统计各省销量，找出TOP3")` 返回分析结果。

1. 在 `ToolRegistry` 中注册 `analyze_data`：
   ```java
   tools.put("analyze_data", new Tool(
       "analyze_data",
       "分析文本/CSV/日志文件。task 用自然语言描述分析目标。",
       createParameters(
           new Param("path", "string", "文件路径", true),
           new Param("task", "string", "分析任务描述", true),
           new Param("format", "string", "输出格式：table/list/summary（默认table）", false)
       ),
       args -> analyzeData(args)
   ));
   ```

2. `analyzeData` 实现逻辑：
   - 文件 ≤ 500 行：整文件读入，构造 LLM prompt（`"以下是数据：\n{content}\n\n任务：{task}\n返回{format}格式"`）
   - 文件 > 500 行：先用 Java stream 做基础统计（行数、列名、空值率），再抽样 100 行送 LLM 分析
   - CSV 自动检测分隔符（逗号/制表符/分号）

**验收**：
- `analyze_data("test.csv", "统计各列均值")` → 返回 Markdown 表格
- `analyze_data("app.log", "统计 ERROR 出现次数按小时分布")` → 返回按小时的错误分布

---

### Day 3：翻译工具 + 文档生成

**目标**：`translate("Hello world", "中文")` 返回翻译结果。

1. 在 `ToolRegistry` 中注册 `translate`：
   ```java
   tools.put("translate", new Tool(
       "translate",
       "翻译文本。支持中英日韩等主流语言，保留代码块和 Markdown 格式。",
       createParameters(
           new Param("text", "string", "要翻译的文本", true),
           new Param("target_lang", "string", "目标语言，如：中文、English、日本語", true),
           new Param("style", "string", "翻译风格：technical/casual/formal（默认technical）", false)
       ),
       args -> translateText(args)
   ));
   ```

2. `translateText` 构造 LLM prompt：
   ```
   "请将以下内容翻译成{target_lang}，保持{style}风格。
   - 代码块保持原样，只翻译注释和文字说明
   - 专业术语保留英文原名（括号内加中文解释）
   - 保持 Markdown 格式不变
   
   原文：{text}"
   ```

3. 大文本（> 2000 字）：按段落分批翻译，用 `todo_write` 展示进度

**验收**：
- `translate` 英文技术文档 → 中文，代码块不变
- 大文档翻译 → 显示 TodoWrite 进度

---

### Day 4：集成联调

联调所有功能并补全 assistant.md 生产力指引。

**手测清单**：
1. 多步骤任务 → Agent 显示 TodoWrite 清单，逐步更新 → 验收：清单可见且实时更新
2. `analyze_data("sales.csv", "找销量前3省份")` → 返回表格 → 验收：格式正确
3. "翻译这段英文说明" → Agent 调 `translate` → 返回中文，格式保留 → 验收：专业术语保留
4. "帮我写一份电动牙刷竞品分析报告" → Agent 先写 Todo 清单，依次：搜索→分析→生成报告 → 验收：完整流程

---

## 5. 文档联动

- [ ] `AGENTS.md`：新增 `todo_write` / `todo_update` / `analyze_data` / `translate` 工具描述
- [ ] `README.md`：新增"生产力"能力章节
- [ ] `ROADMAP.md`：标记第 26 期为已完成
