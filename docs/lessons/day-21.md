# 第 21 天 · 接口测试与阶段交付

## 概念与示例

测试按边界拆分。JUnit 验证状态流转规则，MockMvc 验证 HTTP 绑定和响应，连接真实 MySQL 的集成测试验证 SQL、迁移与事务。

```java
mockMvc.perform(post("/api/purchases")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"title":"","amount":"25.00"}
            """))
    .andExpect(status().isBadRequest())
    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
```

完整项目的 `PurchaseApiTest` 需启动 MySQL。也可以从独立练习项目使用 `@WebMvcTest` 对 HTTP 层做切片测试，配合替身模拟 Service。采用 Given / When / Then 描述准备、执行与断言。

## 动手练习

为列表参数超限和详情不存在新增断言，再用 curl 验证一个正常请求。

## 验收

测试失败时能区分请求绑定、业务错误和数据库连接错误。
