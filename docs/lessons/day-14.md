# 第 14 天 · 重构采购模型与业务测试

**学完你能做什么**　把零散的解析和金额规则整理成一个可保护自身数据的模型，用三个场景验证它。


## 为什么不把所有校验放在页面

网页、导入脚本和后台批处理都可能生成采购单。若每个调用方都自己理解“数量必须大于 0”，规则容易不一致。把领域模型写成一块可测试的 Java 代码，任何入口创建它都会经过同一检查。

![ 输入层，表单或命令行，转换数量与价格；领域模型，PurchaseOrder + Line，校验并拷贝明细；业务测试，正常、非法、输入变更，验证 70.35 与不变式 ](/figures/day-14.svg)

*输入层负责转换文本，领域模型负责有效性和金额运算，测试可以直接调用它。*

## 跟着做 1 · 创建单条明细，再组装整单

<<< ../../examples/maven-lab/src/main/java/dev/fullstack/lesson/PurchaseOrder.java

内层 record Line 持有 SKU、数量、单价，构造时验证。subtotal 的参数已经受约束，因此只做乘法。外层 PurchaseOrder 确认标题和明细存在。它用 List.copyOf 保存明细快照，即使外面清空了原始列表，采购单还能正确求和。流式 reduce 从零开始逐项相加，同样可以先写成 for 再替换。

注意选择计算边界。模型要求单价最多两位，因此把总额设为两位时使用 RoundingMode.UNNECESSARY，遇到没想到的精度情况会明确失败。第 5 天的打折例子允许中间出现第三位，那时业务另行指定了舍入规则。

## 跟着做 2 · 测试正常和失败路径

<<< ../../examples/maven-lab/src/test/java/dev/fullstack/lesson/PurchaseOrderTest.java

~~~bash
mvn -f examples/maven-lab/pom.xml -Dtest=PurchaseOrderTest test
~~~

三个测试分别验证正常汇总、非法明细或空单、以及外部修改输入列表。第一条按“准备两条报价 → 调用 total → 断言金额”排列，后面写 HTTP 测试也是这种结构。

## 从模型过渡到结业项目

结业 API 将接收标题和已经确认的申请金额，列表保留金额，不保存逐项采购明细。今天的一张申请多条明细，是独立领域建模练习。要把明细扩展进最终服务，需要新增明细表、明确含税规则，并在同一事务保存；这比在接口里把一个 BigDecimal 随意覆盖为客户端数据更清晰。

## 小练习与答案

新增一个测试，验证 `new BigDecimal("1.005")` 不能成为一条明细的单价。再改坏防御性拷贝，看哪个测试最先报错。

::: details 看答案

~~~java
assertThrows(IllegalArgumentException.class,
        () -> new PurchaseOrder.Line("A", 1, new BigDecimal("1.005")));
~~~

去掉 List.copyOf 后，调用方清空原始列表，防御性拷贝测试会发现原来的 2.00 变成了 0.00。恢复后运行全部测试。
:::

## 下课前自查

能划分输入转换、业务校验和输出展示的职责。接下来把这些 Java 方法变成可以被 Vue 调用的 HTTP 接口。[下一课 · 启动 Spring Boot](/lessons/day-15)
