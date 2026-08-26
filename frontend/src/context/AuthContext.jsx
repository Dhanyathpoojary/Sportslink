import { createContext, useContext, useState } from 'react'
import client from '../api/client.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const raw = localStorage.getItem('sportlink_user')
    return raw ? JSON.parse(raw) : null
  })

  function persist(data) {
    localStorage.setItem('sportlink_token', data.token)
    localStorage.setItem('sportlink_user', JSON.stringify(data))
    setUser(data)
  }

  async function login(email, password) {
    const { data } = await client.post('/auth/login', { email, password })
    persist(data)
    return data
  }

  async function register(payload) {
    const { data } = await client.post('/auth/register', payload)
    persist(data)
    return data
  }

  function logout() {
    localStorage.removeItem('sportlink_token')
    localStorage.removeItem('sportlink_user')
    setUser(null)
  }

  function updateSession(profile) {
    const current = user || {}
    const next = {
      ...current,
      userId: profile.id,
      email: profile.email,
      fullName: profile.fullName,
      primaryRole: profile.primaryRole,
      roles: profile.roles,
      sports: profile.sports,
    }
    localStorage.setItem('sportlink_user', JSON.stringify(next))
    setUser(next)
  }

  return (
    <AuthContext.Provider value={{ user, login, register, logout, updateSession }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
