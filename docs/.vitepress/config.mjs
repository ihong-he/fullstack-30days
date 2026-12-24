import { defineConfig } from 'vitepress'
import { withMermaid } from 'vitepress-plugin-mermaid'
import { phases } from './curriculum.mjs'

export default withMermaid(defineConfig({
  lang: 'zh-CN',
  title: 'Java 全栈 30 天',
  description: '面向前端工程师的 Java 企业应用开发入门课程',
  base: '/fullstack-30days/',
  lastUpdated: true,
  themeConfig: {
    nav: [
      { text: '30 天路线', link: '/guide/roadmap' },
      { text: '采购实战', link: '/project/' },
      { text: '参考资料', link: '/guide/references' },
    ],
    sidebar: [
      {
        text: '开始学习',
        items: [
          { text: '30 天路线', link: '/guide/roadmap' },
          { text: '参考资料', link: '/guide/references' },
        ],
      },
      ...phases.map((phase) => ({
        text: phase.title,
        collapsed: true,
        items: phase.lessons.map(([day, title]) => ({
          text: `第 ${Number(day)} 天 · ${title}`,
          link: `/lessons/day-${day}`,
        })),
      })),
      {
        text: '结业项目',
        items: [{ text: '采购申请系统', link: '/project/' }],
      },
    ],
    outline: { label: '本页目录', level: [2, 3] },
    sidebarMenuLabel: '课程目录',
    returnToTopLabel: '返回顶部',
    docFooter: { prev: '上一课', next: '下一课' },
    search: { provider: 'local' },
    socialLinks: [{ icon: 'github', link: 'https://github.com/ihong-he/fullstack-30days' }],
  },
}))
