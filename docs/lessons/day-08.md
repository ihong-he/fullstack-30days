# 第 8 天 · 类、对象与封装

## 概念与示例

类描述状态和行为，对象是某一次采购申请的实例。字段设为 `private`，由构造器建立有效状态，通过 `submit()` 表达业务动作。访问范围包含 `public`、`protected`、包级和 `private`。

```java
enum Status { DRAFT, SUBMITTED, APPROVED, REJECTED }

final class PurchaseRequest {
    private final String title;
    private Status status = Status.DRAFT;

    PurchaseRequest(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        this.title = title.strip();
    }

    String title() { return title; }
    Status status() { return status; }

    void submit() {
        if (status != Status.DRAFT) {
            throw new IllegalStateException("只有草稿能够提交");
        }
        status = Status.SUBMITTED;
    }
}
```

记录型数据可用 `record` 表达，如 `record PurchaseSummary(long id, String title) {}`。record 的组件引用不可重新赋值，组件内部如果是可变对象，仍需防御性拷贝。

## 动手练习

添加 approve() 并限制只有 SUBMITTED 可以进入 APPROVED。

## 验收

构造时拒绝空标题，重复提交和直接批准草稿都抛出异常。
