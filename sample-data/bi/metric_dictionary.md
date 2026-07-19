# 指标字典

| 指标 | 计算方式 | 说明 |
|---|---|---|
| 销售额 | sum(revenue) | 只统计 status 不为 cancelled 的订单 |
| 成本 | sum(cost) | 只统计 status 不为 cancelled 的订单 |
| 毛利 | 销售额 - 成本 | 单位同 revenue |
| 毛利率 | 毛利 / 销售额 | 销售额为 0 时不能计算 |
| 订单数 | count(order_id) | 可按月份、渠道、客户、产品分组 |
| 广告线索成本 | spend / leads | leads 为 0 时不能计算 |
| 延期率 | delayed_qty / planned_qty | 用于生产交付风险分析 |

分析要求：

- 先做数据质量检查。
- 每个经营结论都要说明依据字段。
- 缺少字段或样本量不足时必须说明限制。
