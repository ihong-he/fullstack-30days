# 企业应用实战 · 采购申请系统

这是一份可在本地运行的采购申请项目。用 Vue 创建一张采购记录，Spring Boot 接收并校验请求，MySQL 持久保存，审批动作通过事务同时更新状态和历史。下面既是启动手册，也是你从空白目录重做时的实现顺序。

![电脑上的采购工作台、采购单据与数据库插画](/figures/course-cover.jpg)

## 先确认这张单要怎么走

申请人录入标题和金额，系统生成草稿。提交后进入待审批。审批人可以批准，或填写理由驳回。记录当前状态，也保留历次操作。课堂项目以固定的 local-demo 身份演示。真实部署须加入身份认证、对象级授权和真实审计身份。

~~~mermaid
stateDiagram-v2
  [*] --> DRAFT
  DRAFT --> SUBMITTED: 提交
  SUBMITTED --> APPROVED: 批准
  SUBMITTED --> REJECTED: 驳回
~~~

## 建表、分层和接口怎么一步步做

| 次序 | 实现任务 | 验收方式与代码入口 |
| --- | --- | --- |
| 1 | 列出字段、状态与错误契约 | [第 17 天](/lessons/day-17)的资源表；`PurchaseStatus` |
| 2 | 先用内存跑通详情、新建、分页、校验 | [第 15–21 天](/lessons/day-15)；`examples/web-lab` |
| 3 | 建申请与历史两张表 | [第 22–24 天](/lessons/day-22)；`db/migration/V1__procurement.sql` |
| 4 | 把内存访问改成参数化 SQL | [第 24 天](/lessons/day-24)；`PurchaseRepository` |
| 5 | 处理审批原子性、并发和错误 | [第 25–26 天](/lessons/day-25)；`PurchaseService`、`ApiErrorHandler` |
| 6 | 在 Vue 里处理成功、空、失败和 409 | [第 30 天](/lessons/day-30)；`examples/procurement-ui/src` |
| 7 | 交付构建、测试和演示证据 | [第 27–30 天](/lessons/day-27)；`PurchaseApiTest` |

~~~mermaid
erDiagram
  PURCHASE_REQUEST ||--o{ PURCHASE_TRANSITION : "记录状态变更"
  PURCHASE_REQUEST {
    BIGINT id PK
    VARCHAR title
    DECIMAL amount
    VARCHAR status
    TIMESTAMP created_at
  }
  PURCHASE_TRANSITION {
    BIGINT id PK
    BIGINT purchase_id FK
    VARCHAR from_status
    VARCHAR to_status
    VARCHAR actor
    VARCHAR reason
    TIMESTAMP occurred_at
  }
~~~

## 本地运行

### 终端 A · 启动数据库和 Java

从仓库根目录执行，替换下面两个仅本地使用的学习密码。如果已经做过第 22 天，复用原密码。需要 JDK 21、Maven 3.9、MySQL 8.4 和 Docker Compose，已有 MySQL 可跳过容器启动。

~~~bash
cd examples/procurement-api
export MYSQL_ROOT_PASSWORD='replace-local-root-password'
export DB_PASSWORD='replace-local-app-password'
docker compose up -d --wait
mvn spring-boot:run
~~~

PowerShell 使用 `$env:MYSQL_ROOT_PASSWORD = '值'` 和 `$env:DB_PASSWORD = '值'`。若使用已有 MySQL，手工准备空库和专用账号，再设置 DB_URL、DB_USER、DB_PASSWORD。默认数据库名 procurement、用户名 app，应用监听 127.0.0.1:8080，由 Flyway 建表。

### 终端 B · 启动 Vue 页面

另开终端，回到仓库根目录：

~~~bash
npm ci
npm run ui:dev
~~~

打开 Vite 给出的地址，通常是 `http://localhost:5173`。页面使用相对 /api，由 Vite 转发到 8080。在页面创建标题“离心管”、金额“39.80”的草稿，进详情提交后批准，最后看审批历史。使用 ui:lab 时，前端改连 8081 的内存服务，只支持阶段性联调。

## 也可以不经过页面直接验收 API

~~~bash
BASE=http://127.0.0.1:8080
curl -i "$BASE/api/purchases" \
  -H 'Content-Type: application/json' \
  -d '{"title":"离心管","amount":"39.80"}'

# 改成创建请求实际返回的 ID
ID=1
curl -sS "$BASE/api/purchases?page=1&size=5&status=DRAFT"
curl -sS "$BASE/api/purchases/$ID"
curl -i "$BASE/api/purchases/$ID/transitions" \
  -H 'Content-Type: application/json' -d '{"target":"SUBMITTED"}'
curl -i "$BASE/api/purchases/$ID/transitions" \
  -H 'Content-Type: application/json' -d '{"target":"APPROVED","reason":"预算确认"}'
curl -sS "$BASE/api/purchases/$ID/history"
~~~

使用 Windows 或 IDE，可以把仓库里的 [requests.http](https://github.com/ihong-he/fullstack-30days/blob/main/examples/procurement-api/requests.http) 逐个执行。新建响应 201，状态流转响应 200，重复审批响应 409，非法输入响应 400 并给出可读提示。金额使用两位十进制字符串，时间用 UTC 时间点。检查详情与审计，两边应一致。

## 跑测试并交付给同事

如果使用课堂 Compose，可在 API 目录运行 `docker compose exec mysql mysql -uroot -p`，用管理员密码进入 MySQL，建立独立测试库：

~~~sql
CREATE DATABASE IF NOT EXISTS procurement_test CHARACTER SET utf8mb4;
GRANT ALL PRIVILEGES ON procurement_test.* TO 'app'@'%';
~~~

回到仓库根目录，在测试终端内设置 app 的 DB_PASSWORD，再执行以下命令。PowerShell 使用 `$env:DB_URL = 'jdbc:mysql://127.0.0.1:3306/procurement_test'`。日常启动服务的终端继续连接采购应用库。

~~~bash
export DB_URL='jdbc:mysql://127.0.0.1:3306/procurement_test'
export DB_USER='app'
mvn -f examples/procurement-api/pom.xml -B verify
~~~

Surefire 会运行状态规则测试和连接 MySQL 的 API 集成测试。集成测试创建并清理自己的练习记录。交付时应能从仓库启动项目、验证一条成功和一条失败业务路径，交代数据库配置与本地演示身份的适用范围。

| 现象 | 自查办法 |
| --- | --- |
| 页面无法加载列表 | 先看 8080 的 /actuator/health，再看 Vite 启动模式 |
| 新建 400 | 看 JSON fields，确认金额为正且最多两位小数 |
| 审批 409 | 刷新详情，查看是否已经提交或作出审批决定 |
| 重启后数据消失 | 核对当前连接的是内存课堂 8081 还是持久化 API 8080 |
| 每次部署需要重设库 | 检查是否误清理 Docker 命名卷，以及 DB_URL 指向 |

[开始结业演示](/lessons/day-30) · [回到课程路线](/guide/roadmap)
