# PaiCLI 规范中心

> 状态：Draft  
> owner：项目负责人维护规范批准；各主题 owner 维护对应 Spec。  
> 更新时间：2026-07-19  
> 目录结构决策：Approved；各主题正文待用户逐份验收后转为 `Approved`。

`docs/specs/` 是 PaiCLI 项目级规范的唯一目录。根 `AGENTS.md` 保留为 Agent 自动发现的精简入口；产品文档、具体设计、Phase、开发记录、测试记录和参考资料不在这里冒充项目规范。

## 1. 规范文件

| 文件 | 唯一职责 | 什么时候必读 |
|---|---|---|
| `agent-governance.md` | 六个角色模式、澄清门禁、生命周期、交接、授权和事实边界 | 开始任何需求、设计、开发、验收或交付任务 |
| `product-spec.md` | 调研、竞品/案例、PRD、用户旅程、原型和产品评审 | 新业务、新产品、重大流程或范围变更 |
| `architecture-spec.md` | C4、模块边界、数据/API 契约、状态、时序、安全和回滚设计 | 跨模块、接口、数据、权限、异步或外部集成变更 |
| `feature-spec.md` | 单功能规格、字段、AC、状态、追溯和轻量例外 | 新功能开工、变更需求或补规格 |
| `development-spec.md` | Java、Agent、Runtime、Frontend、工具、MCP、RAG、TUI 和安全实现规则 | 修改源码、配置、Mock 或实现文档 |
| `quality-delivery-spec.md` | 测试授权、验收授权、DoR/DoD、证据、发布、回滚和 Git 门禁 | 测试、验收、状态更新、发布或提交 |
| `documentation-spec.md` | 文档分类、状态、命名、开发记录、参考资料、迁移和删除保护 | 新增、整理、移动、归档或删除文档 |

## 2. 信息优先级

发生冲突时按以下顺序判断：

```text
系统/开发者指令与用户当前明确要求
  -> 当前代码实际行为（只证明“现在是什么”）
  -> 根 AGENTS.md 项目级硬规则
  -> docs/specs/ 中已批准的主题 Spec
  -> 已批准的功能 Spec、PRD、设计和决策记录
  -> Phase、开发记录、测试/验收记录
  -> README、ROADMAP
  -> 参考资料、历史文档和归档内容
```

代码事实不能替代产品和架构决策；参考资料、原型、sample-data、截图、演示或 Git commit 不能单独证明能力已交付。

## 3. 规范与项目产物分离

目标目录结构：

```text
docs/
├── specs/                 项目级规范唯一入口
├── product/               具体 PRD、用户旅程和原型（目标目录，尚未迁移）
├── designs/               具体功能的架构、数据和接口设计（目标目录，尚未迁移）
├── phases/                实施任务书（目标目录，尚未迁移）
├── development-records/   实时开发记录（目标目录，尚未迁移）
├── reference-materials/   非规范参考资料（目标目录，尚未迁移）
└── research/              调研证据和来源
```

当前仍保留 `docs/00-product/`、`docs/01-design/`、`docs/02-specs/`、`docs/03-development/`、`docs/04-testing/`、`docs/05-phases/`、`docs/06-development-records/` 和 `docs/07-reference-materials/` 等兼容路径。它们尚未删除或移动；完成新 Spec 验收后，再提供逐文件迁移和删除清单供用户二次确认。

## 4. 状态规则

规范和活跃项目文档只能使用：

- `Draft`：仍在讨论，不能作为编码或发布授权。
- `Approved`：内容和责任边界已经批准，可作为阶段输入。
- `Implementing`：正在按已批准范围实施，不能宣称交付。
- `Verified`：代码、适用测试、代码审查、手测/业务验收和限制证据齐备。
- `Superseded`：已被后续文件替代，必须保留替代链接和原因。

规范批准、测试授权、验收授权、发布授权和 Git 授权相互独立，不能互相推导。

## 5. 变更规范的流程

1. 先说明要解决的冲突、影响的主题 Spec、现有证据和非目标。
2. 关键目标、范围、权限、安全、外部副作用或兼容性不清楚时先询问。
3. 修改唯一职责所属的主题 Spec，不在多个文件复制同一条规则。
4. 更新 `AGENTS.md` 路由以及受影响的模板、记录或索引。
5. 只读检查路径、交叉引用和差异；测试或验收必须另行说明范围并获得授权。
6. 用户验收后记录批准日期、确认人和状态变化。
7. 删除或迁移旧文件前提供清单，并再次获得明确确认。

## 6. 兼容入口映射

| 旧入口（暂时保留） | 新规范事实源 |
|---|---|
| `docs/superpowers/specs/2026-07-19-agent-roles-and-delivery-governance.md` | `docs/specs/agent-governance.md` |
| `docs/00-product/product-process.md`、`docs/00-product/README.md` 中的规则 | `docs/specs/product-spec.md` |
| `docs/research/README.md` 中的调研规则 | `docs/specs/product-spec.md` |
| `docs/01-design/architecture-template.md` | `docs/specs/architecture-spec.md` |
| `docs/02-specs/feature-spec-template.md` | `docs/specs/feature-spec.md` |
| `docs/03-development/development-guide.md` | `docs/specs/development-spec.md` |
| `docs/04-testing/test-strategy.md` | `docs/specs/quality-delivery-spec.md` |
| `docs/05-phases/README.md`、`docs/06-development-records/README.md`、`docs/07-reference-materials/README.md` 中的目录规则 | `docs/specs/documentation-spec.md` |
