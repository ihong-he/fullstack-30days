# 30 天学习路线

如果你会写 Vue 表单、列表和 Axios 请求，但没有写过 Java，就从第 1 天开始。课程把熟悉的采购申请分成几次逐渐加深的练习。你先做一个计算器，再学会组织代码，然后写 API，最后串起 Vue、Java 和 MySQL。建议每天安排 90–120 分钟，先自己猜结果，再运行例子核对，最后独立改一段代码。

## 各阶段需要什么

| 开始前 | 要准备的工具 | 使用的仓库目录 |
| --- | --- | --- |
| 第 1 天 | JDK 21、IDE 或文本编辑器 | `examples/basics` |
| 第 13 天 | Maven 3.9 | `examples/maven-lab` |
| 第 15 天 | JDK 21 和 Maven，服务端口 8081 | `examples/web-lab` |
| 第 20 天 | Node.js 22 和 npm，可在 Vue 页面联调 | `examples/procurement-ui` |
| 第 22 天 | Docker Compose 或已有 MySQL 8.4 | `examples/procurement-api`，API 端口 8080 |

安装 Git 后可把源码下载到本地。使用远程仓库里的代码，与网页中展示的片段一致。

~~~bash
git clone https://github.com/ihong-he/fullstack-30days.git
cd fullstack-30days
~~~

启动命令默认从仓库根目录开始，课文会明确指出需要切换目录的地方。命令主要使用 macOS/Linux shell，涉及环境变量和 HTTP 请求时也提供了 Windows PowerShell 对应方式。

## 第一阶段 · Java 语言

| 天数 | 主题 | 学习产出 |
| --- | --- | --- |
| 1 | [Java 的起源、环境与第一个程序](/lessons/day-01) | 自己编译后运行 Java |
| 2 | [类型与变量](/lessons/day-02) | 处理数量与数据转换 |
| 3 | [分支、循环与数组](/lessons/day-03) | 有效、无效数量汇总 |
| 4 | [方法和参数](/lessons/day-04) | 可复用装箱计算 |
| 5 | [字符串、金额与时间](/lessons/day-05) | 计算并解释精确金额 |
| 6 | [调试与边界](/lessons/day-06) | 复现并修复一次越界 |
| 7 | [命令行采购汇总](/lessons/day-07) | 交付第一份小程序 |

## 第二阶段 · 对象与项目构建

| 天数 | 主题 | 学习产出 |
| --- | --- | --- |
| 8 | [类、对象与封装](/lessons/day-08) | 封装采购状态 |
| 9 | [接口、继承与多态](/lessons/day-09) | 可替换通知实现 |
| 10 | [泛型与集合](/lessons/day-10) | 按物料编码求和 |
| 11 | [异常与资源释放](/lessons/day-11) | 读取文件并反馈失败 |
| 12 | [Lambda、Stream 与 Optional](/lessons/day-12) | 聚合和处理查无结果 |
| 13 | [Maven 与 JUnit](/lessons/day-13) | 运行、定位测试失败 |
| 14 | [重构采购模型与业务测试](/lessons/day-14) | 验证金额与数据约束 |

## 第三阶段 · Spring Boot、REST 和 Vue

| 天数 | 主题 | 学习产出 |
| --- | --- | --- |
| 15 | [Spring Boot 从零启动](/lessons/day-15) | 第一条 Hello JSON 接口 |
| 16 | [分层与第一条采购详情接口](/lessons/day-16) | 详情、找不到记录与错误类型 |
| 17 | [REST 新建与 HTTP 状态](/lessons/day-17) | POST 及 Location |
| 18 | [DTO 校验与异常](/lessons/day-18) | 表单字段错误回显 |
| 19 | [分页、筛选与契约](/lessons/day-19) | 设计稳定的列表 |
| 20 | [Vue 联调与代理](/lessons/day-20) | 让页面连接内存服务 |
| 21 | [MockMvc 测试](/lessons/day-21) | 自动验证 HTTP 接口 |

## 第四阶段 · MySQL 与结业项目

| 天数 | 主题 | 学习产出 |
| --- | --- | --- |
| 22 | [MySQL 启动和 CRUD](/lessons/day-22) | 建表、增查改删 |
| 23 | [关联、索引与执行计划](/lessons/day-23) | JOIN 和 EXPLAIN |
| 24 | [JdbcClient 与迁移](/lessons/day-24) | 应用重启后仍可查数据 |
| 25 | [事务、条件更新与并发](/lessons/day-25) | 审批状态与历史同时写入 |
| 26 | [审批、授权与审计](/lessons/day-26) | 权限场景与负例 |
| 27 | [配置、JAR 与部署](/lessons/day-27) | 可执行服务和故障诊断 |
| 28 | [请求幂等与重试](/lessons/day-28) | 并发验证与幂等方案 |
| 29 | [AI 辅助开发与代码审查](/lessons/day-29) | 受控的小范围修改和回归 |
| 30 | [从 Vue 到 MySQL 的结业验收](/lessons/day-30) | 端到端演示和测试证据 |

## 学完一节课的标准

走完每节的跟做练习，再关掉示例独立改一次。命令成功只是一部分，还要能解释输出、重现一条错误并定位它。如果某节依赖前一节的输出，就回到课末自查补上。遇到 AI 给出的解释，拿实际值与请求验证。

[从第 1 课开始](/lessons/day-01) · [打开结业项目手册](/project/)
