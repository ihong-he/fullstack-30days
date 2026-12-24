# 第 20 天 · Vue 联调、Vite 代理和跨域

**学完你能做什么**　启动课程配套 Vue 页面，验证浏览器、Vite 和 Spring Boot 之间的请求路径。


## 先画清两个端口

你以前用 Axios 请求后端时见过跨域。浏览器认定协议、主机、端口构成 Origin。Vue 开发服务在 5173，Spring 在 8081，直接跨端口访问会涉及 CORS。这个课程用 Vite 的开发代理，让页面发同源请求，再由代理转发。

![ 浏览器，访问 Vue :5173，请求相对 /api 路径；Vite 开发代理，保留 /api 前缀，转发到 127.0.0.1:8081；Spring Boot，Controller 返回 JSON，Vue 渲染列表与错误 ](/figures/day-20.svg)

*浏览器请求前端同源的 /api。Vite 开发服务器把请求转发给本地 8081 服务。*

## 跟着做 1 · 打开两个终端

**终端 A** 在仓库根目录运行：

~~~bash
mvn -f examples/web-lab/pom.xml spring-boot:run
~~~

**终端 B** 安装根目录的前端依赖并启动 Vue 课堂模式：

~~~bash
npm ci
npm run ui:lab
~~~

终端提供访问地址，默认 `http://localhost:5173`。页面第一屏应该显示 ID 1 的离心管。创建一条草稿，刷新网页后数据仍在；停掉 Java 服务再重启后，课堂数据会复位，因为后端目前从内存 Map 读取。

## 跟着做 2 · 在 Network 中追一条请求

打开浏览器开发者工具，点刷新或分页。Network 中找 `GET /api/purchases?page=1&size=5`。Request URL 指向前端端口。打开配置文件 `examples/procurement-ui/vite.config.js` 对照：

~~~js
server: {
  proxy: {
    '/api': { target, changeOrigin: true },
  },
},
~~~

课堂模式 target 指向 8081，结业模式指向 8080。前端代码始终调用相对路径。不要在代理中删掉 /api，Java Controller 的映射需要这一段前缀。后端返回 400 时，页面解析 JSON 的 code 和 fields；连接不上时，应展示可重试的错误提示，而不是用空列表掩盖失败。

## 跟着做 3 · 用熟悉的 Axios 复现一条请求

如果你想联调已有 Vue 项目，把同样的代理配置合进去。课程页面使用浏览器 fetch；已有项目可以继续用 Axios：

~~~js
const { data } = await axios.get('/api/purchases', {
  params: { page: 1, size: 5, status: 'DRAFT' },
})
console.log(data.items, data.total)
~~~

这里假定已有项目已引入 axios。生产部署通常由反向代理同时服务前端和 /api；若前后端明确部署在不同 Origin，后端才需针对真实来源配置 CORS。Vite 开发代理不会进入生产静态文件。

## 小练习与答案

停止终端 A 的 Java 进程后点刷新，记下页面错误。然后重启后端，把列表筛选改成 APPROVED，观察空状态提示。

::: details 看答案
停止服务后，Vite 代理无法连接上游，页面应显示接口失败。服务正常时，课堂模式恰好没有 APPROVED 数据，所以显示“暂无符合条件的申请”。空状态和错误状态要区分。
:::

## 下课前自查

能指出 HTTP 请求经过的两个端口、接口路径、JSON 响应和页面状态来源。[下一课 · 给接口写自动验收](/lessons/day-21)
