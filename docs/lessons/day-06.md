# 第 6 天 · 调试与边界

**学完你能做什么**　从异常堆栈定位源行，用 IDE 复现并修复一个真实的 off-by-one 错误。


## 程序出错时先看哪一行

在 Vue 的报错里，你会找自己的组件名和文件。Java 异常堆栈类似。通常先读第一行的异常类型和消息，再找最靠近顶部的项目代码行。遇到包装异常时继续查看 Caused by。不要只看 IDE 的红色提示，把具体输入也记下来。

![ 调用参数，index = 2，想取第三项；检查允许区间，长度为 2，下标只有 0 和 1；明确报错，说明下标超出范围，数组保持原样 ](/figures/day-06.svg)

*读取下标之前先核对合法区间。长度是 2，最右的合法位置是 1。*

## 跟着做 1 · 主动触发错误

<<< ../../examples/basics/Day06Debug.java

~~~bash
java examples/basics/Day06Debug.java 1
java examples/basics/Day06Debug.java 2
~~~

第一条输出 9。第二条会显示 `IllegalArgumentException: 明细下标超出范围：2`，之后的堆栈包含 `Day06Debug.pickQuantity` 与 `main`。行号会随编辑变化，先点 pickQuantity 所在行。

## 跟着做 2 · 复现边界 bug 再修复

1. 暂时把 `index >= quantities.length` 改为 `index > quantities.length`。
2. 在 IDE 打开这个类的 Run Configuration，把 program arguments 设为 2。点 if 行左边的栏位设置断点，选择 Debug。
3. 调试器停下后，观察 index 是 2，length 也是 2。原来的 `>=` 会成立，改后的 `>` 为 false。用 Step Over 执行这一行，观察接下来走向 `return quantities[index]`。
4. 再运行会看到 ArrayIndexOutOfBoundsException。恢复 `>=`，同一输入应该回到我们给出的可读错误。恢复后再试合法下标 1。

没有 IDE 时，也能在 if 前临时打印 index 和 length 来进行同样的推理。正式提交前删掉调试输出。

## 给边界写一张小表

| 输入 | 应观察到 |
| --- | --- |
| 长度 2，下标 0 | 5 |
| 长度 2，下标 1 | 9 |
| 长度 2，下标 -1 或 2 | 自定义异常 |
| 长度 0，下标 0 | 自定义异常 |

调试过程先有失败输入，再改一处条件，最后用原输入和相邻的合法值回归。第 13 天会让 JUnit 把这些断言自动化。

## 小练习与答案

把数组改成只有一项，输入 1，会发生什么？想让输入 1 表示“用户看到的第一行”，应该在哪一层换算？

::: details 看答案
程序下标 1 越界。输入层可以检查行号从 1 起，然后把用户行号减 1 转给数组函数。把两种编号约定写清楚，避免有人再次减 1。
:::

## 下课前自查

给别人一条可复现的命令，展示错误、根因和回归结果。[下一课 · 完成第一个小程序](/lessons/day-07)
