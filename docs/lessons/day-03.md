# 第 3 天 · 分支、循环与数组

## 概念与示例

用 `if/else` 做范围校验，固定的离散分支可用 `switch`。数组长度在创建后固定，下标从 0 开始。只遍历每一项时，增强 for 比手写下标简洁。

```java
int[] quantities = {4, 0, 7, -1, 2};
int total = 0;
for (int quantity : quantities) {
    if (quantity <= 0) {
        continue;
    }
    total += quantity;
}
String label = switch (total) {
    case 0 -> "空申请";
    default -> "待处理";
};
System.out.println(label + " " + total); // 待处理 13
```

`continue` 跳过本轮，`break` 结束循环。用 `while` 重复读取直到遇到结束条件。业务上遇到非法输入应报错或记录缺失数量，这个例子明确采用跳过策略。

## 动手练习

统计有效项数和被跳过项数，给数组加一个 1001 验证上限。

## 验收

有效和无效项均能计数，空数组返回 0 项且不会越界。
