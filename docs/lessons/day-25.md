# 第 25 天 · 事务、条件更新与审批并发

**学完你能做什么**　完成状态变更和历史写入的原子操作，再用两个审批请求验证只能成功一次。


## 半途失败时，单据应该剩下什么

批准一张单要更新 purchase_request，再插入 purchase_transition。若第一步已提交、第二步失败，界面就显示“已批准”却没有审计。业务预期是两步一起成功。事务让应用拥有清晰的提交或回滚边界。

![ 状态机，SUBMITTED → APPROVED，校验允许的动作；带条件更新，WHERE status = 旧值，只有一条请求改变数据；审计写入，from、to、actor，与状态一起提交 ](/figures/day-25.svg)

*读取原状态后在 SQL 内再次比较，阻止过期操作。状态和历史在同一个 Spring 事务里提交。*

~~~mermaid
flowchart TD
  A["读取原状态并校验"] --> B{"允许这次流转？"}
  B -->|否| C["返回 409"]
  B -->|是| D["按旧状态做条件更新"]
  D --> E{"影响一行？"}
  E -->|否| C
  E -->|是| F["写入历史"]
  F -->|成功| G["提交"]
  F -->|失败| H["回滚两张表"]
~~~

## 跟着做 1 · 从 Service 读出事务边界

在 PurchaseService.changeStatus 找到 @Transactional。Spring 通过代理，在 Controller 调用 Service 的公开方法时应用事务。运行时异常默认触发回滚。同一对象内部直接调用另一个事务方法时可能绕过代理，设计边界时要确认调用路径。

在 Repository.changeStatus 中，状态检查真正原子地发生：

~~~sql
UPDATE purchase_request SET status = :target
WHERE id = :id AND status = :expected;
~~~

如果两名审批人都读到 SUBMITTED，一个人的 UPDATE 先成功后，另一个人的 expected 就过期了。受影响行数若不是 1，Service 抛出冲突异常，并返回 409。只有成功写状态后才插入审计。插入失败应抛异常回滚，不能捕获后返回成功。

## 跟着做 2 · 跑通提交流程

先用第 24 天的命令在 8080 创建新草稿，然后替换下面的 ID：

~~~bash
ID=1
BASE=http://127.0.0.1:8080
curl -i "$BASE/api/purchases/$ID/transitions" \
  -H 'Content-Type: application/json' -d '{"target":"SUBMITTED"}'
curl -i "$BASE/api/purchases/$ID/transitions" \
  -H 'Content-Type: application/json' -d '{"target":"APPROVED","reason":"预算确认"}'
curl -sS "$BASE/api/purchases/$ID/history"
~~~

两次状态动作返回 200。历史应只有 DRAFT→SUBMITTED 和 SUBMITTED→APPROVED。重复执行批准请求验证 409，而历史长度仍为 2。

## 跟着做 3 · 让测试模拟并发

使用独立测试库，在 `examples/procurement-api` 执行下面命令，提前设置指向测试库的 DB_URL、DB_USER、DB_PASSWORD。

~~~bash
mvn -Dtest=PurchaseApiTest#onlyOneConcurrentDecisionWins test
~~~

测试准备一张 SUBMITTED 单据，放行两个线程同时提交批准与驳回，验证一个 200、一个 409，再检查历史长度。谁成功由真实请求顺序决定，两边都成功才是严重错误。

## 小练习与答案

预算通过还要扣库存。当前库存 5，每次扣 4，两个操作同时发出时如何避免成 -3？

::: details 看答案
在 SQL 中联合更新与判断：`UPDATE stock SET available=available-:quantity WHERE sku=:sku AND available>=:quantity`。查看影响行数。扣库存、申请状态和审计在同一事务中执行。
:::

## 下课前自查

能指出事务保护两张表的哪些写操作，并解释 Java 先查状态为什么还要在 SQL 再校验一次。[下一课 · 角色与审计规则](/lessons/day-26)
