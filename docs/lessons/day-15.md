# 第 15 天 · Spring Boot 从零启动

**学完你能做什么**　启动一个无需数据库的 Java 服务，解释 Maven、Spring 容器与内嵌 HTTP 服务器怎样协作。


## 从 main 到一个能接请求的程序

第 1 天的 main 打完两行就结束了。服务端同样从 main 开始，但会启动一个一直运行、等待请求的 HTTP 服务器。Spring 管理组件之间的关系。Spring Boot 提供 starter、合理的默认配置和可执行 JAR，让我们少做组装工作。

![ 运行 main，LabApplication，SpringApplication.run；Spring 装配，扫描 Controller，建立路由映射；HTTP 服务，127.0.0.1:8081，GET /hello ](/figures/day-15.svg)

*JVM 启动 main，Spring 建立对象和路由，内嵌服务器在 8081 接收浏览器请求。*

我们的主代码用 JDK 21 和 Spring Boot 3.5.16，先练维护常见 3.x 项目时会遇到的写法。该版本线已结束开源支持。开发新的生产系统时，应按团队要求采用仍维护的 Spring Boot 版本，并跟随该版本的文档升级。[Spring Boot 3.5 发布说明](https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now/)

## 跟着做 1 · 认识最小项目

打开 `examples/web-lab`。这是第 15–21 天的课堂项目，不需要 MySQL。POM 使用 Boot parent 管理依赖版本，`spring-boot-starter-web` 带来 Spring MVC、JSON 转换器与默认内嵌 Tomcat。后面的 starter-validation、starter-test 分别服务于校验和测试。查看 `application.properties`，它设置本地地址和 8081 端口。

<<< ../../examples/web-lab/src/main/java/dev/fullstack/weblab/LabApplication.java

`@SpringBootApplication` 告诉 Spring Boot 从入口所在的包扫描组件并应用自动配置。保持课堂类在 `dev.fullstack.weblab` 或其子包下。Bean 是由 Spring 容器管理的对象，可以是一个控制器、服务或仓库。第 16 天用构造器把这三个 Bean 连起来。

## 跟着做 2 · 写第一条 GET 路由

<<< ../../examples/web-lab/src/main/java/dev/fullstack/weblab/HelloController.java

@GetMapping 把 GET /hello 映射给 hello 方法。@RestController 让返回的 Map 被序列化为 HTTP 响应正文。你只构造了 Java 对象，JSON 括号和引号由转换器写入。

~~~bash
cd examples/web-lab
mvn spring-boot:run
~~~

看到 Tomcat 监听 8081 后，保持这个终端运行，再开一个终端：

~~~bash
curl -i http://127.0.0.1:8081/hello
~~~

也可以用浏览器访问该地址。预期状态码为 200，响应正文如下：

~~~json
{"message":"Hello Java"}
~~~

Maven 第一次启动较慢，需要下载依赖。如果你要自己从空目录重搭，可从仓库复制这个课堂项目的 [pom.xml](https://github.com/ihong-he/fullstack-30days/blob/main/examples/web-lab/pom.xml)，再仅创建入口、HelloController 和 application.properties，就能得到这一课的最小工程。

## 诊断启动失败

| 现象 | 做什么 |
| --- | --- |
| Maven 指向其他 Java 版本 | 用 mvn -v 确认 Java home，切到 21 |
| Port 8081 was already in use | 停掉占用进程，或在课堂配置改端口并用新端口请求 |
| /hello 返回 404 | 核对方法映射、端口和 Controller 的包归属 |
| 连接被拒绝 | 服务可能尚未启动，先看终端中最早的失败原因 |

## 小练习与答案

复制 /hello 里的方法，新增 GET /about，返回服务名 procurement-web-lab。保持现有 /hello 可用。

::: details 看答案
用新的方法名和新的 `@GetMapping("/about")`，返回 `Map.of("name", "procurement-web-lab")`，保存后重启服务。访问 /about 应得到 200 与对应 JSON。
:::

## 下课前自查

能从入口类顺着说到路由、服务器和响应，并知道何时需要重启应用。[下一课 · 用三层代码处理一次 GET](/lessons/day-16)
