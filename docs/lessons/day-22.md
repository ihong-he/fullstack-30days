# 第 22 天 · 建表、约束与 SQL

## 概念与示例

MySQL 8.4 使用 InnoDB。从 [迁移文件](https://github.com/ihong-he/fullstack-30days/blob/main/examples/procurement-api/src/main/resources/db/migration/V1__procurement.sql) 阅读真实表结构。业务主键用 BIGINT，金额用 DECIMAL(12,2)，标题设置长度和非空约束。实践中金额同时在 DTO 和数据库兜底校验。

```sql
INSERT INTO purchase_request (title, amount, status)
VALUES ('离心管', 39.80, 'DRAFT');

SELECT id, title, amount FROM purchase_request
WHERE status = 'DRAFT'
ORDER BY id DESC;

UPDATE purchase_request SET title = '冻存离心管'
WHERE id = 1 AND status = 'DRAFT';

DELETE FROM purchase_request WHERE id = 1 AND status = 'DRAFT';
```

上例为隔离练习数据库的 CRUD。写 UPDATE 和 DELETE 前可先用相同条件 SELECT 预览影响行，外键会保护有审计记录的申请。真实业务删除策略应与留存要求一致。

## 动手练习

搭建本地 MySQL，查看两个采购表，插入与查询一条草稿。

## 验收

能用 DESC 查看字段，能说明 NOT NULL、CHECK、主键、外键分别保证什么。
