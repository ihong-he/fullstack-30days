# 第 18 天 · DTO 校验与异常响应

## 概念与示例

Spring Boot 3 使用 Jakarta Validation。用 `@Valid` 处理字段约束，用 Service 处理依赖当前数据库状态的业务规则。DTO 的独立字段能避免客户端写入审批状态。

```java
public record CreatePurchase(
        @NotBlank @Size(max = 120) String title,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2)
        BigDecimal amount
) {}
```

`@RestControllerAdvice` 接住参数错误、找不到记录和状态冲突，应用统一输出 `code`、`message` 与字段错误。与 Axios 的错误处理配套，客户端按稳定的 code 和字段名分支，服务端日志保存技术诊断信息。

```json
{
  "code": "VALIDATION_ERROR",
  "message": "请求参数校验失败",
  "fields": { "title": "不能为空" }
}
```

输出消息跟随校验器语言和字段约束，前端提示应优先使用实际接口字段。

## 动手练习

提交空标题、零金额和三位小数，观察对应字段错误。

## 验收

非法请求返回 400，响应能关联表单字段，堆栈与 SQL 不会出现在响应中。
