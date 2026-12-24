# 第 11 天 · 异常与资源释放

## 概念与示例

编译器要求处理或声明受检异常，例如 `IOException`。运行时异常常用于表达非法参数或非法状态。捕获后要明确转换、恢复或继续抛出，让调用方知道操作是否成功。

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

static String firstLine(Path file) throws IOException {
    try (var reader = Files.newBufferedReader(file)) {
        String line = reader.readLine();
        if (line == null) {
            throw new IllegalArgumentException("文件没有内容");
        }
        return line;
    }
}
```

把 import 放到文件顶层，把方法放进类。try-with-resources 会关闭实现了 `AutoCloseable` 的资源。将底层错误转换为业务异常时，保留原异常作为 cause，日志只记录一次。

## 动手练习

分别读有效文件、空文件和不存在的文件，打印用户能理解的错误。

## 验收

三种输入分别得到首行、空文件错误、I/O 错误，资源释放由 try 管理。
