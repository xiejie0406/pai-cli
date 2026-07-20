# 第 29 期开发任务：数据分析能力（Data Analysis）

> **开工前必读**：`AGENTS.md` / `phase-26-productivity.md`（同目录，analyze_data 基础）
>
> **核心定位**：本期让 PaiCLI 能处理结构化数据——Excel/CSV 深度分析、SQL 数据库查询、数据可视化输出。

---

## 1. 目标与产出物

**一句话目标**：让 PaiCLI 能读写 Excel、查询数据库、生成图表，成为数据工程师和运营人员的得力助手。

### 用户场景

```
场景 1：Excel 分析
用户："帮我分析这份 sales.xlsx，按月统计销售额，找出最高的3个月"
→ 读取 Excel → 统计计算 → 表格 + 结论

场景 2：数据库查询
用户："查一下数据库里上个月活跃用户数"
→ 连接 MySQL → 执行 SQL → 格式化返回

场景 3：数据可视化
用户："把这份销售数据画成折线图"
→ 读数据 → 生成 HTML 图表（ECharts）→ 本地打开

场景 4：数据清洗
用户："帮我清洗这份 CSV，去掉空行、统一日期格式"
→ 读取 → 清洗逻辑 → 写回新文件
```

### 最终交付

- [ ] Excel/XLSX 读写工具 `read_excel` / `write_excel`（Apache POI）
- [ ] 数据库查询 MCP 接入（SQLite MCP + MySQL MCP）
- [ ] 数据可视化生成工具 `generate_chart`（输出 ECharts HTML）
- [ ] 数据清洗工具 `clean_data`（去重/去空/格式规范化）
- [ ] 数据分析 system prompt（`/mode data`）

**明确不做**：
- 不做实时数据流分析（批处理已够 MVP）
- 不做机器学习模型训练（调用 LLM 即可）
- 不做 BI 平台集成（Tableau/Power BI）
- 不做 Excel 复杂公式和宏的执行

---

## 2. 技术调研

### 2.1 Excel 处理方案

| 方案 | 技术 | 优点 | 缺点 |
|------|------|------|------|
| **方案 A（推荐）** | Apache POI（Java） | 纯 Java，功能完整 | 依赖较大（~10MB） |
| 方案 B | execute_command + Python openpyxl | 零新依赖 | 需要 Python 环境 |
| 方案 C | 先让用户转 CSV 再处理 | 最简单 | 体验差 |

**推荐方案 A**：Apache POI 是 Java 处理 Excel 的标准库，已被广泛验证。读取后转为内存表格，再送 LLM 分析。

**pom.xml 新增依赖**：
```xml
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.5</version>
</dependency>
```

### 2.2 数据库 MCP 接入

现成的 MCP Server，零自研成本：

| MCP Server | 数据库 | 安装方式 |
|-----------|--------|---------|
| `mcp-server-sqlite` | SQLite | `npm install -g @anthropic/mcp-server-sqlite` |
| `mcp-server-mysql` | MySQL/MariaDB | `pip install mcp-server-mysql` |
| `mcp-server-postgres` | PostgreSQL | `pip install mcp-server-postgres` |

接入后 Agent 直接调 `mcp__sqlite__query("SELECT ...")` / `mcp__mysql__query(...)` 即可。

**安全注意**：
- 数据库 MCP 默认只读（SELECT），不开放 INSERT/UPDATE/DELETE
- 连接字符串通过环境变量传入，不硬编码
- 查询结果超过 100 行自动截断提示

### 2.3 数据可视化方案

不引入任何 Python 可视化库。方案：

```
generate_chart(data, chart_type, title)
↓
根据 data 构建 ECharts option JSON
↓
嵌入 HTML 模板（内联 ECharts CDN）
↓
write_file("chart_xxx.html", html)
↓
execute_command("start chart_xxx.html")  // Windows 打开默认浏览器
```

ECharts 是纯前端库，生成 HTML 文件后浏览器打开即可，零后端依赖。支持：折线图、柱状图、饼图、散点图。

---

## 3. 模块拆分

```
改动范围（≤ 6 个文件）：

pom.xml                              （修改：新增 Apache POI 依赖）

src/main/java/com/paicli/tool/
└── ToolRegistry.java                （修改：新增 read_excel/write_excel/generate_chart/clean_data）

src/main/java/com/paicli/data/
├── ExcelReader.java                 （新建：Excel 读取，转为 List<Map<String,String>>）
├── ExcelWriter.java                 （新建：将数据写入 Excel）
└── ChartGenerator.java              （新建：生成 ECharts HTML）

src/main/resources/prompts/modes/
└── data.md                          （新建：数据分析 system prompt）
```

---

## 4. 实现步骤

### Day 1：Excel 读写工具

**目标**：`read_excel("sales.xlsx")` 返回结构化表格数据。

