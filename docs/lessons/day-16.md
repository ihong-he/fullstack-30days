# 第 16 天 · 分层与第一条采购详情接口

**学完你能做什么**　从地址栏加载离心管详情，追踪 Controller、Service 和 Repository 各做哪一步。


## 一个 HTTP 请求在服务器里走哪条路

假如 Vue 表格点击一条申请打开详情。浏览器发 GET /api/purchases/1，后端要返回那个 ID 的申请。如果 Controller 在一个方法里做 HTTP、查库和审批判断，改动任何一部分都会影响整段逻辑。先把职责分成三个普通 Java 对象，后面才容易把数据源换成 MySQL。

![ Controller，GET /api/purchases/1，接收路径 ID；Service，查找或判定不存在，按业务语义处理结果；Repository，内存 Map 查键 1，返回已有记录 ](/figures/day-16.svg)

*浏览器只认识 URL 和 JSON。Spring 控制器接住 HTTP，业务服务与仓库各负责一段 Java 调用。*

~~~mermaid
sequenceDiagram
  participant U as 浏览器
  participant C as Controller
  participant S as Service
  participant R as Repository
  U->>C: GET /api/purchases/1
  C->>S: get(1)
  S->>R: find(1)
  R-->>S: Optional 内有数据
  S-->>C: Purchase
  C-->>U: HTTP 200 与 JSON
~~~

## 跟着做 1 · 沿着最小实现阅读

打开 web-lab 下的 `src/main/java/dev/fullstack/weblab`。先在 LabPurchaseController 找到：

~~~java
@GetMapping("/{id}")
Purchase get(@PathVariable @Positive long id) {
    return service.get(id);
}
~~~

类上还有 `@RequestMapping("/api/purchases")`，两段会拼成实际路径。@PathVariable 把路径里的文本 1 转成 long。@Positive 确保 ID 是正数。这里的 get 方法只负责进入应用。

再到 LabPurchaseService 搜索 get。它是薄薄的一行规则：

~~~java
Purchase get(long id) {
    return repository.find(id).orElseThrow(() -> new PurchaseNotFound(id));
}
~~~

`Optional` 在上一周见过。`orElseThrow` 让查无数据变成清晰的业务异常。MemoryPurchases 用 Map 模拟一个数据表，ID 是键；仓库注解让容器管理这个对象。容器创建 Service 时发现构造器需要 MemoryPurchases，于是注入已有 Bean。构造器注入的想法和第 9 天传入 Notifier 相同。

## 跟着做 2 · 检查三种详情请求

启动 web-lab 后，在另一个终端执行：

~~~bash
curl -i http://127.0.0.1:8081/api/purchases/1
curl -i http://127.0.0.1:8081/api/purchases/99999
curl -i http://127.0.0.1:8081/api/purchases/abc
~~~

第一条返回 200。正文包括 id=1、title=离心管、amount="39.80"、status=DRAFT 和 createdAt。第二条返回 404，因为 ID 格式正确但仓库没记录。第三条返回 400，因为无法绑定成 long。第 18 天会展开错误转换是怎么做到的。

## 自己搭一条相同链路

若你使用第 15 天的空白小工程，按这个顺序加入课堂目录中的类：LabModels、MemoryPurchases、PurchaseNotFound、LabPurchaseService、LabPurchaseController、LabErrorHandler。文件中的完整代码还包括后面会讲的新建与分页。第一次练习时，先跑这三条请求，把注意力放在 get 路径。

## 小练习与答案

在 MemoryPurchases 中增加一条可查询的预置记录。先想清楚 ID 生成器是否也要改，再运行 GET 验证。

::: details 看答案
给 Map 加上 2L 对应的新 Purchase，同时把 AtomicLong 初值调整为 2，保证第一次 POST 生成 3。若只增加预置 ID 而不调整序列，下一课的新建可能覆盖 ID 2。恢复种子后再跟随教材输出。
:::

## 下课前自查

能在每一层设一个断点，从 URL 中的 1 跟到 Map 键，再跟回 JSON。[下一课 · 从查询到创建](/lessons/day-17)
