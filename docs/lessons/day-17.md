# 第 17 天 · REST 新建、资源设计与 HTTP 状态

**学完你能做什么**　写一条创建草稿的 POST，能阅读请求体、201、Location 和 JSON 响应。


## 要设计的是一份可联调的契约

GET 查询、POST 新建，同一个路径可以通过 HTTP 方法区分行为。用复数名词 purchases 表示集合，/purchases/1 表示一个具体资源。读取同一个资源通常不会改变它，新建则会分配 ID 并保存。

![ POST /api/purchases，{title, amount}，JSON 请求体；服务端生成，分配 ID、记录时间，初始状态 DRAFT；HTTP 201，Location 指向详情，响应正文含草稿 ](/figures/day-17.svg)

*新建请求先读入 JSON，再创建记录。服务端返回新编号和一个可访问的详情路径。*

| 接口 | 练习中用它做什么 | 成功状态 |
| --- | --- | --- |
| GET /api/purchases | 查列表 | 200 |
| GET /api/purchases/{id} | 查详情 | 200 |
| POST /api/purchases | 创建草稿 | 201 |
| POST /api/purchases/{id}/transitions | 提交或审批，持久化项目中实现 | 200 |
| GET /api/purchases/{id}/history | 查流转记录，持久化项目中实现 | 200 |

## 跟着做 1 · 读 Controller 的新建动作

~~~java
@PostMapping
ResponseEntity<Purchase> create(@Valid @RequestBody CreatePurchase body) {
    var purchase = service.create(body);
    return ResponseEntity.created(URI.create("/api/purchases/" + purchase.id()))
            .body(purchase);
}
~~~

@RequestBody 将 JSON 解析成 CreatePurchase，@Valid 校验这个输入，ResponseEntity 允许同时设置状态码、响应头及正文。服务层委托内存仓库分配 ID。创建请求只收标题和金额，ID、时间和初始状态由服务器设定。这三个字段将来需要从真实数据库和服务得到。

## 跟着做 2 · 在现有内存服务提交一张单

以下命令在 macOS/Linux 可直接使用：

~~~bash
curl -i http://127.0.0.1:8081/api/purchases \
  -H 'Content-Type: application/json' \
  -d '{"title":"冻存盒","amount":"26.80"}'
~~~

Windows PowerShell 可用：

~~~powershell
$body = @{ title = '冻存盒'; amount = '26.80' } | ConvertTo-Json
Invoke-WebRequest -Uri http://127.0.0.1:8081/api/purchases -Method Post -ContentType 'application/json' -Body ([Text.Encoding]::UTF8.GetBytes($body))
~~~

如果是刚启动的课堂服务，已有 ID 1 的样例，因此首次创建一般得到 ID 2。检查状态 201、Location: /api/purchases/2，再在浏览器地址栏访问 Location 对应的详情。实际编号以接口返回为准。

## 状态码不是业务描述的替代品

- 400 表示输入格式或字段约束失败，前端可以联系表单修正。
- 404 表示目标资源找不到。
- 409 表示操作与当前资源状态冲突，例如第二次批准已批准的采购单。
- 401、403 则与认证和授权有关，第 26 天会区分。

若前端发送 POST 后断网，不知道服务是否已经创建。再次发送可能生成两条草稿，前端按钮禁用也只能减少误点。第 28 天会讲可重试的幂等方案。

## 小练习与答案

发两次相同的创建请求，记录两个 Location。再用 GET 读取其中一条看看 ID 和金额。

::: details 看答案
两次正常 POST 会返回两个不同 ID，金额都是字符串 "26.80"。这是一条创建契约。若产品要求相同请求可安全重试，需要在接口和存储中实现请求键，而不能依赖标题去重。
:::

## 下课前自查

能用 curl 或 PowerShell 演示 GET 和 POST，知道如何从 HTTP 响应判断是否真正创建成功。[下一课 · 给失败请求返回可用信息](/lessons/day-18)
