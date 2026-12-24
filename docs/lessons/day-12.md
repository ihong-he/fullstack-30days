# 第 12 天 · Lambda、Stream 与 Optional

**学完你能做什么**　一步步把业务循环变成过滤、映射、去重和汇总，同时处理查无结果。


## 从熟悉的 Array.filter 开始

想要拿到数量大于 0 的 SKU 列表。普通循环的过程是读记录、判断数量、把符合条件的编码放进容器。Java Stream 用一串可命名的操作表达同样的事。

`line -> line.quantity() > 0` 是 Lambda。箭头左侧是参数，右侧是计算。方法引用 `Line::sku` 可以理解成 `line -> line.sku()` 的简洁形式。

![ 原始列表，A:3、B:0、A:2，三条明细；过滤再映射，正数行剩两条，SKU 得到 A、A；终止操作，distinct + toList，得到 [A] ](/figures/day-12.svg)

*先按数量过滤，再提取 SKU 并去重。不同的输出要使用各自的 Stream 管道。*

## 跟着做 · 同一批数据算三种结果

<<< ../../examples/basics/Day12Streams.java

~~~bash
java examples/basics/Day12Streams.java
~~~

~~~text
[A]
5
0
~~~

第一条管道只要编码：filter 后是 A:3 和 A:2，map 后是两个 A，distinct 后只剩一个，再用 toList 收集。第二条管道只要总数：mapToInt 转成 int 流，再 sum 得到 5。第三条寻找正数量的 B，由于 B 的数量是 0，findFirst 返回空 Optional，`orElse(0)` 将“没找到”映射成 0。

filter、map、distinct 属于中间操作。toList、sum、findFirst 属于终止操作，会触发遍历。一个 Stream 被消费后不能再次使用；可以对原 List 调用新的 stream。

## 三处容易过度使用的地方

- 循环体有日志、多分支或外部写操作时，先选清晰的 for。Stream 里的 map 更适合表达无副作用转换。
- `Stream.toList()` 生成不可修改的结果。要继续追加就新建可变列表。
- Optional 用于表达返回结果可缺失。读单条采购时可以用 `orElseThrow` 转成 404。不要直接对可能为空的 Optional 调 get()。

## 小练习与答案

把第二条 B:0 改成 B:4。先写出三行输出，再运行。用 for 重新做一次 total，验证两种写法等价。

::: details 看答案
输出依次是 `[A, B]`、9、4。for 版本对每条 line 先判断 quantity 大于 0，再累加。Stream 是同一业务规则的另一种表达。
:::

## 下课前自查

能给每一步命名，知道流在哪一步执行，以及查无结果时为什么要显式选择后续行为。[下一课 · 从单文件走到 Maven 项目](/lessons/day-13)
