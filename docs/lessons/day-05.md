# 第 5 天 · 字符串、金额与时间

## 概念与示例

字符串用 `equals` 比较内容，`==` 在引用类型上比较是否指向同一对象。文本清洗可用 `strip`，多次拼接可用 `StringBuilder`。金额用十进制 `BigDecimal`，明确舍入规则。日历日期用 `LocalDate`，记录事件时用 `Instant` 表示时间点。

```java
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

BigDecimal price = new BigDecimal("19.95");
BigDecimal subtotal = price.multiply(BigDecimal.valueOf(3));
BigDecimal discounted = subtotal.multiply(new BigDecimal("0.90"))
        .setScale(2, RoundingMode.HALF_UP);
System.out.println(discounted); // 53.87
System.out.println(Instant.parse("2026-12-24T02:00:00Z"));
```

把 import 放文件顶部，把执行语句放进方法。比较金额的数值大小用 `compareTo`，因为 `equals` 同时比较小数位。前后端交换金额时约定十进制字符串，Vue 上避免把展示金额当作精确浮点数计算。

## 动手练习

计算三种采购明细的合计并解释为什么在最终金额阶段舍入。

## 验收

能区分 1.0 与 1.00 的 equals / compareTo 结果，并正确输出两位小数。
