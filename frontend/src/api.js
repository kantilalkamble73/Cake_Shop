const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

async function request(path, options = {}) {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options
  })
  if (response.status === 204) return null
  const data = await response.json().catch(() => ({}))
  if (!response.ok) throw new Error(data.message || 'Something went wrong. Please try again.')
  return data
}

export const shopApi = {
  products: (params = {}) => request(`/products?${new URLSearchParams(params)}`),
  categories: () => request('/categories'),
  createOrder: (order) => request('/orders', { method: 'POST', body: JSON.stringify(order) }),
  trackOrder: (orderNumber) => request(`/orders/${encodeURIComponent(orderNumber)}`)
}
