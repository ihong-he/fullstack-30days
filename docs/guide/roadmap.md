# 30 天学习路线

这门课面向已经能独立做 Vue 页面和 Axios 联调、刚开始 Java 的工程师。30 天的目标是独立实现并验证一个小型企业应用后端，并能解释代码、数据流和常见错误。建议每天 90–120 分钟，30 分钟阅读和复现，45–60 分钟开发，15–30 分钟验证与记录。

## 用前端经验理解后端

| 你熟悉的概念 | Java 端的对应知识 |
| --- | --- |
| TypeScript 的类型声明 | Java 静态类型、泛型、接口、record |
| package.json 与 npm 脚本 | Maven POM、依赖与构建生命周期 |
| Vue Router 与 Axios | Spring MVC 路由、REST 请求和响应 |
| 表单校验与页面权限 | Jakarta Validation、后端鉴权和数据约束 |
| 页面列表与详情 | 服务分层、SQL 查询、索引、分页 |
| 发布前检查 | 单元测试、接口集成测试、配置与可观测性 |

## 每日课表

| 天 | 课程 | 当天产出 |
| --- | --- | --- |
| 1 | [环境与第一个程序](/lessons/day-01) | 编译并运行 Hello |
| 2 | [类型与变量](/lessons/day-02) | 数值转换与范围练习 |
| 3 | [分支、循环与数组](/lessons/day-03) | 数量汇总 |
| 4 | [方法和参数](/lessons/day-04) | 可复用装箱函数 |
| 5 | [字符串、金额与时间](/lessons/day-05) | 精确金额计算 |
| 6 | [调试与边界](/lessons/day-06) | 调试记录与边界样例 |
| 7 | [命令行采购汇总](/lessons/day-07) | 命令行程序 |
| 8 | [类、对象与封装](/lessons/day-08) | 采购申请领域模型 |
| 9 | [接口、继承与多态](/lessons/day-09) | 可替换的通知实现 |
| 10 | [泛型与集合](/lessons/day-10) | 按 SKU 汇总 |
| 11 | [异常与资源释放](/lessons/day-11) | 读取文件并处理失败 |
| 12 | [Lambda、Stream 与 Optional](/lessons/day-12) | 明细过滤与聚合 |
| 13 | [Maven 与 JUnit](/lessons/day-13) | 构建与状态测试 |
| 14 | [重构采购模型](/lessons/day-14) | 含模型约束和测试的采购代码 |
| 15 | [Spring Boot 启动与依赖注入](/lessons/day-15) | JSON Hello 接口 |
| 16 | [分层与第一个 REST 接口](/lessons/day-16) | 采购详情 API |
| 17 | [资源设计与 HTTP 状态](/lessons/day-17) | 接口契约与 Location |
| 18 | [DTO 校验与异常响应](/lessons/day-18) | 可显示到字段的错误 |
| 19 | [分页、筛选与接口契约](/lessons/day-19) | 可联调列表 API |
| 20 | [Vue 联调和跨域](/lessons/day-20) | 前端详情与列表联调 |
| 21 | [接口测试与阶段交付](/lessons/day-21) | MockMvc 验证 |
| 22 | [建表、约束与 SQL](/lessons/day-22) | 双表及 CRUD |
| 23 | [关联、索引与执行计划](/lessons/day-23) | JOIN 与 EXPLAIN 记录 |
| 24 | [JDBC、JdbcClient 与迁移](/lessons/day-24) | 持久化详情和列表 |
| 25 | [事务、并发与状态更新](/lessons/day-25) | 原子审批操作 |
| 26 | [审批流程、权限与审计](/lessons/day-26) | 审批历史与授权设计 |
| 27 | [配置、日志与部署](/lessons/day-27) | 可运行 JAR 与健康检查 |
| 28 | [幂等、重试与并发验收](/lessons/day-28) | 并发验证与幂等设计 |
| 29 | [AI 辅助开发与代码审查](/lessons/day-29) | 小范围 PR 与测试记录 |
| 30 | [全链路验收与交付](/lessons/day-30) | 项目演示和交付说明 |

## 学习节奏

每阶段最后一天先完成上一阶段验收，再继续。遇到失败请求，保留请求、响应、日志和最小复现。AI 辅助时给出自己验证过的数据与业务规则，随后逐项核对生成代码的输入、输出和异常路径。

开始前安装 JDK 21、Maven 3.9、Git 和 IDE。第 22 天用 Docker Compose 启动 MySQL 8.4，也可使用已有本地实例。参考项目可以提前启动，[环境变量和验证命令](/project/)均有说明。
