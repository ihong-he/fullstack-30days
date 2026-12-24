# 第 12 天 · Lambda、Stream 与 Optional

## 概念与示例

Stream 与数组的 filter/map 有相似之处。中间操作延迟执行，终止操作才消费数据。让映射逻辑保持无副作用，简单循环依然是合适选择。

```java
record Line(String sku, int quantity) {}

var lines = java.util.List.of(new Line("R-001", 3), new Line("R-002", 0));
var validSkus = lines.stream()
        .filter(line -> line.quantity() > 0)
        .map(Line::sku)
        .distinct()
        .toList();
String first = validSkus.stream().findFirst().orElse("无有效物料");
System.out.println(first); // R-001
```

`Optional<T>` 表达函数可能找不到结果，调用方用 `orElse`、`map` 或 `orElseThrow` 明确选择。避免在实体字段中使用 Optional，也不要在未判空时直接 `get()`。

## 动手练习

用 mapToInt 和 sum 统计正数量，并与 for 版本核对。

## 验收

正常与空列表均能正确输出，能指出 stream 管道的终止操作。
