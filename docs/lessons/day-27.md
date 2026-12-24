# 第 27 天 · 配置、JAR、日志与部署

**学完你能做什么**　打包并启动 Spring Boot JAR，用配置、健康检查和日志定位四种失效场景。


## 开发时运行与交付有什么变化

mvn spring-boot:run 便于边写边启动。交付给其他开发者时，一个可执行 JAR 加上线配置更容易复现。Spring Boot Maven 插件把项目依赖与业务代码一起打到可运行产物中。

![ 构建，Maven package，产出采购 API JAR；运行，java -jar，读取环境变量；诊断，健康端点与日志，定位服务和依赖 ](/figures/day-27.svg)

*JAR 固定程序版本，运行环境提供数据库和端口等配置。健康检查验证应用能否服务。*

## 跟着做 1 · 打包并运行

在 `examples/procurement-api` 执行前停掉已占用 8080 的课程 API。正式交付应在独立测试库执行 `mvn -B verify`。此处若只演示打包和启动，可以先用跳过测试的 package，再单独保留测试报告。

~~~bash
mvn -B -DskipTests package
export DB_PASSWORD='第 22 天设置的应用账号密码'
java -jar target/procurement-api-1.0.0.jar
~~~

另开终端查健康：

~~~bash
curl -i http://127.0.0.1:8080/actuator/health
~~~

预期 HTTP 200 和 `{"status":"UP"}`。然后请求业务列表，确认能读到 MySQL。已有本地 MySQL 实例可显式配置 DB_URL、DB_USER、DB_PASSWORD。把敏感配置交给运行环境，业务启动日志和提交历史中不要出现密码。

## 跟着做 2 · 练习按层排查

| 现象 | 先看这里 | 常见修复 |
| --- | --- | --- |
| 8080 被占用 | Spring 启动日志 | 停止旧进程或换端口 |
| Access denied | 数据库连接异常 | 检查账号、密码和库访问权限 |
| Flyway 校验失败 | 迁移历史和脚本版本 | 比对原迁移，后续变更用新版本 |
| 反代 502 | 上游地址和应用健康 | 从服务所在机器直连 API |
| API 返回 409 | 响应 code 与审计 | 检查对象状态是否已变化 |

只在自己的课堂容器演练：保持应用运行，用 `docker compose stop mysql` 暂停练习数据库后再请求 health，等待连接检查失败。然后执行 `docker compose start mysql` 恢复，并等 API 回到 UP。复现问题时记录请求时间、业务 ID、状态和异常上下文。

## 部署企业应用时的最小清单

JVM 主机、数据库、环境变量、迁移执行身份、健康检查、日志定位方式与备份恢复都是运行必要条件。日志记录请求 ID、业务 ID、状态与耗时，避免输出敏感字段。静态课程和 Vue 页面可以托管为前端文件；Spring Boot 需要独立 JVM 环境，生产的 /api 路径通常由反向代理转发至服务。课程 API 采用本地演示身份，公开部署前须接入真实认证、授权和受支持的框架版本。

## 小练习与答案

health 是 UP，但 GET /api/purchases/99999 显示 404。先查服务健康还是业务数据？

::: details 看答案
健康检查已确认进程可用，这条是业务查询找不到记录。先校验 ID 和当前 DB_URL 指向的环境，再查响应 code 和表中数据。
:::

## 下课前自查

能从 JAR 本地启动并说明 MySQL 和配置来源，出现请求失败时知道优先查看哪一层。[下一课 · 并发与重试](/lessons/day-28)
