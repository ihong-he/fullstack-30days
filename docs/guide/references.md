# 按问题查参考资料

参考资料最适合在做练习遇到具体问题时查阅。先保留失败命令和错误文字，找到对应术语，再在文档中对照。课程用的是 JDK 21、Spring Boot 3.5.16 和 MySQL 8.4。

| 遇到的问题 | 先查哪里 |
| --- | --- |
| Java 是怎样出现的，为什么用 JVM？ | [Oracle 的 Java 简史](https://www.oracle.com/a/ocom/docs/dc/ww-brief-history-java-infographic.pdf) · [dev.java 学习中心](https://dev.java/learn/) |
| 安装 JDK 后终端为什么还找不到 java？ | [Temurin 安装指南](https://adoptium.net/installation/) |
| BigDecimal、List、Instant 的方法怎么用？ | [Java SE 21 API](https://docs.oracle.com/en/java/javase/21/docs/api/index.html) |
| Maven test、package、verify 什么时候执行？ | [Maven 生命周期](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html) · [Maven 安装](https://maven.apache.org/install.html) |
| Spring 怎样把 URI 映射到方法？ | [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html) |
| SQL 参数怎么绑，异常回滚怎么触发？ | [Spring JDBC](https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html) · [Spring 声明式事务](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html) |
| MySQL 的 CHECK、索引和锁规则是什么？ | [MySQL 8.4 手册](https://dev.mysql.com/doc/refman/8.4/en/) |
| VitePress 的部署目录和 base 怎么配置？ | [VitePress 部署指南](https://vitepress.dev/guide/deploy) · [GitHub Pages 发布源](https://docs.github.com/en/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site) |

Spring Boot 3.5.16 用于学习该版本企业项目中的典型代码。它是 3.5 系列最后一个开源维护版本。为生产系统选型时，请查看 [Spring Boot 当前稳定版本与文档](https://docs.spring.io/spring-boot/) 和公司依赖策略。[Spring 3.5.16 发布说明](https://spring.io/blog/2026/06/25/spring-boot-3-5-16-available-now/)

## 读文档时做一次小复现

例如你看到 `compareTo` 与 `equals` 意义不同：先翻 BigDecimal 的方法说明，再用两个值 1.0、1.00 写一份最小程序核验。把最小示例与结论一起保存，后面在面试或项目评审时会更容易解释。
