import React, { useEffect, useState } from 'react'
import { api, CATEGORIES } from './api.js'
import OrderTable from './OrderTable.jsx'

const TABS = ['orders', 'users', 'ads', 'restaurants', 'products']
const EMPTY = {
  ads: { title: '', message: '', festival: '', imageUrl: '', startDate: '', endDate: '', active: true },
  restaurants: { name: '', type: '', address: '', active: true },
  products: { name: '', category: 'FOOD', price: '', imageUrl: '', restaurantId: '', available: true }
}

export default function AdminDashboard() {
  const [tab, setTab] = useState('orders')
  const [rows, setRows] = useState([])
  const [restaurants, setRestaurants] = useState([])
  const [filter, setFilter] = useState('')
  const [form, setForm] = useState(null)
  const [error, setError] = useState('')

  async function load(name = tab) {
    try {
      const data = await api('/admin/' + name)
      setRows(data)
      setRestaurants(await api('/admin/restaurants'))
    } catch (e) { setError(e.message) }
  }

  function open(name, restaurantId = '') {
    setRows([]); setError(''); setFilter(restaurantId); setTab(name)
    setForm(EMPTY[name] ? { ...EMPTY[name] } : null)
  }

  useEffect(() => {
    let current = true
    api('/admin/' + tab).then((d) => current && setRows(d)).catch((e) => setError(e.message))
    api('/admin/restaurants').then((d) => current && setRestaurants(d)).catch(() => {})
    return () => { current = false }
  }, [tab])

  async function act(path, method, body) {
    setError('')
    try { await api(path, method, body); await load() } catch (e) { setError(e.message) }
  }

  async function save(e) {
    e.preventDefault()
    const body = { ...form }
    if (tab === 'products') {
      body.restaurant = { id: Number(form.restaurantId) }
      body.price = Number(form.price)
      delete body.restaurantId
    }
    if (tab === 'ads') {
      body.startDate = form.startDate || null
      body.endDate = form.endDate || null
    }
    await act('/admin/' + tab, 'POST', body)
    setForm({ ...EMPTY[tab] })
  }

  const edit = (r) => setForm(tab === 'products'
    ? { ...r, restaurantId: r.restaurant.id, restaurant: undefined }
    : { ...EMPTY[tab], ...r, startDate: r.startDate || '', endDate: r.endDate || '' })

  const input = (key, label, type = 'text', required = false) => (
    <label>{label}
      <input type={type} value={form[key] ?? ''} required={required} step={type === 'number' ? '0.01' : undefined}
        onChange={(e) => setForm({ ...form, [key]: e.target.value })} />
    </label>
  )
  const toggle = (key, label) => (
    <label className="check">
      <input type="checkbox" checked={form[key]} onChange={(e) => setForm({ ...form, [key]: e.target.checked })} /> {label}
    </label>
  )

  // While a new tab is loading, rows may still belong to the old tab
  const shape = { orders: 'items', users: 'email', ads: 'title', restaurants: 'type', products: 'category' }
  const data = rows.filter((r) => shape[tab] in r)
  const shown = tab === 'products' && filter ? data.filter((p) => p.restaurant.id === Number(filter)) : data

  return (
    <main>
      <nav>
        {TABS.map((t) => <button key={t} className={tab === t ? 'on' : ''} onClick={() => open(t)}>{t.toUpperCase()}</button>)}
      </nav>
      <p className="error">{error}</p>

      {form && (
        <form className="box" onSubmit={save}>
          <h3>{form.id ? 'Edit' : 'Add'} {tab.slice(0, -1)}</h3>
          {tab === 'ads' && <>
            {input('title', 'Title', 'text', true)}{input('message', 'Offer message')}{input('festival', 'Festival')}
            {input('imageUrl', 'Banner image URL')}{input('startDate', 'Start date', 'date')}{input('endDate', 'End date', 'date')}
            {toggle('active', 'Show to users')}
          </>}
          {tab === 'restaurants' && <>
            {input('name', 'Name', 'text', true)}{input('type', 'Type (Veg, Bakery, Grocery...)', 'text', true)}
            {input('address', 'Address')}{toggle('active', 'Active')}
          </>}
          {tab === 'products' && <>
            {input('name', 'Name', 'text', true)}{input('price', 'Price (₹)', 'number', true)}{input('imageUrl', 'Image URL')}
            <label>Category
              <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
                {Object.entries(CATEGORIES).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
              </select>
            </label>
            <label>Restaurant / Store
              <select required value={form.restaurantId} onChange={(e) => setForm({ ...form, restaurantId: e.target.value })}>
                <option value="">Choose</option>
                {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
              </select>
            </label>
            {toggle('available', 'Available')}
          </>}
          <button className="primary">Save</button>
          <button type="button" onClick={() => setForm({ ...EMPTY[tab] })}>Clear</button>
        </form>
      )}

      {tab === 'orders' && <OrderTable orders={shown} showUser actions={(o) => o.status === 'PLACED' && <>
        <button onClick={() => act(`/admin/orders/${o.id}/DELIVERED`, 'PUT')}>Delivered</button>
        <button onClick={() => act(`/admin/orders/${o.id}/CANCELLED`, 'PUT')}>Cancel</button>
      </>} />}

      {tab === 'products' && (
        <select value={filter} onChange={(e) => setFilter(e.target.value)}>
          <option value="">All restaurants</option>
          {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
        </select>
      )}

      {tab !== 'orders' && (
        <div className="scroll">
          <table>
            <tbody>
              {shown.map((r) => (
                <tr key={r.id}>
                  <td>{r.id}</td>
                  {tab === 'users' && <>
                    <td>{r.name}</td><td>{r.email}</td><td>{r.phone}</td>
                    <td>{r.blocked ? 'BLOCKED' : 'Active'}</td>
                    <td><button onClick={() => act(`/admin/users/${r.id}/blocked/${!r.blocked}`, 'PUT')}>{r.blocked ? 'Unblock' : 'Block'}</button></td>
                  </>}
                  {tab === 'ads' && <>
                    <td>{r.title}</td><td>{r.festival}</td><td>{r.startDate} – {r.endDate}</td>
                    <td>{r.active ? 'On' : 'Off'}</td>
                    <td><button onClick={() => edit(r)}>Edit</button><button onClick={() => act('/admin/ads/' + r.id, 'DELETE')}>Delete</button></td>
                  </>}
                  {tab === 'restaurants' && <>
                    <td>{r.name}</td><td>{r.type}</td><td>{r.address}</td><td>{r.active ? 'Active' : 'Hidden'}</td>
                    <td><button onClick={() => edit(r)}>Edit</button><button onClick={() => open('products', String(r.id))}>See items</button></td>
                  </>}
                  {tab === 'products' && <>
                    <td>{r.name}</td><td>{CATEGORIES[r.category]}</td><td>{r.restaurant.name}</td><td>₹{r.price}</td>
                    <td>{r.available ? 'Available' : 'Hidden'}</td>
                    <td><button onClick={() => edit(r)}>Edit / change price</button></td>
                  </>}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </main>
  )
}
