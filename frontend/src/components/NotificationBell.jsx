import { useEffect, useState } from 'react'
import { Bell } from 'lucide-react'
import client from '../api/client.js'

export default function NotificationBell() {
  const [notifications, setNotifications] = useState([])
  const [open, setOpen] = useState(false)

  useEffect(() => {
    client.get('/notifications/me').then((r) => setNotifications(r.data)).catch(() => {})
  }, [])

  const unread = notifications.filter((n) => !n.isRead).length

  return (
    <div className="relative">
      <button onClick={() => setOpen(!open)} className="relative p-2 rounded-full hover:bg-white/10">
        <Bell size={18} />
        {unread > 0 && (
          <span className="absolute -top-1 -right-1 bg-sport-secondary text-white text-[10px] rounded-full w-4 h-4 flex items-center justify-center">
            {unread}
          </span>
        )}
      </button>
      {open && (
        <div className="absolute right-0 mt-2 w-72 bg-white text-slate-800 rounded-xl shadow-lg border border-slate-100 max-h-80 overflow-y-auto z-30">
          {notifications.length === 0 && <p className="p-4 text-sm text-slate-400">No notifications yet.</p>}
          {notifications.map((n) => (
            <div key={n.id} className={`px-4 py-3 border-b border-slate-50 text-sm ${!n.isRead ? 'bg-teal-50' : ''}`}>
              <p className="font-semibold text-xs uppercase text-sport-primary">{n.type}</p>
              <p>{n.message}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
