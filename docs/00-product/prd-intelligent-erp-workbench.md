# 轻量智能 ERP 工作台 PRD

> 本 PRD 对应第 30-32 期，是五个项目共享的数据与界面容器，不是完整 ERP。

## 1. 业务目标

把询价、报价、订单、生产计划和经营指标放进同一 BusinessCase，解决多个 Agent Demo 之间数据割裂、状态不一致和无法追溯的问题。

## 2. P0 用户故事

- 销售能看到询价当前处于报价、审批、订单还是排产阶段。
- 主管能从 Case 查看风险、Artifact、审批和运行轨迹。
- 计划员能从已审批订单进入排产，不重复录入业务数据。
- 管理者能从指标追溯到报价、订单和排产记录。

## 3. P0 功能

- Case 列表、详情、筛选和状态。
- CustomerRequest、Quote、Order、ProductionPlan、MetricSnapshot 关联。
- Workflow、Tool Trace、Artifact、Evidence、Risk、Review、Evaluation 统一展示。
- SQLite 持久化、Runtime API 和状态审计。
- seed/reset 的固定演示数据。

## 4. 状态

```text
request_received -> quoting -> quote_review -> quoted
-> ordered -> scheduling -> schedule_review -> scheduled
-> analyzing -> completed / needs_more_info / rejected
```

所有业务状态同时映射统一治理状态。

## 5. 验收

- 一个 `case_id` 串联所有对象。
- 非法状态转换、重复请求和孤立外键被拒绝。
- 页面不依赖聊天记录推断业务状态。
- 数据、事件、Artifact 和审批可相互跳转。

## 6. 不做

采购、财务、真实库存事务、主数据平台、多租户、复杂权限、ERP 报表大全。

## 7. 详细功能需求

| 编号 | 需求 | 验收结果 |
|------|------|----------|
| ERP-01 | 创建、查询和筛选 BusinessCase | 返回稳定 `case_id`、阶段、责任人和下一动作 |
| ERP-02 | 管理询价、报价、订单、计划的关联 | 任一对象可反查 Case 和直接上游 |
| ERP-03 | 统一状态转换 | 非法跨级返回冲突，原状态和版本不变 |
| ERP-04 | 写操作幂等 | 相同 token 重放不重复创建，不同载荷返回冲突 |
| ERP-05 | 业务审计 | 状态/关键字段变化记录前后值、操作者、原因和时间 |
| ERP-06 | Golden Case seed | 空库可加载，重复加载不新增重复记录 |
| ERP-07 | Case-first 工作台 | 第一屏可见摘要、阶段、风险、审批和产物 |
| ERP-08 | 运行治理 | Workflow、Tool、Artifact、Evidence、Risk、Review 可互相跳转 |

## 8. 状态与异常要求

- Case 状态变化必须经过 Service；API、Agent 和 seed 不得直接更新状态列。
- 数据库写入和审计写入处于同一事务，任一失败全部回滚。
- 并发修改使用版本号检测，不允许后写静默覆盖先写。
- API 返回稳定业务错误码，不暴露 SQL、堆栈、绝对路径或配置。
- 页面必须覆盖 loading、empty、failed、review_required、completed 和 disconnected。

## 9. 非功能与回滚

- SQLite schema 版本向前迁移，遇到更高版本数据库时拒绝破坏性启动。
- 新业务 API 使用独立路径，保留现有 Runtime API 和聊天入口。
- Artifact 只允许项目根内受支持文件，预览有类型、大小和脱敏限制。
- 工作台可通过独立路由/开关回退到聊天 Console；数据库回滚不自动删除业务表和审计数据。
