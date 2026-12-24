# 第 4 天 · 方法和参数

## 概念与示例

方法签名包含方法名和参数类型。重载使用不同的参数列表。一个方法尽量表达一个业务动作，并通过参数接收依赖数据。

```java
static int boxesNeeded(int count, int capacity) {
    if (count < 0 || capacity <= 0) {
        throw new IllegalArgumentException("数量或容量无效");
    }
    int fullBoxes = count / capacity;
    return fullBoxes + (count % capacity == 0 ? 0 : 1);
}
```

把方法放在 `public class Hello` 里，从 `main` 调用。Java 按值传参。对象参数传的是引用的副本，修改对象属性能影响调用方看到的对象，把形参重新赋值则不会替换调用方变量。静态方法属于类，实例方法可以读取当前对象状态。

## 动手练习

调用 boxesNeeded(0, 12)、boxesNeeded(12, 12)、boxesNeeded(13, 12)，再传入容量 0。

## 验收

前三次得到 0、1、2，非法容量得到一条可读错误。
