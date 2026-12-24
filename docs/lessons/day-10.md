# 第 10 天 · 泛型与集合

## 概念与示例

泛型让编译器约束容器元素类型。使用接口声明变量，让实现按业务需求选择。

| 集合 | 常见实现 | 采购场景 |
| --- | --- | --- |
| `List<T>` | ArrayList | 保留明细顺序 |
| `Set<T>` | HashSet | 去重物料编码 |
| `Map<K,V>` | HashMap、LinkedHashMap | 按物料编码汇总数量 |

```java
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

record Line(String sku, int quantity) {}

List<Line> lines = List.of(new Line("R-001", 2), new Line("R-001", 3));
Map<String, Integer> totals = new LinkedHashMap<>();
for (Line line : lines) {
    totals.merge(line.sku(), line.quantity(), Integer::sum);
}
System.out.println(totals.get("R-001")); // 5
```

把 import 放文件顶部，执行语句放进方法。`List.of` 返回不可修改列表。把自定义类型作为 Map 键时，`equals` 与 `hashCode` 必须一致，record 可自动生成二者。

## 动手练习

用 Set 统计不同物料数量，用 Map 汇总每种物料件数。

## 验收

相同 SKU 合并数量，不同 SKU 保持各自总量，并能说明何时选择 LinkedHashMap。
