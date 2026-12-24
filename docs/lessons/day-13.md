# 第 13 天 · Maven 与 JUnit

**学完你能做什么**　建立 Maven 项目结构，运行一组 JUnit 测试，读懂 POM 和常见命令。


## 为什么一个团队需要 Maven

之前的程序只有一个文件，`java 文件.java` 足够。文件多起来，要让同事用同一 Java 版本、装同样的依赖、跑相同测试。前端用 package.json 声明依赖和脚本，Maven 用 pom.xml 和统一的生命周期完成这件事。

![ 项目说明 POM，坐标、Java 版本，依赖与插件；构建过程，compile → test，package → verify；构建产物，target/*.jar，Surefire 测试报告 ](/figures/day-13.svg)

*Maven 按项目约定找源码、加载 JUnit、执行测试，然后输出报告和构建产物。*

## 跟着做 1 · 安装 Maven，辨认目录

从 [Apache Maven 安装指南](https://maven.apache.org/install.html) 下载 Maven 3.9，解压后把 bin 加到 PATH。macOS 有 Homebrew 时也可用 `brew install maven`。用 `mvn -v` 检查版本和 Java home，确认它指向 JDK 21。

| 位置 | 怎么找 |
| --- | --- |
| examples/maven-lab/pom.xml | 项目坐标、JUnit 测试依赖 |
| src/main/java/dev/fullstack/lesson | Boxes 和后续领域代码 |
| src/test/java/dev/fullstack/lesson | 自动测试 |
| target | Maven 输出目录，构建后才出现 |

JDK 会根据 `package dev.fullstack.lesson;` 识别类的包。Java 文件路径按这串包名分目录。你会看到 main 和 test 都用同一个包，测试能访问这个小练习里的包级方法。

## 跟着做 2 · 从 POM 读出构建配置

<<< ../../examples/maven-lab/pom.xml

groupId、artifactId、version 组成项目坐标。dependency 写你要调用的库。plugin 在 Maven 执行生命周期时完成编译、测试等工作。把 JUnit 的 scope 设为 test，就只在编译和运行测试时使用它。

## 跟着做 3 · 运行一个测试类

<<< ../../examples/maven-lab/src/test/java/dev/fullstack/lesson/BoxesTest.java

~~~bash
cd examples/maven-lab
mvn -Dtest=BoxesTest test
mvn verify
~~~

第一次 Maven 需要下载依赖。看到 `Tests run: 2, Failures: 0` 表示单独的 BoxesTest 通过。verify 还会执行第 14 天的测试，输出 JAR 和 target/surefire-reports。Maven 按顺序执行此前阶段。test 包含 compile，package 包含 test，verify 包含 package。

## 小练习与答案

去 `src/main/java/dev/fullstack/lesson/Boxes.java` 把返回表达式暂时改成只有 `count / capacity`。运行同一个测试，再恢复。

::: details 看答案
当 count 为 13 时只算出 1，JUnit 会提示 expected 2 but was 1。回到 BoxesTest 找这个断言，再修改对应业务规则。若失败发生在下载依赖或编译阶段，应先阅读 Maven 提示中的根因。
:::

## 下课前自查

能在没有 Spring 和数据库的情况下用 Maven 跑 Java 测试，并从报告找到一条失败断言。[下一课 · 采购模型和业务测试](/lessons/day-14)
