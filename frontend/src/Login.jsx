import React, { useState } from 'react'
import { api } from './api.js'

const MODES = { user: 'User Login', register: 'New User', admin: 'Admin Login' }
const PATHS = { user: '/auth/user/login', register: '/auth/register', admin: '/auth/admin/login' }

export default function Login({ onLogin }) {
  const [mode, setMode] = useState('user')
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '' })
  const [error, setError] = useState('')

  const field = (key, label, type = 'text') => (
    <input type={type} placeholder={label} value={form[key]} required
      onChange={(e) => setForm({ ...form, [key]: e.target.value })} />
  )

  async function submit(e) {
    e.preventDefault()
    setError('')
    try { onLogin(await api(PATHS[mode], 'POST', form)) } catch (err) { setError(err.message) }
  }

  return (
    <main className="login">
      <h1>Shop App</h1>
      <nav>
        {Object.entries(MODES).map(([k, label]) => (
          <button key={k} className={mode === k ? 'on' : ''} onClick={() => { setMode(k); setError('') }}>{label}</button>
        ))}
      </nav>
      <form onSubmit={submit}>
        {mode === 'register' && field('name', 'Full name')}
        {field('email', 'Email', 'email')}
        {mode === 'register' && field('phone', '10 digit phone')}
        {field('password', 'Password', 'password')}
        <button className="primary">{MODES[mode]}</button>
      </form>
      <p className="error">{error}</p>
    </main>
  )
}
