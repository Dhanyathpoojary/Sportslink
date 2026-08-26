import { Link, useNavigate } from 'react-router-dom'
import { Trophy, LogOut, User2, LayoutDashboard } from 'lucide-react'
import { useAuth } from '../context/AuthContext.jsx'
import NotificationBell from './NotificationBell.jsx'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  return (
    <header className="bg-sport-dark/95 backdrop-blur sticky top-0 z-30 shadow-xl border-b border-white/10">
      <div className="max-w-7xl mx-auto px-4 py-3 flex items-center justify-between gap-4">
        <Link to="/" className="flex items-center gap-2 font-extrabold text-xl tracking-tight">
          <Trophy className="text-sport-gold" size={24} />
          <span>Sport<span className="text-sport-secondary">Link</span></span>
        </Link>
        <nav className="flex items-center gap-2 sm:gap-4 text-sm font-medium">
          <Link to="/leaderboard" className="hover:text-sport-gold transition-colors">Leaderboard</Link>
          {user ? (
            <>
              <Link to="/dashboard" className="hidden sm:flex items-center gap-1 hover:text-sport-gold transition-colors">
                <LayoutDashboard size={15} /> Dashboard
              </Link>
              <NotificationBell />
              <span className="hidden md:flex items-center gap-1 bg-white/10 px-3 py-1.5 rounded-full">
                <User2 size={14} /> {user.fullName} · {user.primaryRole || user.role}
              </span>
              <button
                onClick={() => { logout(); navigate('/login') }}
                className="flex items-center gap-1 bg-sport-secondary px-3 py-1.5 rounded-lg hover:bg-orange-600 transition-colors"
              >
                <LogOut size={14} /> Logout
              </button>
            </>
          ) : (
            <div className="flex items-center gap-2">
              <Link to="/login" className="px-3 py-1.5 rounded-lg hover:bg-white/10 transition-colors">Login</Link>
              <Link to="/register" className="bg-sport-primary px-3 py-1.5 rounded-lg hover:bg-teal-800 transition-colors">Sign up</Link>
            </div>
          )}
        </nav>
      </div>
    </header>
  )
}
