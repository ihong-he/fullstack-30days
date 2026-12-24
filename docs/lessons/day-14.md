# 第 14 天 · 重构采购模型

## 概念与示例

将上周的命令行程序拆成三部分。输入层把字符串转成明细，领域层保证数量和单价有效，汇总方法只接收有效明细并返回总价。

```java
record PurchaseLine(String sku, int quantity, java.math.BigDecimal unitPrice) {
    PurchaseLine {
        if (sku == null || sku.isBlank() || quantity <= 0
                || unitPrice == null || unitPrice.signum() <= 0) {
            throw new IllegalArgumentException("无效采购明细");
        }
    }

    java.math.BigDecimal subtotal() {
        return unitPrice.multiply(java.math.BigDecimal.valueOf(quantity));
    }
}
```

从接口角度区分输入格式错误和状态错误。对照 Vue 表单，前端提供即时反馈，后端模型保护业务数据。将测试写成“给定草稿，提交后状态为待审批”一类的场景描述。

## 动手练习

把明细校验移入构造器，写出正常、非法数量、非法金额三个测试。

## 验收

从不同入口创建同一模型时执行相同校验，录入层与累加方法均可独立测试。
