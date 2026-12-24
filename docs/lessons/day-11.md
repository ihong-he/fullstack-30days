# 第 11 天 · 异常与资源释放

**学完你能做什么**　从文件读取一行采购标题，能区分受检异常、运行时异常和资源关闭。


## 异常会沿调用栈向上走

仓管给你一个文本文件，第一行是申请标题。操作可能两处失败：文件没找到，或者文件内容为空。程序不应该拿一个空字符串当成功结果。让失败类型和消息随着异常返回，可以给调用方足够的信息。

IOException 属于受检异常。编译器要求当前方法用 try/catch 处理，或在签名上用 throws 向上声明。IllegalArgumentException 继承 RuntimeException，通常用于告诉调用者“这份输入不符合要求”，编译器不强制声明它。

![ 打开文件，Files.newBufferedReader，文件不存在 → IOException；读取首行，reader.readLine()，首行为空 → 参数异常；关闭与反馈，try-with-resources，成功或失败都关闭资源 ](/figures/day-11.svg)

*同一条读取路径可能在打开文件时失败，也可能读到了不合法的内容，异常类型帮助调用方分辨。*

## 跟着做 · 分别运行正确、空内容和缺失文件

<<< ../../examples/basics/Day11ReadTitle.java

在仓库根目录建两个练习文件。macOS/Linux 可用：

~~~bash
printf '实验耗材采购\n' > course-title.txt
printf '\n' > course-empty.txt
~~~

Windows PowerShell 可用：

~~~powershell
Set-Content course-title.txt '实验耗材采购' -Encoding utf8
Set-Content course-empty.txt ''
~~~

~~~bash
java examples/basics/Day11ReadTitle.java course-title.txt
java examples/basics/Day11ReadTitle.java course-empty.txt
java examples/basics/Day11ReadTitle.java no-such-file.txt
~~~

第一条打印标题，第二条显示“首行没有标题”，第三条由文件系统报错并给出路径。Windows PowerShell 5.1 写 UTF-8 可能带 BOM。如果首行比较发现多出不可见字符，可用 IDE 保存为 UTF-8 无 BOM 或用 PowerShell 7 的 utf8NoBOM。

## 一步步读 try

1. try (...) 中声明的 reader 是资源。它实现 AutoCloseable。
2. 离开块时，无论正常 return 还是抛异常，Java 都尝试调用 close。
3. readTitle 负责读取并定义约束，main 是程序边界，负责将异常映射为可读消息与退出码。
4. 若要把底层异常包装成业务异常，保存 cause，例如 `throw new IllegalStateException("读取采购配置失败", e);`，便于后续定位。

不要把 `catch (Exception ignored) {}` 当作修复。错误被吞会使调用者拿不到失败证据。也不要在多个层级重复打印同一异常。在 REST 服务里，第 18 天会把可预期异常集中转换成 HTTP 状态和 JSON。

## 小练习与答案

把 `try (var reader = ...)` 改成普通赋值，想一想读取抛异常时谁来关文件，再恢复代码。

::: details 看答案
普通赋值不会自动 close。如果你手动在 return 前关闭，异常分支可能绕过这行。try-with-resources 在离开作用域时关闭资源，适用于文件、流与许多数据库资源。
:::

## 下课前自查

能指出哪两个错误来自不同层，并解释为什么主程序处理消息而读取方法只负责读和声明失败。[下一课 · 批量过滤与聚合](/lessons/day-12)
