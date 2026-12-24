<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { changeStatus, createPurchase, getPurchase, listHistory, listPurchases } from './api.js'

const lab = import.meta.env.MODE === 'lab'
const statuses = { DRAFT: '草稿', SUBMITTED: '待审批', APPROVED: '已批准', REJECTED: '已驳回' }
const size = 5
const page = ref(1)
const status = ref('')
const items = ref([])
const total = ref(0)
const loading = ref(false)
const listError = ref('')
const pageCount = computed(() => Math.max(1, Math.ceil(total.value / size)))

const title = ref('')
const amount = ref('')
const saving = ref(false)
const createError = ref('')
const createFields = ref({})
const createdMessage = ref('')

const purchase = ref(null)
const history = ref([])
const detailLoading = ref(false)
const detailError = ref('')
const decisionError = ref('')
const reason = ref('')
const deciding = ref(false)
let listRequest
let detailRequest

async function refreshList() {
  listRequest?.abort()
  const controller = new AbortController()
  listRequest = controller
  const { signal } = controller
  loading.value = true
  listError.value = ''
  try {
    const result = await listPurchases(page.value, size, status.value, signal)
    if (signal.aborted) return
    items.value = result.items
    total.value = result.total
    if (page.value > pageCount.value) {
      page.value = pageCount.value
      return refreshList()
    }
  } catch (error) {
    if (!signal.aborted) listError.value = error.message
  } finally {
    if (!signal.aborted) loading.value = false
  }
}

function goTo(newPage) {
  page.value = newPage
  return refreshList()
}

async function create() {
  saving.value = true
  createError.value = ''
  createFields.value = {}
  createdMessage.value = ''
  try {
    const created = await createPurchase({ title: title.value, amount: amount.value })
    title.value = ''
    amount.value = ''
    createdMessage.value = `已创建申请 #${created.id}`
    status.value = 'DRAFT'
    await goTo(1)
  } catch (error) {
    createError.value = error.message
    createFields.value = error.fields ?? {}
  } finally {
    saving.value = false
  }
}

async function inspect(id, reset = true) {
  detailRequest?.abort()
  const controller = new AbortController()
  detailRequest = controller
  const { signal } = controller
  purchase.value = null
  history.value = []
  detailError.value = ''
  detailLoading.value = true
  if (reset) {
    reason.value = ''
    decisionError.value = ''
  }
  try {
    const [record, audit] = await Promise.all([
      getPurchase(id, signal),
      lab ? [] : listHistory(id, signal),
    ])
    if (signal.aborted) return
    purchase.value = record
    history.value = audit
  } catch (error) {
    if (!signal.aborted) detailError.value = error.message
  } finally {
    if (!signal.aborted) detailLoading.value = false
  }
}

async function decide(target) {
  const id = purchase.value.id
  if (target === 'REJECTED' && !reason.value.trim()) {
    decisionError.value = '请输入驳回原因'
    return
  }

  deciding.value = true
  decisionError.value = ''
  try {
    await changeStatus(id, { target, reason: reason.value })
    reason.value = ''
    await Promise.all([refreshList(), inspect(id)])
  } catch (error) {
    decisionError.value = error.fields?.reason ?? error.message
    if (error.status === 409) await Promise.all([refreshList(), inspect(id, false)])
  } finally {
    deciding.value = false
  }
}

onMounted(refreshList)
onUnmounted(() => {
  listRequest?.abort()
  detailRequest?.abort()
})
</script>

<template>
  <main>
    <header class="masthead">
      <h1>采购申请</h1>
      <p>{{ lab ? '内存课堂 · 创建、分页、筛选和校验' : '结业实战 · 创建草稿、提交审批、查看审计' }}</p>
    </header>

    <section class="panel">
      <h2>创建草稿</h2>
      <form class="create-form" @submit.prevent="create">
        <label>申请标题
          <input v-model="title" maxlength="120" placeholder="例如 离心管" :disabled="saving">
          <small v-if="createFields.title" class="error">{{ createFields.title }}</small>
        </label>
        <label>申请金额
          <input v-model="amount" inputmode="decimal" placeholder="例如 39.80" :disabled="saving">
          <small v-if="createFields.amount" class="error">{{ createFields.amount }}</small>
        </label>
        <button class="primary" :disabled="saving">{{ saving ? '正在提交' : '创建申请' }}</button>
      </form>
      <p v-if="createError" class="error" role="alert">{{ createError }}</p>
      <p v-if="createdMessage" role="status">{{ createdMessage }}</p>
    </section>

    <section class="panel">
      <div class="section-bar">
        <h2>申请列表</h2>
        <label>状态
          <select v-model="status" @change="goTo(1)">
            <option value="">全部</option>
            <option v-for="(label, key) in statuses" :key="key" :value="key">{{ label }}</option>
          </select>
        </label>
        <button @click="refreshList">刷新</button>
      </div>
      <p v-if="loading" role="status">正在加载申请</p>
      <p v-else-if="listError" class="error" role="alert">{{ listError }}</p>
      <p v-else-if="!items.length">暂无符合条件的申请。</p>
      <div v-if="!loading && !listError && items.length" class="table-scroll">
        <table>
          <thead><tr><th>编号</th><th>标题</th><th>金额</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in items" :key="item.id">
              <td>#{{ item.id }}</td><td>{{ item.title }}</td><td>¥{{ item.amount }}</td>
              <td>{{ statuses[item.status] }}</td>
              <td><button :disabled="deciding" @click="inspect(item.id)">详情</button></td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-if="!listError" class="pagination">
        <span>第 {{ page }} / {{ pageCount }} 页 · 共 {{ total }} 条</span>
        <button :disabled="loading || page <= 1" @click="goTo(page - 1)">上一页</button>
        <button :disabled="loading || page >= pageCount" @click="goTo(page + 1)">下一页</button>
      </div>
    </section>

    <section v-if="purchase || detailLoading || detailError" class="panel" aria-label="申请详情">
      <h2>申请详情</h2>
      <p v-if="detailLoading" role="status">正在读取详情</p>
      <p v-else-if="detailError" class="error" role="alert">{{ detailError }}</p>
      <template v-else-if="purchase">
        <p>#{{ purchase.id }}　{{ purchase.title }}　¥{{ purchase.amount }}　{{ statuses[purchase.status] }}</p>
        <template v-if="!lab">
          <div class="section-bar" v-if="purchase.status === 'DRAFT' || purchase.status === 'SUBMITTED'">
            <button v-if="purchase.status === 'DRAFT'" class="primary" :disabled="deciding" @click="decide('SUBMITTED')">提交审批</button>
            <template v-else>
              <label>审批意见 <input v-model="reason" maxlength="300" :disabled="deciding"></label>
              <button class="primary" :disabled="deciding" @click="decide('APPROVED')">批准</button>
              <button :disabled="deciding" @click="decide('REJECTED')">驳回</button>
            </template>
          </div>
          <p v-if="decisionError" class="error" role="alert">{{ decisionError }}</p>
          <h3>审批历史</h3>
          <p v-if="!history.length">暂无状态变更。</p>
          <ol v-else class="audit">
            <li v-for="entry in history" :key="entry.id">
              {{ statuses[entry.from] }} → {{ statuses[entry.to] }} · {{ entry.actor }}
              <span v-if="entry.reason"> · {{ entry.reason }}</span>
              <small>{{ new Date(entry.occurredAt).toLocaleString() }}</small>
            </li>
          </ol>
        </template>
      </template>
    </section>
  </main>
</template>
