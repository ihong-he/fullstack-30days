# 第 16 天 · 分层与第一个 REST 接口

## 概念与示例

Controller 解析 HTTP 并返回状态，Service 执行业务规则，Repository 负责读写数据。DTO 定义 JSON 的公开字段。把控制层叫作路由处理器即可，它与前端路由的输入输出不同。

```mermaid
sequenceDiagram
  participant U as Vue 页面
  participant C as Controller
  participant S as Service
  participant R as Repository
  participant D as MySQL
  U->>C: GET /api/purchases/42
  C->>S: 查询详情
  S->>R: 按主键查找
  R->>D: SELECT
  D-->>R: 数据行
  R-->>S: 申请数据
  S-->>C: 响应 DTO
  C-->>U: 200 与 JSON
```

```java
@GetMapping("/{id}")
PurchaseView get(@PathVariable long id) {
    return service.get(id);
}
```

把方法放在带 `@RequestMapping("/api/purchases")` 的类内。练习阶段可让 Service 返回固定 DTO；[实战项目](/project/) 使用 Repository 查库。

## 动手练习

给之前的独立项目加一个详情接口，先让 Service 返回固定记录。

## 验收

请求 /api/purchases/42 得到详情，Controller 只处理 HTTP 入口，数据生成逻辑在 Service。
