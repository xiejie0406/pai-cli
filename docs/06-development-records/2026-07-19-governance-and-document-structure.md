# 研发治理与文档分层调整开发记录

> 状态：Implementing  
> owner：项目负责人负责最终决策；Agent 负责只读审计、文档整理和差异说明。  
> 主模式：架构设计与实施计划  
> 更新时间：2026-07-19  
> 代码基线：`main` / `c1336c7`；业务源码未修改。  
> 关联：`AGENTS.md`、`docs/superpowers/specs/2026-07-19-agent-roles-and-delivery-governance.md`、`docs/project-structure-guide.md`

## 目标与非目标

目标：

- 审计 PaiCLI 实际进度，区分源码、待验收能力和规划资产。
- 建立角色、生命周期、DoR/DoD、证据和发布/提交门禁。
- 将规范、Phase 任务书、开发实时记录和参考资料分开归档。

非目标：

- 不修改业务代码。
- 不编译、测试、启动服务、发布、提交或推送。
- 未经用户确认不删除、归档或移动历史文档。

## 已知事实、假设与待确认项

- 第 1-23 期平台能力有源码依据；第 24 期四项核心能力已进源码，仍待统一验收和文档回补。
- 第 25-29 期存在任务书，但没有统一的已交付证据。
- 第 30-47 期是制造业 AI 工作台规划资产，业务代码尚未实现。
- 当前工作区存在“旧路径删除 + 新路径新增”的文档重排；多数文件有新位置，两个历史 HTML 原型没有找到新位置。
- 文档移动、历史路径删除以及两个 HTML 原型的处置仍待用户确认。

## 实时记录

### 2026-07-19：项目进度与文档审计

- 动作：只读检查 Git 基线、源码包、测试文件、README、ROADMAP、Phase 和制造业路线。
- 实际结果：确认平台底座源码完整度较高，制造业业务层仍是文档和 sample-data。
- 证据：源码位于 `src/main/java/com/paicli/`；制造业路线明确标记“已规划、未实现”。
- 未发生：未编译、未运行测试、未启动服务。

### 2026-07-19：角色与交付治理整理

- 动作：将角色速览放到 `AGENTS.md` 开头，形成六个主模式和完整治理 Spec。
- 实际结果：产品设计与原型合并；前端、后端和 Agent 编码合并；测试、代码审查与业务验收合并；发布和 Git 提交保留独立门禁。
- 证据：`AGENTS.md`、`docs/superpowers/specs/2026-07-19-agent-roles-and-delivery-governance.md`。
- 未发生：治理 Spec 尚未由用户验收为 `Approved`。

### 2026-07-19：开发记录与参考资料分层

- 动作：新增 `docs/06-development-records/` 和 `docs/07-reference-materials/`，定义各自唯一职责。
- 实际结果：规范回答“必须怎么做”，Phase 回答“准备怎么做”，开发记录回答“实际做了什么”，参考资料只提供非规范依据。
- 未发生：没有移动 `docs/analysis/`、`docs/codex-modes/`、`docs/reference/` 或其他历史文档。
- 下一步：形成现有文档迁移映射，由用户确认后再执行移动。

### 2026-07-19：统一规范中心

- 动作：按用户确认的方案建立 `docs/specs/`，将角色、产品、Feature、架构、开发、质量交付和文档治理拆成单一职责的主题 Spec。
- 实际结果：根 `AGENTS.md` 保留角色速览、强规则和路由；前后端/Agent 统一归入开发编码模式，产品定义与原型归入同一产品模式；测试、验收、发布和 Git 保持独立授权。
- 证据：`docs/specs/README.md` 及七份主题 Spec。
- 未发生：新 Spec 均保持 `Draft`，尚未由用户逐份验收为 `Approved`；未删除或移动旧规范正文。

### 2026-07-19：旧入口兼容与冲突收口

- 动作：更新 `AGENTS.md` 和项目结构索引的规范路由；在旧产品、设计、Feature、开发、质量、Phase、开发记录、参考资料和旧治理文件顶部增加兼容说明。
- 实际结果：旧正文继续保留，新规则不再要求在多个旧目录重复维护；根文件中的测试失败自动循环、手测只写 commit、静态 Demo 误伤现有 React 控制台等冲突已通过新规范和兼容说明收口。
- 证据：`AGENTS.md`、`.cursor/rules/no-proactive-build.mdc`、`docs/project-structure-guide.md` 和各旧入口顶部说明。
- 未发生：没有把任何旧文件标记为 `Superseded`，没有执行目录迁移、删除、Git 暂存或提交。

## 修改文件与差异

本轮文档分层新增或联动：

- `docs/specs/README.md`
- `docs/specs/agent-governance.md`
- `docs/specs/product-spec.md`
- `docs/specs/feature-spec.md`
- `docs/specs/architecture-spec.md`
- `docs/specs/development-spec.md`
- `docs/specs/quality-delivery-spec.md`
- `docs/specs/documentation-spec.md`
- `docs/06-development-records/README.md`
- `docs/06-development-records/2026-07-19-governance-and-document-structure.md`
- `docs/07-reference-materials/README.md`
- `AGENTS.md`
- `.cursor/rules/no-proactive-build.mdc`
- `docs/project-structure-guide.md`
- `docs/superpowers/specs/2026-07-19-agent-roles-and-delivery-governance.md`
- `docs/00-product/README.md`
- `docs/00-product/product-process.md`
- `docs/research/README.md`
- `docs/01-design/architecture-template.md`
- `docs/02-specs/feature-spec-template.md`
- `docs/03-development/development-guide.md`
- `docs/04-testing/test-strategy.md`
- `docs/05-phases/README.md`

## 测试、手测与验收状态

- 源码测试：未运行；本轮只修改文档，且用户未授权测试。
- 文档只读检查：已确认 `docs/specs/` 八个入口存在；静态检索已覆盖旧规范路由、关键治理词和目标目录说明；`git diff --check` 退出码为 0，仅报告 Windows 工作区的 LF/CRLF 提示。
- 未执行：没有编译、运行测试、启动服务、浏览器交互或业务验收；上述检查不属于运行测试或功能验证。
- 用户验收：未开始；验收范围和标准尚未单独确认。

## 风险、阻塞与恢复方案

- 风险：当前工作区已有大量文档路径重排，直接提交可能把未确认的旧路径删除一并带入。
- 控制：不执行 `git add`、`git commit` 或 `git push`；不继续移动历史文件。
- 恢复：新增目录和索引均为增量内容，不影响源码；历史文件保持当前工作区状态，等待用户决策。

## 角色交接

- 主模式：架构设计与实施计划
- 产物：统一规范中心、开发记录目录、参考资料目录、旧入口兼容路由和职责说明
- 待确认项：七份主题 Spec 的用户验收；旧编号规范目录、现有分析/参考/Codex 模式和临时资料的逐文件迁移/删除清单
- 下一模式：测试、代码审查与业务验收模式（仅在用户确认验收范围后进入）
- 交接结论：有条件通过；目录分层已建立，历史迁移未授权
