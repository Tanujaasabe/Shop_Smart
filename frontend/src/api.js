export const CATEGORIES = {
  FOOD: 'Food',
  GROCERY: 'Grocery',
  GIFT: 'Gifts',
  DAIRY: 'Dairy Products',
  FRUITS_VEGETABLES: 'Fruits & Vegetables',
  ICECREAM_COLDDRINK: 'Ice Cream & Cold Drinks',
  CHOCOLATE_CAKE: 'Chocolate & Cake',
  CLOTHES: 'Clothes'
}

export function loadSession() {
  try { return JSON.parse(sessionStorage.getItem('session')) } catch { return null }
}

export function saveSession(s) {
  if (s) sessionStorage.setItem('session', JSON.stringify(s))
  else sessionStorage.removeItem('session')
}

export async function api(path, method = 'GET', body) {
  const res = await fetch('/api' + path, {
    method,
    headers: { 'Content-Type': 'application/json', 'X-Token': loadSession()?.token || '' },
    body: body ? JSON.stringify(body) : undefined
  })
  const text = await res.text()
  let data = null
  try { data = text ? JSON.parse(text) : null } catch { /* not JSON */ }
  if (!res.ok) {
    if (res.status === 401 && loadSession()) { saveSession(null); location.reload() }
    throw new Error(data?.error || 'Request failed (' + res.status + '). Is the backend running?')
  }
  return data
}
