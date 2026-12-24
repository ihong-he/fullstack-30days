# 第 1 天 · 环境与第一个程序

## 概念与示例

安装 JDK 21 和 Maven 3.9，IDE 可用 IntelliJ IDEA 或 VS Code 的 Java 扩展。终端执行 `java -version`、`javac -version`、`mvn -v`，确认 Maven 使用同一 JDK。macOS 上常见问题是 IDE 使用内置 JDK，而终端的 `JAVA_HOME` 指向旧版本。

```mermaid
flowchart LR
  A["源文件 Hello.java"] -->|javac| B["字节码 Hello.class"]
  B -->|java| C["JVM 执行 main"]
```

```java
public class Hello {
    public static void main(String[] args) {
        System.out.println("采购系统启动");
    }
}
```

保存为 `Hello.java`，执行 `javac Hello.java`，然后执行 `java Hello`。`public` 类名与文件名需一致。JDK 附带编译器和运行工具，JVM 执行编译后的字节码。项目中用 `package` 组织类，作用类似目录命名空间。

## 动手练习

让程序打印两行，故意改错文件名后从编译器报错定位问题。

## 验收

能够清楚说出编译和运行分别执行哪条命令，并恢复正确输出。
