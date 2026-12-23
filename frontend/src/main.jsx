import React, { useState } from 'react'
import { createRoot } from 'react-dom/client'
import Login from './Login.jsx'
import UserDashboard from './UserDashboard.jsx'
import AdminDashboard from './AdminDashboard.jsx'
import { loadSession, saveSession } from './api.js'
import './styles.css'

function App() {
  const [session, setSession] = useState(loadSession)
  const change = (s) => { saveSession(s); setSession(s) }

  if (!session) return <Login onLogin={change} />
  return (
    <>
      <header>
        <b>Shop App</b>
        <span>{session.name} ({session.role}) <button onClick={() => change(null)}>Logout</button></span>
      </header>
      {session.role === 'ADMIN' ? <AdminDashboard /> : <UserDashboard />}
    </>
  )
}

createRoot(document.getElementById('root')).render(<App />)
