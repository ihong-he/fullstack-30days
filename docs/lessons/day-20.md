# 第 20 天 · Vue 联调和跨域

## 概念与示例

开发环境用 Vite 代理，把浏览器的同源 `/api` 转到 Spring Boot 8080。保留 `/api` 前缀，对齐 Controller 请求路径。

```js
// 合并到 Vue 项目的 vite.config.js
export default {
  server: {
    proxy: {
      '/api': { target: 'http://localhost:8080', changeOrigin: true },
    },
  },
}
```

```js
import axios from 'axios'

export async function loadPurchases(page, status) {
  const { data } = await axios.get('/api/purchases', {
    params: { page, size: 20, ...(status ? { status } : {}) },
  })
  return data
}
```

页面分别处理 loading、列表为空和请求失败。若生产环境跨域部署，在服务端配置实际允许的 Origin，启用 Cookie 时精确列出来源。GitHub Pages 上线的是静态课程，采购 API 需要运行在支持 JVM 的服务上。

## 动手练习

在现有 Vue 列表加状态筛选，切换筛选时把页码恢复为 1。

## 验收

在 Network 面板看到 API 请求与 JSON，400 的字段错误能回填到表单。
