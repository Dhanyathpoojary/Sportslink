import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { motion } from 'framer-motion'
import { useAuth } from '../context/AuthContext.jsx'

const ROLES = ['PLAYER', 'COACH', 'CLUB', 'MANAGER']
const SPORTS = ['Football', 'Cricket', 'Badminton', 'Athletics', 'Basketball', 'Hockey', 'Tennis']
const LEVELS = ['SCHOOL', 'CLUB', 'LEAGUE', 'NATIONAL', 'PROFESSIONAL']

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ fullName: '', email: '', password: '', role: 'PLAYER', level: 'SCHOOL', location: '', bio: '' })
  const [sports, setSports] = useState(['Football'])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  function toggleSport(sport) {
    setSports(current => current.includes(sport) ? current.filter(s => s !== sport) : [...current, sport])
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    if (!sports.length) { setError('Select at least one sport.'); return }
    setLoading(true)
    try {
      await register({ ...form, roles: [form.role], sports })
      navigate('/dashboard')
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed')
    } finally { setLoading(false) }
  }

  return (
    <motion.div initial={{ opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} className="max-w-2xl mx-auto mt-6">
      <div className="card">
        <h1 className="text-3xl font-black text-slate-900 mb-1">Build your SportLink profile</h1>
        <p className="text-sm text-slate-500 mb-6">Choose your starting role and as many sports as you want. You can edit both later.</p>
        {error && <p className="bg-red-50 text-red-600 text-sm px-3 py-2 rounded-lg mb-4">{error}</p>}
        <form onSubmit={handleSubmit} className="grid md:grid-cols-2 gap-4">
          <div className="md:col-span-2"><label className="label-ui">Full name</label><input required value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} className="input-ui" /></div>
          <div><label className="label-ui">Email</label><input type="email" required value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} className="input-ui" /></div>
          <div><label className="label-ui">Password</label><input type="password" required minLength={8} value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} className="input-ui" /></div>
          <div className="md:col-span-2"><label className="label-ui">Starting role</label><div className="flex flex-wrap gap-2 mt-2">{ROLES.map(role => <button type="button" key={role} onClick={() => setForm({ ...form, role })} className={`chip ${form.role === role ? 'chip-active' : ''}`}>{role}</button>)}</div></div>
          {form.role === 'PLAYER' && <div><label className="label-ui">Current level</label><select value={form.level} onChange={e => setForm({ ...form, level: e.target.value })} className="input-ui">{LEVELS.map(l => <option key={l}>{l}</option>)}</select></div>}
          <div className={form.role === 'PLAYER' ? '' : 'md:col-span-2'}><label className="label-ui">Location</label><input value={form.location} onChange={e => setForm({ ...form, location: e.target.value })} placeholder="e.g. Mangalore taluk" className="input-ui" /></div>
          <div className="md:col-span-2"><label className="label-ui">Sports</label><div className="flex flex-wrap gap-2 mt-2">{SPORTS.map(sport => <button type="button" key={sport} onClick={() => toggleSport(sport)} className={`chip ${sports.includes(sport) ? 'chip-active' : ''}`}>{sport}</button>)}</div></div>
          <div className="md:col-span-2"><label className="label-ui">Short bio</label><textarea rows={3} value={form.bio} onChange={e => setForm({ ...form, bio: e.target.value })} placeholder="What are you known for in sport?" className="input-ui" /></div>
          <button disabled={loading} type="submit" className="btn-primary md:col-span-2 disabled:opacity-60">{loading ? 'Creating profile…' : 'Create my profile'}</button>
        </form>
        <p className="text-sm text-slate-500 mt-6 text-center">Already have an account? <Link to="/login" className="text-sport-primary font-semibold">Log in</Link></p>
      </div>
    </motion.div>
  )
}
