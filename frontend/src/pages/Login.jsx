import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { motion } from 'framer-motion'
import { useAuth } from '../context/AuthContext.jsx'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      await login(form.email, form.password)
      navigate('/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed. Check your email and password.')
    } finally { setLoading(false) }
  }

  return (
    <motion.div initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} className="max-w-md mx-auto mt-10">
      <div className="card relative overflow-hidden border-sport-primary/10">
        <div className="absolute -top-16 -right-10 w-36 h-36 rounded-full bg-sport-primary/10 blur-2xl" />
        <h1 className="text-3xl font-black text-slate-900 mb-1 relative">Welcome back</h1>
        <p className="text-sm text-slate-500 mb-6 relative">One profile. Every sports career opportunity.</p>
        {error && <p className="bg-red-50 text-red-600 text-sm px-3 py-2 rounded-lg mb-4">{error}</p>}
        <form onSubmit={handleSubmit} className="space-y-4 relative">
          <div><label className="text-sm font-medium text-slate-600">Email</label><input type="email" required value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} className="mt-1 input-ui" placeholder="you@example.com" /></div>
          <div><label className="text-sm font-medium text-slate-600">Password</label><input type="password" required value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} className="mt-1 input-ui" placeholder="••••••••" /></div>
          <button disabled={loading} className="btn-primary w-full disabled:opacity-60">{loading ? 'Signing in…' : 'Log in'}</button>
        </form>
        <p className="text-sm text-slate-500 mt-6 text-center">New to SportLink? <Link to="/register" className="text-sport-primary font-semibold">Create an account</Link></p>
        <p className="text-xs text-slate-400 mt-4 text-center">Demo: player@sportlink.dev / Password123</p>
      </div>
    </motion.div>
  )
}
