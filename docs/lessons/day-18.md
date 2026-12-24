# 第 18 天 · DTO 校验、异常与统一错误响应

**学完你能做什么**　让错误输入收到 400 和字段消息，查无资源收到 404，理解 JSON 解析和校验的先后。


## 浏览器上的校验为什么还不够

Vue 表单可以挡住空标题，但用户也能用脚本直接发接口，其他系统也可能绕过页面调用。如果后端收下非法值，坏数据会进入数据库。因此前端负责即时反馈，后端负责保护接口契约。

DTO 是跨应用边界传输的数据结构。CreatePurchase 只有创建表单需要的两个字段，Java 字段类型和注解决定输入期望。实际写入时还会把标题两端空白去掉。

![ HTTP 格式，JSON 能否解析，坏格式 → 400；DTO 字段，标题、金额是否有效，字段错误 → 400；业务层，资源与状态是否允许，404 或 409 ](/figures/day-18.svg)

*先读入 JSON，再验证字段，最后进入业务代码。三层分别回答格式、值、业务规则的问题。*

## 跟着做 1 · 阅读校验约束

<<< ../../examples/web-lab/src/main/java/dev/fullstack/weblab/LabModels.java

`@NotBlank` 拒绝 null、空串或纯空白，@Size 限制标题长度。@NotNull 要求金额存在，@DecimalMin 要求最小 0.01，@Digits 控制最多十位整数和两位小数。它们来自 jakarta.validation。需要同时确认 Controller 参数标了 @Valid，并引入了 validation starter。

## 跟着做 2 · 用三种错误观察顺序

~~~bash
curl -i http://127.0.0.1:8081/api/purchases \
  -H 'Content-Type: application/json' -d '{"title":"","amount":"0.00"}'
curl -i http://127.0.0.1:8081/api/purchases \
  -H 'Content-Type: application/json' -d '{"title":'
curl -i http://127.0.0.1:8081/api/purchases/99999
~~~

第一条是合法 JSON 和合法字段类型，但值违反约束，得到 400 与 VALIDATION_ERROR。第二条 JSON 没写完，得到 400 与 MALFORMED_REQUEST。第三条路径绑定成功，业务查询找不到，得到 404 与 PURCHASE_NOT_FOUND。

~~~json
{
  "code": "VALIDATION_ERROR",
  "message": "请求参数校验失败",
  "fields": {"title": "不能为空", "amount": "最小值为 0.01"}
}
~~~

字段消息可能因校验器语言和版本有所不同。用稳定的 code 与字段 key 做前端逻辑，不要用整句报错文本判断业务分支。

## 跟着做 3 · 认识集中异常处理

打开 `LabErrorHandler.java`。@RestControllerAdvice 将规则应用给多个 Controller，@ExceptionHandler 按异常类型选方法。这里负责把 `PurchaseNotFound` 转成 404，把校验异常拆出字段错误，并把 JSON 解析问题映射成 400。未知异常应保留服务端诊断信息；不要把堆栈、数据库地址等细节直接放进响应。

## 小练习与答案

发金额 "12.345" 和 "abc" 两条请求，预测哪条有 fields.amount。再试不提供 amount 字段。

::: details 看答案
"12.345" 可解析为 BigDecimal，但违反位数约束，因此有 fields.amount。"abc" 在解析请求体时就失败，走 MALFORMED_REQUEST。缺少 amount 会触发 @NotNull。
:::

## 下课前自查

能通过状态码、code、fields 给 Vue 表单做错误回显，也能说出一个失败请求停在哪一层。[下一课 · 列表分页与筛选](/lessons/day-19)
