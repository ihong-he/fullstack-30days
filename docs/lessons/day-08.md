# 第 8 天 · 类、对象与封装

**学完你能做什么**　把标题和状态组合成一个采购对象，让提交规则从数据自身得到保证。


## 从一个实际 bug 开始

假如页面调用后端，直接传进 `status: APPROVED`。如果对象允许任何人设置状态，一张草稿就可能直接变成已批准。我们希望“只能草稿提交”成为类自己的约束，无论入口是网页、CLI 还是测试。

类是字段和行为的定义，对象是运行时的一份数据。construct 构造器在 `new` 时执行，最适合建立一份初始有效状态。把字段设为 private，把规则写进方法，称为封装。

![ 类 Purchase，定义标题、状态，定义 submit 行为；实例 · 离心管，调用 submit()，SUBMITTED；实例 · 移液枪，没有调用 submit()，仍然是 DRAFT ](/figures/day-08.svg)

*两个对象由同一个类创建，但各自持有状态。提交离心管不会改变移液枪。*

## 跟着做 · 开两张单，只提交一张

<<< ../../examples/basics/Day08Purchase.java

~~~bash
java examples/basics/Day08Purchase.java
~~~

~~~text
离心管 SUBMITTED
移液枪 DRAFT
~~~

`private final String title` 表示对象的标题只能初始化一次。构造器里的 `this.title` 指该对象的字段，右边 `title` 是传入参数。status 需要改变，因此没有加 final，但外部没法任意写它。状态固定在有限集合中，选用 enum，拼错 `SUBMITED` 会直接编译失败。

对比前端对象的 `{title, status}`。数据本身不会告诉谁可以改值。在 Java 里依赖者只会看到可调用的方法。这里的嵌套类只是为了把教学例子装进一份文件，实际应用中通常拆成不同的 .java 文件。

## 字段应该放在哪个范围

| 修饰符 | 可见范围的一般理解 |
| --- | --- |
| private | 类的内部 |
| 无修饰符 | 同一个包 |
| protected | 同包及满足继承访问规则的子类 |
| public | 可被外部调用的公开 API |

如果只是把数据交给另一层，可以用 `record PurchaseSummary(long id, String title) {}`。record 提供同名访问方法以及 equals、hashCode 等。record 的字段不能重新赋值；如果字段是可变 List，对象内部仍需做安全拷贝。

## 小练习与答案

在 first.submit() 之后再调用一次并运行。然后思考为什么不设计一个公共方法 `setStatus(Status status)`。

::: details 看答案
第二次抛 IllegalStateException。submit 自己校验了当前状态。公开 setter 会允许调用方直接跳过流程。后面实现批准时，应该用 approve() 表达规则，并且只允许从 SUBMITTED 进入 APPROVED。
:::

## 下课前自查

能说清 title 为什么用 final、status 为什么是 private、为什么两个对象状态独立。[下一课 · 让业务逻辑依赖接口](/lessons/day-09)
