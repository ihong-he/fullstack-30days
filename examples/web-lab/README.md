# 无数据库 Web 课堂

需要 JDK 21 和 Maven 3.9。此项目用于第 15–21 天，默认地址为 http://127.0.0.1:8081。

~~~bash
mvn spring-boot:run
mvn verify
~~~

浏览器可以直接请求 `/hello` 或 `/api/purchases/1`。启动后有一条编号为 1 的样例草稿，新建记录随重启清空。持久化、提交与审批在相邻的 `procurement-api` 项目完成。
