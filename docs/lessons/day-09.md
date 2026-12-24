# 第 9 天 · 接口、继承与多态

**学完你能做什么**　用两个通知实现验证同一段审批逻辑，并理解接口、重写与组合。


## 把审批规则和通知渠道分开

审批完成后要提醒仓管。今天我们只打印，测试想捕获消息，将来可能改成企业通信通知。如果审批服务里面自己创建具体通知类，每换一种渠道都得修改业务逻辑。把需要的能力写成接口，就能先决定“要通知”，再决定“如何通知”。

![ 审批服务，已批准申请 #42，只发出消息；通知接口，send(message)，约定输入和动作；选择实现，控制台或记录器，运行时调用对应实现 ](/figures/day-09.svg)

*审批服务看到的只有 Notifier 的 send 方法。构造时换一种实现，业务代码不必认识具体通知渠道。*

## 跟着做 · 用同一个服务做两次通知

<<< ../../examples/basics/Day09Notifier.java

~~~bash
java examples/basics/Day09Notifier.java
~~~

~~~text
批准申请 #42
[批准申请 #43]
~~~

第一行由 ConsoleNotifier 直接打印。第二行来自 main 输出记录器里保存的列表。ApprovalService 的 `notifier.send(...)` 两次写法一模一样，实际对象不同，运行时执行的实现也不同。这就是多态的一种用法。

`implements` 是类承诺实现接口。实现方法需要 public，因为接口方法对使用者公开。`@Override` 帮编译器检查是否真的重写了一个已有方法。同一个类也能实现多个接口。

## 类继承什么时候用

`extends` 表示子类继承父类。例如 `class ColdStorageRequest extends BaseRequest` 只有在冷库申请确实可以作为一种基础申请使用时才合理。一个类只有一个直接父类。抽象类可以持有公共字段和部分行为，用 abstract 方法要求子类补细节。如果只是“一个服务拥有通知能力”，构造器传入 Notifier 的组合关系更直接。

这段例子已经用到了依赖注入的想法。创建依赖对象的责任交给外部。到了 Spring，容器可以替你把这种连接装配起来。

## 小练习与答案

增加一种“丢弃通知”的实现，适合本地批量数据回放。禁止改 ApprovalService，试着让它运行。

::: details 看答案

~~~java
static final class NoOpNotifier implements Notifier {
    @Override
    public void send(String message) {
        // 回放模式无需实际发通知
    }
}
~~~

构造 `new ApprovalService(new NoOpNotifier())`，再调用 approved。服务没有更换签名，调用时不会打印任何东西。
:::

## 下课前自查

能发现何时用接口屏蔽可替换实现，并说出测试用记录器为什么比检查控制台输出容易。[下一课 · 用集合整理多条数据](/lessons/day-10)
