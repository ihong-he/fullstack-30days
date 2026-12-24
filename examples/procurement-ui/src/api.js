async function request(path = '', options = {}) {
  const response = await fetch('/api/purchases' + path, options)
  const body = response.headers.get('content-type')?.includes('application/json')
    ? await response.json()
    : null

  if (!response.ok) {
    const error = new Error(body?.message ?? (response.status >= 500
      ? '服务暂时无法响应，请检查 Java 进程后重试'
      : `请求失败（HTTP ${response.status}）`))
    error.status = response.status
    error.fields = body?.fields ?? {}
    throw error
  }
  if (body === null) throw new Error('接口没有返回 JSON')
  return body
}

const post = (body) => ({
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(body),
})

export function listPurchases(page, size, status, signal) {
  const query = new URLSearchParams({ page, size })
  if (status) query.set('status', status)
  return request('?' + query, { signal })
}

export const createPurchase = (body) => request('', post(body))
export const getPurchase = (id, signal) => request('/' + id, { signal })
export const listHistory = (id, signal) => request('/' + id + '/history', { signal })
export const changeStatus = (id, input) => request('/' + id + '/transitions', post(input))
