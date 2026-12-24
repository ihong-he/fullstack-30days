# 第 19 天 · 分页、筛选与接口契约

**学完你能做什么**　用顺序明确的数据亲手计算页边界，知道 total、items 和筛选参数如何约定。


## 页面要的不是整张表

列表每页 20 条，后端也应该只给需要的条数。是否筛选、如何排序、页码是从 0 还是从 1 起，需要早早约定。本课的 page 从 1 开始，正好对应 Element Plus 常用的 current-page。size 允许 1–100。

![ 过滤规则，只查 DRAFT，三条符合条件；稳定排序，createdAt 与 id 倒序，同一时间也有先后；取第 2 页，size=2、offset=2，第 2 页 1 条 ](/figures/day-19.svg)

*按状态过滤并排序后，取本次要显示的区间。total 表示过滤后所有项的数量。*

## 跟着做 1 · 先手算再读代码

假设过滤后 ID 从大到小是 3、2、1，size=2。第一页 offset=(1-1)×2=0，取索引 [0, 2) 得 3、2；第二页 offset=2，取 [2, 3) 得 1。第三页 offset=4，大于长度，可以返回空 items，total 仍为 3。

打开 LabPurchaseService 的 list 方法。先找 `filter`，再看 `sorted` 中的 createdAt、id，最后看 subList。为了避免 int 乘法溢出，先把 `page - 1` 转成 long。取索引时用 min 收到列表范围内。内存教学项目把全部匹配记录先排好，后面 MySQL 版用 LIMIT 和 OFFSET 在库里截取。

## 跟着做 2 · 用真实请求打两页

启动课堂 API 后，依照 [第 17 天](/lessons/day-17) 创建两条草稿，加上现有样例至少三条。

~~~bash
curl -sS 'http://127.0.0.1:8081/api/purchases?status=DRAFT&page=1&size=2'
curl -sS 'http://127.0.0.1:8081/api/purchases?status=DRAFT&page=2&size=2'
curl -sS 'http://127.0.0.1:8081/api/purchases?status=APPROVED&page=1&size=2'
curl -i 'http://127.0.0.1:8081/api/purchases?page=0&size=101'
~~~

如果服务刚启动且只新建两次，前两页分别是 2 条、1 条，total 都是 3；课堂版没有审批，因此 APPROVED 返回空数组、total 为 0。最后一条参数越界，返回 400。

~~~json
{
  "items": [{"id": 1, "title": "离心管", "amount": "39.80", "status": "DRAFT", "createdAt": "2026-12-24T02:00:00Z"}],
  "page": 2,
  "size": 2,
  "total": 3
}
~~~

样例展示了刚好第 2 页仅剩种子记录的情况。对于分页器，使用 total，而不是当前页 items 的长度。排序规则如果只用 createdAt，两条同一时间创建的记录可能随请求调换位置；加 id 作为唯一的第二排序键可以为同时刻数据规定先后顺序。高频新增时，offset 页间仍可能出现漂移，较大的系统可考虑游标分页。

## 小练习与答案

状态切换后把页码重置为 1，并写出 `size=1`、共 3 条时第 4 页的 items 和 total。

::: details 看答案
第 4 页 items 为 []，total 为 3。切状态后再请求 page=1，否则筛选后的记录不足半页时，用户可能看见一个误导性的空页。
:::

## 下课前自查

能手算两页数据，并说明为什么 count 与列表必须使用相同过滤条件。[下一课 · 从 Vue 发出这些请求](/lessons/day-20)
