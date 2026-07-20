# PaiCLI 阶段实现文档

> 兼容说明（2026-07-19）：本目录继续保存具体 Phase 和历史教程，正文未删除、未移动；Phase 的项目级角色、质量、状态和文档规则统一从 `../specs/README.md` 路由。

本目录集中存放按阶段编写的实现任务书、验收说明和早期阶段教程。阶段文档正文保持原样；目录只负责归档和导航。

阶段角色和交接见 `../specs/agent-governance.md`；DoR/DoD、证据和发布/回滚见 `../specs/quality-delivery-spec.md`。本目录的 Phase 文件只承载具体阶段的目标、技术决策、任务和案例，不重复定义项目级治理规则。

## 目录

| 目录 | 范围 | 内容 |
|---|---:|---|
| `01-09-foundation/` | 第 1-9 期 | ReAct、Plan、Memory、Multi-Agent、RAG、HITL、并行工具、联网、MCP 入门教程 |
| `10-24-platform/` | 第 10-24 期 | 浏览器、Skill、TUI、LSP、快照、Prompt、Runtime API、图片、微信和命令治理 |
| `25-29-capabilities/` | 第 25-29 期 | 信息检索、研究型产品、生产力、通信、业务自动化、数据分析 |
| `30-47-manufacturing/` | 第 30-47 期 | 制造业 AI 工作台、报价、排产、BI、飞书与 RPA 路线 |

## 使用规则

- 阶段文档是实施任务书或历史教程，不等于代码已经交付；实际状态以代码、测试和验收证据为准。
- 第 30-47 期属于规划中的制造业 AI 工作台主线，具体路线见 `docs/00-product/paicli-manufacturing-ai-workbench-roadmap-30-47.md`。
- 阶段编号与文件名保持稳定；新增阶段文档放入对应范围目录，不再直接放在 `docs/` 根目录。
- 阶段文档引用的代码、测试和产品文档可以位于其他规范目录，但不要把同一阶段文档复制到多个目录。
