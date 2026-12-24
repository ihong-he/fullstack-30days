# 第 6 天 · 调试与边界

## 概念与示例

用断点暂停程序，观察参数和局部变量，用 Step Over 执行当前行、Step Into 进入方法。异常堆栈先找项目包名中的第一行，再查看 `Caused by` 追踪根因。

```java
static int pickQuantity(int[] quantities, int index) {
    if (index < 0 || index >= quantities.length) {
        throw new IllegalArgumentException("采购明细下标超出范围");
    }
    return quantities[index];
}
```

| 输入 | 预期 |
| --- | --- |
| `{5, 9}, 0` | 5 |
| `{5, 9}, 1` | 9 |
| `{5, 9}, 2` | 异常 |
| `{}, 0` | 异常 |

先构造最小输入，观察边界的错误分支，再调整逻辑。打印日志适合记录事件，调试器适合观察执行过程。

## 动手练习

临时把 >= 改为 >，在 IDE 中复现并定位数组越界，再改回正确版本。

## 验收

能够根据调用栈找到出错方法，也能解释为何最后一个合法下标是 length - 1。
