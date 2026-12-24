# 第 17 天 · 资源设计与 HTTP 状态

## 概念与示例

用名词描述资源，状态动作根据业务含义设计。例子把审批历史设计成子资源，提交与批准共用状态操作入口。

| 行为 | 请求 | 成功 | 常见失败 |
| --- | --- | --- | --- |
| 新建草稿 | POST /api/purchases | 201 与 Location | 400 |
| 列表 | GET /api/purchases?page=1&size=20 | 200 | 400 |
| 详情 | GET /api/purchases/{id} | 200 | 404 |
| 审批动作 | POST /api/purchases/{id}/transitions | 200 与申请快照 | 400、404、409 |
| 审批记录 | GET /api/purchases/{id}/history | 200 | 404 |

```java
@PostMapping
ResponseEntity<PurchaseView> create(@Valid @RequestBody CreatePurchase body) {
    var purchase = service.create(body);
    return ResponseEntity.created(URI.create("/api/purchases/" + purchase.id()))
            .body(purchase);
}
```

`400` 表示输入格式或约束不符，`401` 表示缺少有效认证，`403` 表示无权操作，`404` 表示资源不存在，`409` 表示与资源当前状态冲突。POST 默认不承诺幂等，客户端处理超时重试前需确认契约。

## 动手练习

把新建请求加入 IDE HTTP 文件或 Postman，检查实际返回的状态码和 Location。

## 验收

同一套 API 能清楚区分创建成功、没有该 ID 和状态冲突。
