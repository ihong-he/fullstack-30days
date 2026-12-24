# 第 2 天 · 类型与变量

## 概念与示例

Java 会在编译时检查变量类型。把 TypeScript 的类型约束当作类比，但 Java 的 `long` 和 `double` 有明确数值语义。

| 需求 | 类型示例 | 注意 |
| --- | --- | --- |
| 数量 | `int quantity = 3;` | 整数除法向零截断 |
| 主键 | `long id = 1L;` | 给长整数字面量加 `L` |
| 布尔 | `boolean approved = false;` | `if` 需要布尔表达式 |
| 描述 | `String title = "试剂";` | String 是引用类型 |
| 可空整数 | `Integer quantity = null;` | 自动拆箱时可能抛出异常 |

```java
int quantity = 3;
System.out.println(10 / quantity);           // 3
System.out.println((double) 10 / quantity); // 3.333...
final int MAX_QUANTITY = 1000;
```

基本类型八种为 `byte`、`short`、`int`、`long`、`float`、`double`、`char`、`boolean`。局部变量必须先赋值，`var` 由编译器推断类型。字符串转整数用 `Integer.parseInt`，输入错误会抛出 `NumberFormatException`。

## 动手练习

读取字符串数量，转换为整数并计算每箱 12 件的整箱数与余数。

## 验收

输入 25 时输出 2 箱余 1 件，并能说明为何金额改用 BigDecimal。
