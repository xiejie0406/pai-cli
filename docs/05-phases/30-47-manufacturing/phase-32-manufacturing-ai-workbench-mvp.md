# 第 32 期开发任务：制造业 AI 业务工作台 MVP

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. 仓库根的 `AGENTS.md`、`docs/specs/feature-spec.md`、`docs/specs/architecture-spec.md` 与 `docs/specs/development-spec.md`
> 2. 第 30～31 期文档和总 PRD
> 3. `frontend/src/App.tsx`、`frontend/src/types/runtime.ts`
> 4. `RuntimeApiServer.java`、`RuntimeEvent.java` 和现有 SSE 测试
>
> **执行原则**：
> - 严格按 Day 1 → Day 5 推进，先冻结事件契约，再实现页面
> - 用户从 Case 完成业务任务，聊天只作为辅助输入，不作为第一信息架构
> - 复用现有 Runtime API/SSE，不建设第二套运行总线
> - Tool Trace、Artifact 预览和错误详情默认脱敏；路径访问继续受项目根限制

---

## 1. 目标与产出物

**目标**：把现有聊天 Console 升级为 Case 驱动的制造业 AI 工作台骨架，为报价、排产、BI 和飞书/RPA 提供统一业务入口、运行轨迹和治理面板。

最终交付：

- Case 列表、筛选、详情路由和当前阶段摘要
- 以业务对象为中心的页面 Shell：左侧 Case、中央任务区、右侧治理区、顶部状态
- Workflow step、Tool call、Error 和 Review 的实时/历史时间线
- Artifact 索引与 Markdown、JSON、CSV 安全预览
- Evidence、Risk、Review、Evaluation 五类统一面板骨架
- `loading`、`empty`、`failed`、`review_required`、`completed`、`disconnected` 完整状态
- SSE 断线重连、事件去重、乱序保护和历史补拉
- 窄屏/桌面手测清单，以及后续四个项目复用组件的接口说明

**明确不做**：

- 不实现拖拽工作流、通用 Pack 配置器、Prompt 编辑器、Tool 市场或独立安全控制台
- 不建设完整 ERP 模块页面，不在本期实现报价、排产、BI 的专用业务算法
- 不允许前端读取任意本地路径或显示完整工具参数、密钥、token 和超长正文
- 不移除现有聊天入口和 Runtime 会话功能；升级应可渐进启用
- 不为了页面状态另建 WebSocket 或第二套事件存储

---

## 2. 关键技术决策

### 2.1 在现有 RuntimeEvent 上扩展业务事件，而不是另建事件总线

建议的稳定业务事件：

```text
case.started
workflow.step.started / workflow.step.completed / workflow.step.failed
tool.started / tool.completed / tool.failed
artifact.created
risk.detected
review.requested / review.resolved
evaluation.completed
case.completed / case.failed
```

**为什么选该方案**：复用现有 SSE 序号、历史补拉和连接管理；前端可在一个 reducer 中重建运行状态；避免 Runtime 事件和业务事件出现时间顺序冲突。

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|----------|
| 新建业务 WebSocket | 增加协议、鉴权和重连复杂度，现有 SSE 已满足单向事件流 |
| 前端轮询数据库 | 实时性差且无法稳定还原工具执行顺序 |
| 只复用聊天文本消息 | 需要从自然语言猜测状态，不能可靠驱动 UI |

### 2.2 使用 Case-first 页面结构并保留 Chat 辅助入口

**为什么选该方案**：制造业用户首先关心询价、订单、计划和风险；Case 提供稳定上下文，聊天适合补充指令但不适合承载全部业务状态。

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|----------|
| 保持聊天框为首页 | 业务对象、待审批和产物需要用户自行从消息中寻找 |
| 完全移除聊天 | 会损失 PaiCLI 已有自然语言交互能力并破坏兼容性 |
| 每个项目独立应用 | 导航、事件、治理面板和样式会重复建设 |

### 2.3 Artifact 只索引项目根内受支持文件

Artifact 至少包含 `artifact_id`、`case_id`、`run_id`、`type`、`path`、`source_step`、`media_type`、`size`、`created_at` 和预览摘要。

**为什么选该方案**：产物是业务结果，需要可定位、可下载、可追溯；路径白名单和大小限制可避免任意文件读取与浏览器卡顿。

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|----------|
| 把完整文件内容写进 SSE | 大文件会挤占事件存储和前端内存，且增加敏感信息泄漏 |
| 允许任意绝对路径 | 绕过 PathGuard，存在读取项目外文件风险 |
| 只展示文件名 | 无法确认产物内容和来源，不利于验收 |

### 2.4 前端 reducer 以事件 ID 幂等归并

