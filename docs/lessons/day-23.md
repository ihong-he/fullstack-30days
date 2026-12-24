# 第 23 天 · 关联、索引与执行计划

## 概念与示例

审批记录与采购申请是一对多，子表保存 `purchase_id`。申请无记录时用 LEFT JOIN 仍可以显示申请，INNER JOIN 只保留有匹配关系的行。

```sql
SELECT p.id, p.title, COUNT(h.id) AS transition_count
FROM purchase_request p
LEFT JOIN purchase_transition h ON h.purchase_id = p.id
GROUP BY p.id, p.title;

EXPLAIN SELECT id, title, amount, status, created_at
FROM purchase_request
WHERE status = 'DRAFT'
ORDER BY created_at DESC, id DESC LIMIT 20;
```

索引 `(status, created_at, id)` 适应先按状态等值过滤、再按时间和 ID 排序。无状态筛选用 `(created_at, id)`。EXPLAIN 看 `key`、估算扫描行数 `rows` 与 `Extra`。样本很小时，优化器可能选全表扫描。

## 动手练习

对带状态和不带状态的查询分别执行 EXPLAIN，再用更多练习数据观察变化。

## 验收

能解释为何 JOIN 结果可能产生重复父行，以及为什么用 COUNT(h.id)。
