# 第 23 天 · 表关系、索引与执行计划

**学完你能做什么**　用外键关联两张表，理解 LEFT JOIN 和 COUNT 的区别，从 EXPLAIN 找到索引信息。


## 为什么不只存一个 status

一笔采购现在是“已批准”，但仓管追问什么时候提交、谁批准，就需要状态变化历史。当前状态在申请表里，事件在历史表里。历史表允许多行对应同一申请。

![ 采购申请，父表 id = 42，标识一张单；关系键，history.purchase_id，指向父表 ID；审批记录，提交与批准两行，同一申请一对多 ](/figures/day-23.svg)

*一份申请能有多条状态历史，通过子表 purchase_id 关联到父表主键。*

## 跟着做 1 · 建子表与准备数据

继续在 `procurement_practice` 执行。两条新申请中，一条有两条历史，一条没有历史。

~~~sql
CREATE TABLE practice_history (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  purchase_id BIGINT NOT NULL,
  to_status VARCHAR(16) NOT NULL,
  FOREIGN KEY (purchase_id) REFERENCES practice_purchase(id)
);
INSERT INTO practice_purchase (title, amount) VALUES ('移液枪', 200.00);
SET @with_history = LAST_INSERT_ID();
INSERT INTO practice_purchase (title, amount) VALUES ('离心管', 42.00);
SET @without_history = LAST_INSERT_ID();
INSERT INTO practice_history (purchase_id, to_status)
VALUES (@with_history, 'SUBMITTED'), (@with_history, 'APPROVED');
~~~

这个练习只为观察 JOIN，暂不更新父表的 status。真实应用把两表更新连在一个事务内。

## 跟着做 2 · 比较外连接和内连接

~~~sql
SELECT p.id, p.title, h.to_status
FROM practice_purchase p
LEFT JOIN practice_history h ON h.purchase_id = p.id
WHERE p.id IN (@with_history, @without_history)
ORDER BY p.id, h.id;

SELECT p.id, p.title, COUNT(h.id) AS history_count
FROM practice_purchase p
LEFT JOIN practice_history h ON h.purchase_id = p.id
WHERE p.id IN (@with_history, @without_history)
GROUP BY p.id, p.title
ORDER BY p.id;
~~~

第一条得到三行，两条属于移液枪，离心管由于没有匹配历史，子表列是 NULL。换为 INNER JOIN 会丢掉这条离心管记录。第二条将移液枪的两行聚合为一行，所以数目分别是 2 和 0。COUNT(h.id) 只数子表匹配到的记录。

## 跟着做 3 · 分析列表索引

~~~sql
CREATE INDEX idx_practice_status_time ON practice_purchase (status, created_at, id);
EXPLAIN
SELECT id, title, amount, status, created_at
FROM practice_purchase
WHERE status = 'DRAFT'
ORDER BY created_at DESC, id DESC LIMIT 20;
~~~

组合索引先按状态排列，再按创建时间、ID 排列。状态等值过滤后，可以沿同一段有序数据读。possible_keys 是候选，key 是实际使用，rows 是预计扫描量，Extra 显示额外处理。表只有两条记录时，优化器选择全表扫描也合理。结业版本还准备了 `(created_at, id)` 服务无状态筛选的查询。

## 小练习与答案

换成 COUNT(*) 再执行无历史记录的那条查询。然后试着写入一个不存在的 purchase_id。

::: details 看答案
无历史记录的申请仍保留一行，因此 COUNT(*) 为 1。写入不存在的主键会被外键拒绝。外键也会阻止直接删除仍被历史引用的申请。
:::

## 下课前自查

说得清什么时候一张单会出现在多行 JOIN 结果里，也能在 EXPLAIN 里找到扫描和索引线索。[下一课 · 用 Java 查这张表](/lessons/day-24)
