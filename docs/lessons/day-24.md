# 第 24 天 · Spring JDBC、JdbcClient 与 Flyway 迁移

**学完你能做什么**　启动持久化版 API，从 Java 追踪参数绑定、结果映射，再验证重启不会丢记录。


## 四个术语各负责哪一步

JDBC 是 Java 的数据库连接和操作接口。MySQL Connector/J 实现它。连接池负责让应用借用和归还连接。JdbcClient 将 SQL、参数、查询结果组织成可读的 Spring API。Flyway 单独负责给数据库结构做版本管理。

![ Service get(id)，查不到就定义 404，规则继续保留；JdbcClient，绑定 :id，将结果行映射成 DTO；MySQL 与 Flyway，表结构有版本，JVM 重启后数据保留 ](/figures/day-24.svg)

*保持 HTTP 契约，替换数据访问方式。JdbcClient 负责装载 SQL 和映射行，Flyway 负责表的结构。*

## 跟着做 1 · 用空应用库启动持久化服务

保持第 22 天的 MySQL 容器运行，新终端进入 `examples/procurement-api`。设置 DB_PASSWORD 为那时的 app 密码。若使用已有数据库，另外设置 DB_URL 和 DB_USER；目标库必须为空，或已经用本项目的 Flyway 管理。

~~~bash
cd examples/procurement-api
export DB_PASSWORD='第 22 天设置的应用账号密码'
mvn spring-boot:run
~~~

启动成功后服务监听 8080。从同一目录运行 `docker compose exec mysql mysql -uapp -p procurement`，用应用密码连接。观察：

~~~sql
SHOW TABLES;
SELECT version, description, success FROM flyway_schema_history;
~~~

应有 purchase_request、purchase_transition、flyway_schema_history 三张表，以及 V1 的一条成功历史。打开 `src/main/resources/db/migration/V1__procurement.sql`，核对两张业务表。以后增加字段应另建 V2。遇到“已有表但缺少迁移历史”，先确认练习表没建进应用库，给课程应用使用新的空库。

## 跟着做 2 · 读 Repository 查询和映射

`PurchaseRepository.find` 的查询：

~~~java
return jdbc.sql(SELECT_PURCHASE + " WHERE id = :id")
        .param("id", id)
        .query(PurchaseRepository::mapPurchase)
        .optional();
~~~

固定查询片段与用户输入分开。param 负责给 :id 绑定实际数值。结果先走 mapPurchase，取出 long、BigDecimal、枚举和时间；对外仍按课程约定返回金额字符串。查无结果时，空 Optional 交给 Service，那里决定返回 404。ORDER BY 的列名属于 SQL 标识符，若需要动态排序，应由固定选项映射成允许的列名，而不是直接拼接用户字符串。

## 跟着做 3 · 验证跨进程保存

~~~bash
curl -i http://127.0.0.1:8080/api/purchases \
  -H 'Content-Type: application/json' \
  -d '{"title":"持久化练习","amount":"39.80"}'
~~~

记下返回头 Location。用 Ctrl+C 停掉 Java，再运行 Maven。访问同一个详情地址，应得到同一份数据。再查询迁移历史，V1 不会重复执行。对比内存课堂服务每次重启只保留初始化样例。

## 小练习与答案

临时用一个错误的 DB_PASSWORD 启动，再恢复。区分数据库连接失败和请求 404。

::: details 看答案
密码错误时连接池或 Flyway 在启动期间报 Access denied，服务未正常启动。404 是服务启动并处理了详情路由后，确认给定 ID 无记录。
:::

## 下课前自查

能重新启动应用、查到已创建的数据并定位 V1 迁移，能够从 HTTP 到 Repository 再到数据库看完整调用。[下一课 · 审批与审计事务](/lessons/day-25)
