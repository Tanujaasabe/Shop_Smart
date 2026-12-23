import React from 'react'

export default function OrderTable({ orders, actions, showUser }) {
  return (
    <div className="scroll">
      <table>
        <thead>
          <tr>
            <th>#</th><th>Date</th>{showUser && <th>Customer</th>}<th>Items</th>
            <th>Total</th><th>Payment</th><th>Status</th><th></th>
          </tr>
        </thead>
        <tbody>
          {orders.map((o) => (
            <tr key={o.id}>
              <td>{o.id}</td>
              <td>{new Date(o.createdAt).toLocaleString()}</td>
              {showUser && <td>{o.user.name}<br />{o.user.phone}<br />{o.address}</td>}
              <td>{o.items.map((i) => `${i.productName} × ${i.quantity} @ ₹${i.price}`).join(', ')}</td>
              <td>₹{o.total}</td>
              <td>{o.paymentMethod} / {o.paymentStatus}</td>
              <td>{o.status}</td>
              <td>{actions?.(o)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
