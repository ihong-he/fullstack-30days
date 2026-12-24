# 采购申请 API

Java 21、Spring Boot 3.5、Maven 和 MySQL 8.4 教学项目。完整步骤见 [实战文档](../../docs/project/index.md)。

```bash
export MYSQL_ROOT_PASSWORD='replace-local-root-password'
export DB_PASSWORD='replace-local-app-password'
docker compose up -d --wait
mvn spring-boot:run
```

已有空库可设置 `DB_URL`、`DB_USER`、`DB_PASSWORD` 直接启动。应用默认绑定 `127.0.0.1`，据此与本地 Vue 项目联调。记录操作者固定为 `local-demo`。API 允许新建、分页筛选、详情、流转和查询历史。

`mvn -Dtest=PurchaseStatusTest test` 运行领域状态测试，`mvn -B verify` 还会运行 MySQL 接口测试。为接口测试使用独立数据库，测试只插入并清理各自生成的测试数据。
