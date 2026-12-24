# 第 7 天 · 命令行采购汇总

## 概念与示例

本周小项目接收命令行参数，每项格式为 `单价:数量`，输出采购总额。试着先写解析规则和预期值，再阅读仓库中的 [PurchaseTotals.java](https://github.com/ihong-he/fullstack-30days/blob/main/examples/basics/PurchaseTotals.java)。

```bash
mkdir -p /tmp/java-course
javac -d /tmp/java-course examples/basics/PurchaseTotals.java
java -cp /tmp/java-course PurchaseTotals 19.95:3 2.10:5
# 70.35
```

```mermaid
flowchart TD
  A["读取命令行参数"] --> B{"格式、单价、数量有效？"}
  B -->|是| C["逐行计算并汇总"]
  B -->|否| D["输出具体错误并退出"]
  C --> E["输出两位小数"]
```

不要漏测空输入、负数和过多小数位。单价和数量的校验属于各条明细的业务约束。

## 动手练习

给汇总程序新增有效明细数，再设计 5 个样例检查输出。

## 验收

正常例子得到 70.35，19.95:-1 得到明确错误且退出码非 0。
