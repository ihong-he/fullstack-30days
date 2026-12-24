# 结业项目 · 采购申请系统

把 Vue 采购表单与 Java 服务连成闭环。后端提供新建、分页筛选、详情、提交、审批和历史记录，配备 MySQL 迁移与接口测试。Vue 列表可接入第 20 天提供的 Axios 示例，用你熟悉的 Element Plus 完成表格、表单与状态按钮。

## 数据与分层

```mermaid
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
```

| 路径 | 职责 |
| --- | --- |
| `PurchaseController` | REST 路由、DTO 校验、HTTP 响应 |
| `PurchaseService` | 状态流转、事务与错误 |
| `PurchaseRepository` | JdbcClient 参数绑定、行映射与条件更新 |
| `db/migration/` | Flyway 迁移脚本 |
| `PurchaseApiTest` | MySQL 集成测试与 MockMvc |

## 运行项目

先克隆 [GitHub 仓库](https://github.com/ihong-he/fullstack-30days)，进入 `examples/procurement-api`。需要 JDK 21、Maven 3.9、Docker Compose 或可用的 MySQL 8.4。下列示例使用 POSIX shell，Windows PowerShell 用 `$env:变量名 = '值'` 设置环境变量。

```bash
cd examples/procurement-api
export MYSQL_ROOT_PASSWORD='replace-local-root-password'
export DB_PASSWORD='replace-local-app-password'
docker compose up -d --wait
mvn spring-boot:run
```

示例密码仅作占位，首次启动前换成本机学习用密码。已有 MySQL 时，创建空的 `procurement` 库和专用账号，设置 `DB_URL`、`DB_USER`、`DB_PASSWORD`，由 Flyway 初始化。示例默认绑定 `127.0.0.1`；架构练习中的操作者固定为 `local-demo`。

## 验证 REST 流程

先创建一条记录，响应正文的 `id` 和 `Location` 表示实际编号。将下文 `ID=1` 替换成该编号。

```bash
BASE=http://localhost:8080
curl -i "$BASE/api/purchases" \
  -H 'Content-Type: application/json' \
  -d '{"title":"离心管","amount":"39.80"}'
ID=1
curl -sS "$BASE/api/purchases/$ID"
curl -sS "$BASE/api/purchases?page=1&size=20&status=DRAFT"
curl -i "$BASE/api/purchases/$ID/transitions" \
  -H 'Content-Type: application/json' -d '{"target":"SUBMITTED"}'
curl -i "$BASE/api/purchases/$ID/transitions" \
  -H 'Content-Type: application/json' -d '{"target":"APPROVED","reason":"预算已确认"}'
curl -sS "$BASE/api/purchases/$ID/history"
```

重复发出审批请求应得到 409。创建返回 201，状态操作和查询返回 200。列表从 1 开始分页，详情中的金额用字符串表示。驳回需要原因。用 `curl -i "$BASE/actuator/health"` 查询服务是否可用。

## 验收与拓展

```bash
mvn -B verify
```

集成测试会插入并清理测试记录，请使用独立测试数据库。核对草稿创建、字段验证、筛选、审批事务、并发决策和历史顺序。后续练习可加入真实登录、按角色和数据范围授权、审批通知 outbox、创建幂等和部署监控。涉及真实使用时，应先实现身份认证、对象级授权及审计身份获取。

- [Vue 联调](/lessons/day-20)
- [审批与权限](/lessons/day-26)
- [并发与幂等](/lessons/day-28)
- [全链路验收](/lessons/day-30)
