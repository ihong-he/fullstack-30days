# 第 24 天 · JDBC、JdbcClient 与迁移

## 概念与示例

JDBC 驱动与连接池提供数据库连接，`JdbcClient` 封装查询对象、绑定参数与行映射。Spring Data JPA 和 MyBatis 是可选持久化方案，本课沿用 JdbcClient 直接练 SQL。

```java
return jdbc.sql("""
        SELECT id, title, amount, status, created_at
        FROM purchase_request WHERE id = :id
        """)
        .param("id", id)
        .query(PurchaseRepository::mapPurchase)
        .optional();
```

参数绑定让输入参与值匹配，表名或排序列用固定枚举映射。Flyway 把版本迁移记录在 `flyway_schema_history`。V1 初次建表，后续变更建 V2 文件；已应用的迁移保持原样。MySQL 的支持模块和 JDBC 驱动均由示例 POM 安装。

## 动手练习

将第 16 天的固定详情换成 Repository 查询，重启两次确认迁移只执行一次。

## 验收

存在 ID 返回 DTO，不存在返回 404，数据库能看到 Flyway 的成功记录。
