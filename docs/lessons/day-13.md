# 第 13 天 · Maven 与 JUnit

## 概念与示例

Maven 用 `pom.xml` 声明项目坐标、依赖和构建插件，类似 package.json 管依赖与项目元数据。默认目录如下。

| 路径 | 内容 |
| --- | --- |
| `src/main/java` | 业务源代码 |
| `src/main/resources` | 配置、SQL 迁移 |
| `src/test/java` | 测试 |
| `target/` | 编译输出 |

```bash
cd examples/procurement-api
mvn -DskipTests package
mvn dependency:tree
mvn -Dtest=PurchaseStatusTest test
```

`mvn test` 执行单元测试，`mvn package` 运行此前阶段后产出 JAR，`mvn verify` 还会执行项目绑定的验证阶段。POM 中的 Boot parent 管理库版本。测试依赖用 test scope，不会进入运行时产物。

```java
@Test
void draftCanBeSubmitted() {
    assertTrue(PurchaseStatus.DRAFT.canMoveTo(PurchaseStatus.SUBMITTED));
}
```

这是仓库中的 JUnit 5 测试方法，`@Test` 和断言来自 `org.junit.jupiter.api`。

## 动手练习

在 PurchaseStatusTest 里新增草稿不能直接批准的断言，并单独运行测试。

## 验收

能解释 compile、test、package 的顺序，能在 dependency:tree 里找到 MySQL 驱动。