1. 新建 `ExcelReader.java`：
   ```java
   public class ExcelReader {
       /**
        * 读取 Excel 第一个 Sheet，返回表头 + 数据行
        * 超过500行时返回前500行 + 统计摘要
        */
       public ExcelTable read(Path path) throws IOException {
           try (Workbook wb = WorkbookFactory.create(path.toFile())) {
               Sheet sheet = wb.getSheetAt(0);
               // 读取表头
               // 读取数据行（最多500行）
               // 超出时返回摘要：总行数、各列类型统计
           }
       }
   }
   ```

2. 在 `ToolRegistry` 注册 `read_excel`：
   - 返回格式：Markdown 表格（≤20列×50行）+ 行列统计摘要
   - 超大文件：返回前20行 + "共 N 行，建议用 analyze_data 指定分析任务"

3. 新建 `ExcelWriter.java`，注册 `write_excel`：接收 Markdown 表格文本，解析后写入 xlsx。

**验收**：
- `read_excel("sales.xlsx")` → 返回 Markdown 表格，含行列统计
- `write_excel("output.xlsx", "| 月份 | 销售额 |\n| 1月 | 100 |")` → 生成 Excel 文件

---

### Day 2：数据可视化工具

**目标**：`generate_chart(data, "bar", "月销售额")` 生成 HTML 图表。

1. 新建 `ChartGenerator.java`：
   ```java
   public class ChartGenerator {
       // ECharts HTML 模板（内联 CDN）
       private static final String TEMPLATE = """
           <!DOCTYPE html><html><head>
           <script src="https://cdn.jsdelivr.net/npm/echarts@5/dist/echarts.min.js"></script>
           </head><body>
           <div id="chart" style="width:900px;height:500px;"></div>
           <script>
           var chart = echarts.init(document.getElementById('chart'));
           chart.setOption(%s);
           </script></body></html>
           """;
       
       public String generate(List<String> labels, List<Number> values,
                              String type, String title) {
           // 构建 ECharts option JSON
           // type: bar/line/pie/scatter
       }
   }
   ```

2. 注册 `generate_chart` 工具，写出 HTML 文件并自动打开浏览器（`execute_command("start " + path)`）。

**验收**：
- `generate_chart([1月,2月,3月], [100,150,120], "line", "月销售趋势")` → 浏览器打开折线图

---

### Day 3：数据库 MCP 接入 + data.md

**目标**：配置好后，Agent 能查询本地 SQLite 和远程 MySQL。

1. 编写 `docs/mcp-database-setup.md`，指导用户配置：
   ```json
   "sqlite": {
     "command": "npx",
     "args": ["-y", "@anthropic/mcp-server-sqlite", "${DB_SQLITE_PATH}"]
   },
   "mysql": {
     "command": "uvx",
     "args": ["mcp-server-mysql"],
     "env": { "MYSQL_URL": "${MYSQL_URL}" }
   }
   ```

2. 新建 `src/main/resources/prompts/modes/data.md`：
   ```markdown
   你是 PaiCLI 数据分析助手，擅长 Excel 分析、数据库查询、图表生成。
   
   ## 数据分析流程
   1. 先用 read_excel 或 mcp__sqlite__query 获取数据
   2. 分析前展示数据预览（前5行），确认数据格式
   3. 复杂分析用 analyze_data，简单统计直接计算
   4. 结果用 generate_chart 可视化时，先问用户想要什么图表类型
   
   ## SQL 查询规范
   - 默认只执行 SELECT，不主动修改数据
   - 返回超过20行时，只展示前20行 + 总数
   - 涉及敏感数据（手机号/身份证）自动脱敏显示
   ```

**验收**：
1. `/mode data` → 切换数据分析模式
2. "查数据库里上个月活跃用户" → Agent 调 MySQL MCP → 返回结果
3. "帮我画这份数据的柱状图" → 生成 HTML，浏览器自动打开

---

### Day 4：数据清洗 + 端到端联调

1. 注册 `clean_data` 工具：
   - 去空行、去重、统一日期格式（`yyyy-MM-dd`）、去除首尾空格
   - 返回：原始行数 / 清洗后行数 / 变更说明

2. 端到端联调场景：
   - 读 Excel → 分析 → 生成图表的完整链路
   - 数据库查询 → analyze_data 深度分析 → 报告生成的链路

**手测清单**：
1. `read_excel("sales.xlsx")` → Markdown 表格，含摘要
2. `generate_chart([...], "bar", "标题")` → 浏览器打开柱状图
3. `mcp__sqlite__query("SELECT ...")` → 返回格式化结果
4. `clean_data("dirty.csv")` → 返回清洗报告 + 输出文件
5. 完整链路：读 Excel → 分析 → 画图 → 全程 TodoWrite 进度

---

## 5. 文档联动

- [ ] `AGENTS.md`：新增 `read_excel` / `generate_chart` / `clean_data` 工具描述，数据库 MCP 配置说明
- [ ] `README.md`：新增"数据分析"能力章节
- [ ] `ROADMAP.md`：标记第 29 期完成
- [ ] `.env.example`：新增 `MYSQL_URL` / `DB_SQLITE_PATH` 条目
