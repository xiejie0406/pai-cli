# 参考资料目录

> 兼容说明（2026-07-19）：本文件继续承担当前目录的资料索引，正文未删除、未移动；通用文档分类、来源和迁移规则正在统一收口到 `../specs/documentation-spec.md`（`Draft`）。

> 目录状态：Draft  
> 责任边界：资料收集者维护来源和适用范围；产品、架构、开发和质量 owner 决定是否采纳。  
> 本目录保存非规范性的背景、对标、外部案例和辅助说明，不能覆盖当前代码、`AGENTS.md`、已批准 Spec 或专题规范。

## 1. 本目录负责什么

适合放入本目录的内容：

- 外部项目、竞品、论文、官方文档和行业案例的阅读笔记。
- Claude Code、Codex、DeepSeek TUI 等对标资料和差距分析。
- 第三方协议、SDK、浏览器、MCP、部署和工具链的辅助说明。
- 非项目事实源的示例、摘录、术语表和背景材料。

不应放入本目录的内容：

- 产品调研证据和竞品比较矩阵：继续放 `docs/research/` 与 `docs/00-product/`。
- 当前实现的权威行为说明：继续放 `docs/reference/agents-reference.md` 或相应专题文档。
- 产品需求、架构契约、Feature Spec、开发规范和测试门禁。
- 实际开发过程、命令结果和验收证据：放 `docs/06-development-records/`。

## 2. 建议分类

资料首次实际进入时再创建相应子目录，避免空目录和无意义层级：

```text
docs/07-reference-materials/
├── project/       项目内部辅助说明，但不是当前行为唯一事实源
├── external/      外部官方文档、协议、SDK 和案例笔记
├── benchmarks/    竞品、框架、产品和工程能力对标
└── examples/      可复用示例和非生产样例
```

## 3. 最低资料字段

每份资料至少声明：

```markdown
> 资料类型：project / external / benchmark / example
> 来源：<URL、仓库、书籍、文件或访谈>
> 获取日期：YYYY-MM-DD
> 维护人：<owner>
> 适用范围：<用于什么判断>
> 非适用范围：<不能证明什么>
> 许可与引用限制：<如适用>
> 关联决策/Spec：<如已被采用>
```

引用资料时必须区分原始事实、资料作者观点和本项目推断。外部案例、竞品宣传、截图或模型生成内容不能单独证明本项目需求成立或能力已交付。

## 4. 当前迁移边界

以下现有目录可能包含参考资料，但本轮不移动：

- `docs/analysis/`：差距分析、对标和评测要求。
- `docs/codex-modes/`：Codex 工作模式和使用场景资料。
- `docs/reference/browser-use-claude-code-integration.md`：浏览器集成辅助说明。
- `docs/reference/mcp-implementation.md`：MCP 实现参考。

`docs/reference/agents-reference.md` 当前承担 PaiCLI 详细行为的权威参考入口，不应未经设计直接迁入本目录。

迁移现有文件前必须先给出：原路径、目标路径、资料类别、链接更新范围、语义是否变化和回滚方式，并取得用户确认。
