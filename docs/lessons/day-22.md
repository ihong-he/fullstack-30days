# 第 22 天 · MySQL 从启动到第一条 SQL

**学完你能做什么**　启动 MySQL，建立隔离练习库，执行增查改删，并读懂金额与必填约束。


## 为什么重启后数据会消失

Web 课堂把采购记录放在 Java 的 Map 中，进程结束，数据也随之丢失。MySQL 把记录保存到磁盘，允许服务通过 SQL 添加、查找或更新记录。把表理解成有结构约束的一组行：一行是申请，列定义字段，主键唯一标识一行。

![ MySQL 8.4，Compose 启动，本地端口 3306；SQL 练习库，procurement_practice，手写建表、增改删；结业应用库，procurement，后续由 Flyway 初始化 ](/figures/day-22.svg)

*在独立的练习库学 SQL，应用库 procurement 留给第 24 天的 Flyway。*

## 跟着做 1 · 启动数据库

需要可用的 Docker 和 Compose。在仓库根目录新开终端，替换下面两段本地学习用密码，保留终端供后续操作。

~~~bash
cd examples/procurement-api
export MYSQL_ROOT_PASSWORD='replace-local-root-password'
export DB_PASSWORD='replace-local-app-password'
docker compose up -d --wait
docker compose ps
~~~

PowerShell 用 `$env:DB_PASSWORD = '值'` 和 `$env:MYSQL_ROOT_PASSWORD = '值'` 代替 export。Compose 将 MySQL 绑定在本机 3306，初次运行会初始化数据卷、procurement 库和 app 用户。复用旧卷时，环境变量不会替换库中已有密码。若 3306 已被占用，可先用现有实例或将宿主机端口改成 3307，再相应调整 JDBC URL。

## 跟着做 2 · 建独立练习库

在相同目录运行 `docker compose exec mysql mysql -uroot -p`，按提示输入上面的管理员密码。执行以下 SQL，然后 exit。

~~~sql
CREATE DATABASE IF NOT EXISTS procurement_practice CHARACTER SET utf8mb4;
GRANT ALL PRIVILEGES ON procurement_practice.* TO 'app'@'%';
~~~

再执行 `docker compose exec mysql mysql -uapp -p procurement_practice`，按提示输入 app 密码。使用已有 MySQL 的读者也可以请管理员准备同等的练习库和账号。别在正式业务库执行这些练习。

## 跟着做 3 · 建表和跑完整 CRUD

~~~sql
CREATE TABLE practice_purchase (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CHECK (amount > 0),
    CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED'))
);

DESCRIBE practice_purchase;
INSERT INTO practice_purchase (title, amount) VALUES ('离心管', 39.80);
SET @id = LAST_INSERT_ID();
SELECT id, title, amount, status FROM practice_purchase WHERE id = @id;

UPDATE practice_purchase SET title = '冻存离心管'
WHERE id = @id AND status = 'DRAFT';

SELECT id, title FROM practice_purchase WHERE id = @id;
DELETE FROM practice_purchase WHERE id = @id AND status = 'DRAFT';
~~~

DECIMAL(12,2) 总共 12 位，其中小数 2 位；这个选择和第 18 天的 DTO 对齐。主键唯一，AUTO_INCREMENT 分配 ID。LAST_INSERT_ID 取本连接刚插入的编号，所以这些 SQL 要在同一个会话执行。执行 UPDATE、DELETE 之前，先用相同 WHERE 条件 SELECT 预览影响范围。

## 小练习与答案

尝试插入金额 0 的合法标题，再尝试省略标题、只给金额。分别出什么错？

::: details 看答案
前者违反 CHECK，后者违反必填约束。DTO 检查可在数据库之前给出用户看得懂的反馈；数据库约束仍会保护脚本、导入等其他写入入口。
:::

## 下课前自查

能看 DESCRIBE、创建一条草稿、用主键更新并删除。可以给别人说明为什么这里选 DECIMAL。[下一课 · 申请如何连上历史](/lessons/day-23)
