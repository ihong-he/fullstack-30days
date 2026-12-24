# 第 19 天 · 分页、筛选与接口契约

## 概念与示例

统一使用 1 起始页码，与 Element Plus 的 `current-page` 匹配。`size` 限制在 1–100；缺少筛选时返回全量范围内的一页。查询和 count 使用相同过滤条件。排序增加唯一的 tie-breaker，避免多条相同时间的记录跨页乱序。

```sql
SELECT id, title, amount, status, created_at
FROM purchase_request
WHERE status = ?
ORDER BY created_at DESC, id DESC
LIMIT ? OFFSET ?;
```

```json
{
  "items": [{"id": 42, "title": "离心管", "amount": "39.80", "status": "DRAFT", "createdAt": "2026-12-24T02:00:00Z"}],
  "page": 1,
  "size": 20,
  "total": 1
}
```

偏移量为 `(page - 1) * size`，用 long 计算。偏移分页在大量深页和持续写入时容易变慢或重复，稳定浏览场景可以设计基于排序键的游标接口。

## 动手练习

创建 3 条申请，查 size=2 的第一页和第二页，然后增加状态筛选。

## 验收

第一页 2 条、第二页 1 条，total 与筛选条件一致，空结果项为 []。