断线重连或历史补拉可能重复事件。Reducer 必须按事件 ID 去重，以序号校验连续性；发现缺口时补拉历史，不能静默跳过。

---

## 3. 模块拆分

```text
src/main/java/com/paicli/runtime/event/
├── BusinessEventType.java          稳定事件名和版本
├── BusinessEventPayload.java       公共 case/run/step 元数据
└── BusinessEventAdapter.java       现有 turn/message/tool 事件适配

src/main/java/com/paicli/artifact/
├── ArtifactMetadata.java           可对外暴露的产物元数据
├── ArtifactIndexService.java       登记、查询和 Case 关联
├── ArtifactPathPolicy.java         项目根、扩展名和大小校验
└── ArtifactPreviewService.java     Markdown/JSON/CSV 限量预览与脱敏

frontend/src/components/workbench/
├── WorkbenchShell.tsx              四区页面布局和路由出口
├── CaseList.tsx                    Case 搜索、筛选和选择
├── CaseSummary.tsx                 阶段、责任人、下一动作和业务摘要
├── RunTimeline.tsx                 Workflow/Tool/Error 实时轨迹
├── ArtifactPanel.tsx               产物列表、来源和预览
├── EvidencePanel.tsx               证据及引用关系
├── RiskPanel.tsx                   风险等级、原因和处理状态
├── ReviewPanel.tsx                 待审批与处理结果
└── EvaluationPanel.tsx             业务与技术评估卡

frontend/src/state/
└── businessEventReducer.ts         去重、乱序、断线恢复和状态归并

frontend/src/types/
└── business.ts                     Case、事件和治理对象共享类型
```

### 3.1 页面状态优先级

`failed/review_required` 高于普通运行态；`disconnected` 只描述连接，不覆盖已经完成的业务结果；没有数据时显示可行动的 empty state，不显示永久 spinner。

---

## 4. 实现步骤

### Day 1：业务事件契约与兼容适配

**目标**：后端能以稳定、可版本化、可回放的事件描述一次 Case 运行。

1. 定义事件名称、公共字段、每种 payload 的必填/可选字段和 schema 版本。
2. 建立 `turn.*`、`message.delta`、现有 tool event 到业务事件的适配规则。
3. 规定同一 run 内序号、时间戳、终态唯一性和重复事件处理。
4. 为参数和结果建立 preview 脱敏器，限制长度并屏蔽 key/token/PII。
5. 增加旧前端未知事件忽略策略，确保新增事件不破坏现有会话。

**验收**：`mvn test -Dtest=BusinessEventAdapterTest,BusinessEventRedactionTest -DskipTests=false` → 不少于 16 个用例通过，覆盖正常序列、失败序列、重复、乱序、未知事件和敏感字段。

### Day 2：Case Shell 与业务摘要

**目标**：用户打开 `RQ-001` 后，无需阅读聊天消息即可理解业务现状。

1. 新增工作台路由并保留现有聊天路由。
2. 实现 Case 列表的 loading、empty、error、搜索和状态筛选。
3. 实现 Case 摘要：询价要点、当前阶段、责任人、下一动作、关键金额/日期。
4. 建立桌面四区布局和窄屏抽屉/折叠顺序。
5. 页面刷新后从 API 恢复选中的 Case，不依赖仅存于内存的状态。

**验收**：启动开发环境后打开 `RQ-001` → 第一屏可见客户需求、当前阶段、下一动作和风险数量；刷新页面后仍能恢复；旧聊天入口仍可访问。

### Day 3：运行时间线、重连与失败定位

**目标**：实时展示运行过程，并在重复、断线或失败时保持确定状态。

1. 实现事件 reducer，按 event ID 去重、按序号归并并检测缺口。
2. 展示 workflow step、tool、耗时、状态、脱敏 preview 和错误摘要。
3. SSE 断线后使用 last event ID/序号恢复；缺口触发历史补拉。
4. 终态事件到达时结束 loading；失败时定位具体 step/tool。
5. 未知新事件只记录调试信息，不使页面崩溃。

**验收**：`mvn test -Dtest=RuntimeApiBusinessEventTest -DskipTests=false` → 不少于 10 个后端用例通过；手工注入重复、断线和 tool failure 后，时间线无重复且能结束 loading。

### Day 4：Artifact 与统一治理面板

**目标**：让业务结果、证据、风险、审批和评估均可从 Case 反查来源。

1. 实现 Artifact 登记和按 Case/run 查询，校验项目根、扩展名、大小和文件存在性。
2. 实现 Markdown、JSON、CSV 的截断预览和下载元数据；不在 SSE 中发送全文。
3. 实现 Evidence、Risk、Review、Evaluation 面板的数据态和空态。
4. 每个对象显示来源 step/run，并支持跳回时间线位置。
5. 不支持的文件类型仅显示元数据和安全提示，不尝试内联执行。

