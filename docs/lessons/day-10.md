# 第 10 天 · 泛型与集合

**学完你能做什么**　用 List 做明细列表、Set 做去重、Map 做按 SKU 汇总，并能说清泛型类型参数。


## 先按问题选择容器

你在页面往往需要两份数据。一份明细给操作员核对，一份按物料汇总给库房。原始记录可重复，需要顺序；汇总结果按编码查，需要 key；业务还想问有几个不重复编码。和 JS 的 Array、Set、Map 很像，Java 通过泛型进一步约束里面存放的值。

![ List，A:2、B:4、A:3，保留每条原始记录；Set，A、B，只保留唯一 SKU；Map，A → 5，B → 4，键对应汇总结果 ](/figures/day-10.svg)

*同一批数据可以保留原始列表、提取唯一物料，再按物料计算总量，三种结构解决三种问题。*

| 问题 | 常见选择 | 关键行为 |
| --- | --- | --- |
| 要按顺序保存条目 | List，常用 ArrayList | 可按下标查，允许重复 |
| 要去重或检查是否出现 | Set，常用 HashSet | 不允许重复元素 |
| 要按编号找一个值 | Map，常用 HashMap | 键唯一，值可重复 |

集合泛型用引用类型，例如 `List<Integer>`，不写 `List<int>`。HashMap、HashSet 没有承诺遍历顺序。今天用 LinkedHashMap、LinkedHashSet 保留插入顺序，便于课堂核对输出。

## 跟着做 · 聚合三条明细

<<< ../../examples/basics/Day10Collections.java

~~~bash
java examples/basics/Day10Collections.java
~~~

~~~text
明细数：3
不同物料：[R-001, R-002]
合计：{R-001=5, R-002=4}
~~~

先读到 R-001 的 2 件。Map 中还没有键，merge 直接存 2。第二条 R-002 类似。第三条的键已经存在，Integer::sum 将旧值 2 和新值 3 相加。Set 里再次加 R-001 不改变集合。

把 merge 拆开写，会得到更显式的版本：

~~~java
int current = totals.getOrDefault(line.sku(), 0);
totals.put(line.sku(), current + line.quantity());
~~~

List.of 得到不可修改列表。如果要在 UI 请求生成的 Java 数据上追加，先创建一个 `new ArrayList<>(原列表)`。把自定义对象作 HashMap 键时，equals 与 hashCode 必须一致；record 自动按组成字段提供二者，键最好使用不可变数据。

## 小练习与答案

用示例代码回答两个问题。一共有几条明细？采购编码共有几种？把第二条的 SKU 改为 R-001 会怎样？

::: details 看答案
最初是 3 条明细、2 种编码。改完是 3 条明细、1 种编码，Map 只有 R-001=9。若业务想把记录按 SKU 分组保留原始明细，则可以改为 `Map<String, List<Line>>`，值用 `computeIfAbsent` 初始化列表后追加。
:::

## 下课前自查

看到“保留顺序、去重、按键查”三个需求，能说出合适的集合和为什么。[下一课 · 给失败路径加处理](/lessons/day-11)
