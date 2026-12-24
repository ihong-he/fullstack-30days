# 第 21 天 · MockMvc 测试与阶段交付

**学完你能做什么**　独立测试 HTTP 路由、JSON 字段、校验与错误状态，掌握运行测试和读失败报告的办法。


## 手工请求与自动测试如何互补

刚开始写接口时，用 curl 很直观。后来有十几条契约，每次改代码都点一遍容易漏掉。MockMvc 让测试像前端一样发请求，在 Spring MVC 的分发、校验和转换环节走一遍。它不会为了这项测试打开实际端口，你不必提前启动服务。

![ 准备请求，POST、JSON 和 Content-Type，复用真实接口契约；Spring MVC，路由与 DTO 校验，调用内存业务服务；断言结果，状态、头部、JSON 路径，自动确认预期 ](/figures/day-21.svg)

*MockMvc 在同一个测试进程内驱动 Spring MVC，经过绑定、校验和异常处理，再检查响应。*

## 跟着做 1 · 读一个失败路径测试

~~~java
mvc.perform(post("/api/purchases")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"","amount":"0.00"}
                        """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
        .andExpect(jsonPath("$.fields.title").exists());
~~~

先准备 POST 与 JSON，再执行 HTTP 分发，最后断言 400、错误编码和 title 字段。只断言 400 不够，JSON 解析报错也可能是 400；同时断言 code 才能区分它是否经过了字段校验。

仓库里的完整类 `examples/web-lab/src/test/java/dev/fullstack/weblab/LabApiTest.java` 用 @SpringBootTest 启动 Web 课堂应用的 Spring 上下文，用 @AutoConfigureMockMvc 拿到 MockMvc。读取样例、新建和筛选都走内存仓库。第 25 天会跑连接真实 MySQL 的相似测试，验证 SQL 和事务。

## 跟着做 2 · 执行并解读输出

~~~bash
mvn -f examples/web-lab/pom.xml -Dtest=LabApiTest test
~~~

输出应显示 3 个测试通过。想复现一次失败，把断言 `isCreated()` 暂时改成 `isOk()`。错误会显示期望 200、实际 201。恢复程序，然后在 `examples/web-lab/target/surefire-reports` 中找测试报告。

| 层级 | 这个阶段的示例 | 最适合发现 |
| --- | --- | --- |
| 普通 JUnit | 第 13–14 天，没有 Spring | 业务规则错误 |
| MockMvc + 内存数据 | LabApiTest | 请求绑定、校验、JSON 契约 |
| MockMvc + 真实 MySQL | PurchaseApiTest | SQL、迁移、事务和并发数据状态 |
| 浏览器联调 | Vue 页面 | 代理、表单、可见状态和真实请求 |

## 小练习与答案

给列表加一条测试：`size=101` 应返回 400，并确认错误 code。

::: details 看答案

~~~java
mvc.perform(get("/api/purchases").param("size", "101"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
~~~

对照 Day 19 中 @Max(100) 的来源，再试 size=100。手工核对两个输入后再提交测试。
:::

## 阶段验收

能在没有 MySQL 的情况下跑起 8081，创建草稿、按页查询、查看详情、拿到 400 和 404，并在 Vue 里展示出来。接下来把这些接口行为保持住，将内存数据换成 MySQL。[下一课 · 建库、建表与 SQL](/lessons/day-22)
