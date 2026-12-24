# 第 9 天 · 接口、继承与多态

## 概念与示例

接口描述调用方依赖的行为。在前端你可能为真实 API 和 Mock 提供同一种 service 接口，Java 也可以通过接口替换实现。

```java
interface ApprovalNotifier {
    void notifyApproved(long requestId);
}

final class ConsoleNotifier implements ApprovalNotifier {
    @Override
    public void notifyApproved(long requestId) {
        System.out.println("已批准：" + requestId);
    }
}

final class ApprovalService {
    private final ApprovalNotifier notifier;

    ApprovalService(ApprovalNotifier notifier) {
        this.notifier = notifier;
    }

    void announce(long requestId) {
        notifier.notifyApproved(requestId);
    }
}
```

`extends` 用于继承，`implements` 用于实现接口。重写在运行时按实际实例选择行为。审批通知适合组合，一个审批服务可以接收不同通知实现。抽象类适合多个确实拥有共同状态或实现的子类。

## 动手练习

写一个 RecordingNotifier 保存最近收到的编号，将它传给 ApprovalService。

## 验收

服务调用代码保持一致，两种实现均能收到申请编号。
