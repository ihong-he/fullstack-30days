# 第 1 天 · Java 的起源、环境与第一个程序

**学完你能做什么**　任选 macOS 或 Windows 完成 JDK 安装，解释 Java 跨平台的原理，亲手编译并运行第一个程序。


## 第一讲 · 当初为什么要发明 Java

想象你写了一个采购统计程序。开发电脑是 Mac，仓库终端是 Windows，上线服务器是 Linux。你希望业务代码写一次，再给各台设备使用。先认识这个问题，就能理解 Java 为什么会有 JVM。

1991 年，Sun Microsystems 启动 Green Project，探索消费电子设备的软件。当时开发的语言叫 Oak，后来改名为 Java。1995 年，Sun 正式公开 Java。后来它进入服务器应用领域，和 Web 框架、数据库工具一起，承担订单、库存和审批等后台工作。[Oracle 的 Java 简史](https://www.oracle.com/a/ocom/docs/dc/ww-brief-history-java-infographic.pdf)

Java 编译器把源代码变成 **字节码**，再由各个系统上的 JVM 执行。JVM 本身要适配对应的系统和处理器。运行的前提还包括 Java 版本兼容、依赖齐全，以及程序遵守平台差异，例如 Windows 与 Linux 的文件路径写法不同。

![ Java 源代码，Day01Hello.java，人写的文本；编译后的字节码，Day01Hello.class，javac 生成；JVM 执行，找到 main，在终端打印结果 ](/figures/day-01.svg)

*同一个 .class 通常能交给不同系统上兼容的 JVM。图中三块对应你今天实际执行的三个步骤。*

| 名称 | 可以怎么理解 | 今天会用到什么 |
| --- | --- | --- |
| Java | 语言和相关平台的统称 | 写 .java 文件 |
| JDK | 开发工具包，包含编译和运行工具 | javac、java |
| JVM | 运行字节码的虚拟机 | 执行 main |
| JRE | Java 运行环境的概念，含 JVM 和运行库 | 安装本课 JDK 后即可运行 |

如果你熟悉 JS，两个世界有个好用的类比。Node.js 是运行 JS 的环境，JVM 是运行 Java 字节码的环境。Java 这节课还会显式做一次编译。JavaScript 和 Java 是两门独立的语言。

## 跟着做 1 · 安装并确认 JDK

去 [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=21) 选择 JDK 21 和你的操作系统。Apple 芯片选 aarch64，Intel 或常见 Windows x64 电脑选 x64。macOS 可用 .pkg 安装，Windows 可用 .msi 安装并启用添加 PATH 选项。安装后重新打开终端。

~~~bash
java -version
javac -version
~~~

两行都应该包含 21。如果 Windows 一条命令都找不到，在 PowerShell 执行 `Get-Command java,javac`，确认可执行文件所在目录。macOS 可用 `/usr/libexec/java_home -V` 检查已安装的 JDK；需要临时切换时，执行：

~~~bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
~~~

如果 IDE 也在使用 Java，确保项目 SDK 和终端都指向 21。第一周只用 JDK，Maven 到第 13 天再装。

## 跟着做 2 · 写第一份源文件

新建学习目录，在目录里创建 **Day01Hello.java**。文件用 UTF-8 保存，注意扩展名别被文本编辑器加成 .java.txt。把以下源码敲一遍。

<<< ../../examples/basics/Day01Hello.java

- `public class Day01Hello` 声明一个类，公开类的名称需要与文件名一致。
- `main` 是程序入口。今天先照写 `public static void main(String[] args)`，第 4 天再解释参数和返回值。
- JVM 进入 main 后，从上到下执行两次打印。Java 语句结尾用英文分号，花括号标出作用范围。

在文件所在目录执行：

~~~bash
javac -encoding UTF-8 Day01Hello.java
java Day01Hello
~~~

~~~text
采购系统启动
今天先学会运行 Java。
~~~

第一条成功时通常没有输出，但目录中会多一个 Day01Hello.class。第二条只写类名。JDK 21 也可以直接用 `java Day01Hello.java` 运行单文件。后续短例子会用这种写法。

## 卡住了怎么办

| 看到的情况 | 先检查 |
| --- | --- |
| javac 找不到 | JDK 21 已安装、终端已重开、PATH 包含 JDK 的 bin |
| class is public, should be declared in a file named… | 文件名和类名的大小写是否完全一致 |
| Could not find or load main class | 当前目录是否有 .class、运行时是否误写了后缀 |
| 中文乱码 | 文件是否 UTF-8，编译是否带了 -encoding UTF-8 |

## 小练习与答案

把第二行改成你想打印的仓库名。只运行 `java Day01Hello`，先猜会看到哪一版。

::: details 看答案
会得到上次编译的输出。重新执行 javac 后再运行，才会看到刚改动的行。如果使用源码运行模式 `java Day01Hello.java`，每次读取的是源文件。
:::

## 下课前自查

能在一个空目录重新完成这两个命令，并用自己的话说清楚“谁编译，谁运行，谁打印”。[下一课 · 把采购字段变成变量](/lessons/day-02)