**验收**：`mvn test -Dtest=ArtifactIndexServiceTest,ArtifactPathPolicyTest,ArtifactPreviewServiceTest -DskipTests=false` → 不少于 18 个用例通过，覆盖合法预览、路径逃逸、大文件、未知类型、CSV 注入前缀和敏感内容脱敏。

### Day 5：状态完备、响应式布局与回归

**目标**：完成正常、空、错、断线、待审批和完成路径，并验证旧功能兼容。

1. 统一页面状态机，删除互相冲突的局部 loading 标记。
2. 补齐 API 失败、无 Case、无 Artifact、待审批、断线恢复和运行失败提示。
3. 在常用桌面宽度和窄屏下走查布局、键盘焦点和滚动区域。
4. 回归现有聊天、会话列表、SSE 输出和 Runtime API 鉴权。
5. 记录后续项目可复用组件、事件和禁止重复实现的功能。

**验收**：执行第 5 节全部针对性测试并完成 8 条手测；不存在永久 loading、敏感信息泄漏、旧入口不可用或项目根外文件预览。

---

## 5. 测试方案

### 5.1 单元与集成测试

- `BusinessEventAdapterTest`：不少于 10 个用例，覆盖事件映射、顺序、终态和未知类型。
- `BusinessEventRedactionTest`：不少于 6 个用例，覆盖 key、token、Authorization、PII 和超长内容。
- `RuntimeApiBusinessEventTest`：不少于 10 个用例，覆盖鉴权、历史补拉、Last-Event-ID、断线和未知事件。
- `ArtifactIndexServiceTest`：不少于 6 个用例，覆盖登记、Case 关联、重复登记和不存在文件。
- `ArtifactPathPolicyTest`：不少于 8 个用例，覆盖相对路径、绝对路径、`..`、符号链接逃逸、大小和扩展名。
- `ArtifactPreviewServiceTest`：不少于 8 个用例，覆盖三种格式、截断、编码、脱敏和安全下载元数据。

前端若仓库已有测试框架，应增加 `businessEventReducer` 用例覆盖重复、乱序、缺口、失败和待审批；若没有，不在本期临时引入整套测试框架，以手测和类型检查作为 UI 验收依据。

### 5.2 手测清单

1. 打开 `RQ-001` → 预期：第一屏显示业务摘要、阶段、下一动作和治理统计。
2. 运行 mock workflow → 预期：step、tool、artifact 和 completed 按顺序更新。
3. 注入 tool failure → 预期：定位失败工具和原因，loading 结束，可查看已产生的部分产物。
4. 运行中断开再恢复 SSE → 预期：历史补齐、事件不重复、最终状态正确。
5. 触发 `review_required` → 预期：Review 面板突出显示，业务状态不被误标为 completed。
6. 预览 Markdown/JSON/CSV → 预期：内容截断安全、来源可追踪，不执行公式或脚本。
7. 尝试登记项目根外路径 → 预期：后端拒绝，前端显示安全错误且不暴露绝对路径细节。
8. 在窄屏和桌面打开 → 预期：面板不重叠，核心业务区优先，键盘仍可操作。

**完成标准**：6 个后端测试类全绿；如有前端现成测试则 reducer 测试全绿；8 条手测逐条通过，结果记录在 commit message 正文。

---

## 6. 文档联动

本期完成后必须同步更新：

- [ ] `AGENTS.md`：工作台入口、事件与安全约束；只有交付后才更新项目快照
- [ ] `README.md`：工作台截图、启动方式、当前支持的面板和限制
- [ ] `ROADMAP.md`：第 32 期状态和报价阶段门
- [ ] Runtime API 文档：事件名、payload、版本、重放与兼容策略
- [ ] 前端手测文档：桌面/窄屏、断线、失败、审批和 Artifact 预览
- [ ] `.env.example`：仅在新增可配置限制时补充默认值和说明

---

## 7. 兼容性、风险与回滚

- **兼容性**：保留现有聊天路由和 `turn.*` 事件；旧前端应忽略未知业务事件，新前端可同时消费旧事件适配结果。
- **主要风险**：事件双写顺序不一致、SSE 重连重复、Artifact 路径逃逸、前端状态机永久 loading、Tool Trace 泄露敏感信息。
- **控制措施**：单一事件序号、幂等 reducer、PathGuard 等价校验、显式终态、脱敏和长度预算测试。
- **回滚方式**：工作台以独立路由/开关接入；出现严重问题时回退到现有聊天 Console，保留后端新增事件但由旧前端忽略；Artifact 索引只读保留，不删除用户文件。
