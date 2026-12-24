# Java 全栈 30 天

[在线课程](https://ihong-he.github.io/fullstack-30days/) · [从第 1 课开始](https://ihong-he.github.io/fullstack-30days/lessons/day-01.html) · [课程源码导航](docs/guide/roadmap.md)

面向有 JavaScript/Vue 经验、零 Java 基础的开发者。完整 30 节课，从 Java 的起源、代码编译和调试，到完成采购申请企业应用练习。每课有配图、逐步实操、结果验证和练习答案。

| 学习目录 | 怎么使用 |
| --- | --- |
| `examples/basics` | 用 JDK 21 运行第 1–12 天的单文件示例 |
| `examples/maven-lab` | 第 13–14 天学习 Maven，执行 `mvn verify` |
| `examples/web-lab` | 第 15–21 天运行无数据库的课堂 API，端口 8081 |
| `examples/procurement-api` | 持久化采购应用，端口 8080，需要 MySQL 8.4 |
| `examples/procurement-ui` | Vue 采购页面，联调两种后端模式 |
| `docs` | VitePress 课程和结业手册 |

## 本地预览和联调

使用 Node.js 22。先从仓库根目录运行 `npm ci`。运行 `npm run docs:dev` 预览文档。已启动内存课堂服务时，用 `npm run ui:lab` 打开 Vue 页面；已启动 MySQL 版后端时，用 `npm run ui:dev`。完整步骤见 [结业项目手册](docs/project/index.md)。

推送到 main 时 GitHub Actions 会构建站点与 Vue 示例、测试 Java 项目、部署 Pages 并检查公开页面。
