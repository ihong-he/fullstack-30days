# 第 15 天 · Spring Boot 启动与依赖注入

## 概念与示例

Spring Boot 通过 starter 汇集常用依赖，并根据 classpath 和配置自动装配常见组件。入口类放在应用包顶层，让组件扫描覆盖下级包。完整示例使用 Java 21、Spring Boot 3.5、Maven 3.9 和 MySQL 8.4。

```java
@SpringBootApplication
public class ProcurementApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProcurementApplication.class, args);
    }
}
```

自己尝试创建独立的 Spring Boot 3.5 Maven 项目，在 [Spring Initializr](https://start.spring.io/) 选择 Spring Web 和 Java 21。Spring 容器创建 Controller 和 Service 等 Bean，再按构造器参数注入依赖。构造器注入让依赖清晰，也方便直接实例化做单元测试。

```java
@RestController
class HelloController {
    @GetMapping("/hello")
    Map<String, String> hello() {
        return Map.of("message", "Hello Java");
    }
}
```

上例另需引入 `java.util.Map` 和 `org.springframework.web.bind.annotation` 下的两个注解。独立练习服务运行后，用 `curl -i http://localhost:8080/hello` 验证。

## 动手练习

启动独立项目并修改端口为 8081，观察启动日志和请求变化。

## 验收

能收到 200 和 JSON，能在端口冲突时根据日志定位。
