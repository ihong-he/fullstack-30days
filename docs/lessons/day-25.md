# 第 25 天 · 事务、并发与状态更新

## 概念与示例

批准申请需要更新状态并写审批记录，两步在同一个 Service 事务中执行。若写历史失败，状态更新也应回滚。Spring 常通过代理应用 @Transactional，因此从其他 Bean 调用公开事务方法。运行时异常默认触发回滚。

```mermaid
flowchart TD
  A["读取申请状态"] --> B{"允许流转？"}
  B -->|否| E["返回 409"]
  B -->|是| C["按旧状态执行条件更新"]
  C --> D{"受影响行数为 1？"}
  D -->|否| E
  D -->|是| F["写入审批记录并提交事务"]
  F -->|写入失败| G["回滚状态和审批记录"]
```

```sql
UPDATE purchase_request SET status = :next
WHERE id = :id AND status = :expected;
```

在批准同时扣减库存时，也可以把 `available >= :quantity` 放进同一条条件 UPDATE，并检查受影响行。使用 version 列能把检查推广到普通编辑。

## 动手练习

用两个终端对同一条 SUBMITTED 申请分别发 APPROVED 和 REJECTED。

## 验收

一个请求成功，一个得到 409。查询历史只能看到一次最终决策。
