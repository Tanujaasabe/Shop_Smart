import React, { useEffect, useState } from 'react'
import { api, CATEGORIES } from './api.js'
import OrderTable from './OrderTable.jsx'

export default function UserDashboard() {
  const [products, setProducts] = useState([])
  const [ads, setAds] = useState([])
  const [orders, setOrders] = useState([])
  const [category, setCategory] = useState('FOOD')
  const [cart, setCart] = useState({})
  const [address, setAddress] = useState('')
  const [payment, setPayment] = useState('COD')
  const [pending, setPending] = useState(null) // order waiting for OTP or payment
  const [otp, setOtp] = useState('')
  const [message, setMessage] = useState('')

  const fail = (e) => setMessage(e.message)
  const refresh = () => {
    api('/catalog/products').then(setProducts).catch(fail)
    api('/catalog/ads').then(setAds).catch(fail)
    api('/orders').then(setOrders).catch(fail)
  }
  useEffect(refresh, [])

  const lines = products.filter((p) => cart[p.id])
  const total = lines.reduce((sum, p) => sum + p.price * cart[p.id], 0)
  const setQty = (id, q) => setCart((c) => ({ ...c, [id]: Math.min(50, Math.max(0, q)) }))

  async function run(action) {
    setMessage('')
    try { await action() } catch (e) { fail(e) }
    refresh()
  }

  const placeOrder = () => run(async () => {
    const res = await api('/orders', 'POST', {
      address, paymentMethod: payment,
      items: lines.map((p) => ({ productId: p.id, quantity: cart[p.id] }))
    })
    setPending({ ...res, step: 'otp' })
    setOtp('')
  })

  const verify = () => run(async () => {
    const order = await api(`/orders/${pending.orderId}/verify`, 'POST', { otp })
    setCart({})
    if (order.status === 'AWAITING_PAYMENT') setPending({ ...pending, step: 'pay' })
    else { setPending(null); setMessage('Order placed successfully. Pay cash on delivery.') }
  })

  const pay = (id) => run(async () => {
    await api(`/orders/${id}/phonepe-demo`, 'POST')
    setPending(null)
    setMessage('Demo payment done. Order placed successfully.')
  })

  return (
    <main>
      {ads.map((a) => (
        <section key={a.id} className="banner" style={a.imageUrl ? { backgroundImage: `linear-gradient(#0008,#0008),url("${a.imageUrl}")` } : {}}>
          <h2>{a.title}</h2>
          <p>{a.message}</p>
        </section>
      ))}

      <nav>
        {Object.entries(CATEGORIES).map(([k, label]) => (
          <button key={k} className={category === k ? 'on' : ''} onClick={() => setCategory(k)}>{label}</button>
        ))}
      </nav>

      <div className="grid">
        {products.filter((p) => p.category === category).map((p) => (
          <article key={p.id}>
            {p.imageUrl && <img src={p.imageUrl} alt={p.name} />}
            <b>{p.name}</b>
            <small>{p.restaurant.name} · {p.restaurant.type}</small>
            <span>₹{p.price}</span>
            <div>
              <button onClick={() => setQty(p.id, (cart[p.id] || 0) - 1)}>−</button>
              <span className="qty">{cart[p.id] || 0}</span>
              <button onClick={() => setQty(p.id, (cart[p.id] || 0) + 1)}>+</button>
            </div>
          </article>
        ))}
      </div>

      <section className="box">
        <h3>Cart</h3>
        {lines.length === 0 && <p>Your cart is empty.</p>}
        {lines.map((p) => <p key={p.id}>{p.name} × {cart[p.id]} = ₹{p.price * cart[p.id]}</p>)}
        {lines.length > 0 && !pending && (
          <>
            <p><b>Total: ₹{total}</b></p>
            <input placeholder="Delivery address" value={address} onChange={(e) => setAddress(e.target.value)} />
            <select value={payment} onChange={(e) => setPayment(e.target.value)}>
              <option value="COD">Cash on Delivery</option>
              <option value="PHONEPE">PhonePe (demo)</option>
            </select>
            <button className="primary" onClick={placeOrder}>Order now</button>
          </>
        )}
        {pending?.step === 'otp' && (
          <div>
            <p>Enter the OTP for order #{pending.orderId} (₹{pending.total}).
              {pending.demoOtp && <b> Demo OTP: {pending.demoOtp}</b>}</p>
            <input value={otp} maxLength="6" placeholder="6 digit OTP" onChange={(e) => setOtp(e.target.value)} />
            <button className="primary" onClick={verify}>Verify OTP</button>
            <button onClick={() => setPending(null)}>Close</button>
          </div>
        )}
        {pending?.step === 'pay' && (
          <div>
            <p>PhonePe demo: no real money is taken.</p>
            <button className="primary" onClick={() => pay(pending.orderId)}>Pay ₹{pending.total}</button>
          </div>
        )}
        <p className="error">{message}</p>
      </section>

      <h3>My order history</h3>
      <OrderTable orders={orders} actions={(o) => o.status === 'AWAITING_PAYMENT' &&
        <button onClick={() => pay(o.id)}>Pay (demo)</button>} />
    </main>
  )
}
