import { useEffect, useState } from 'react'
import client from '../api/client.js'
import LeaderboardTable from '../components/LeaderboardTable.jsx'

export default function LeaderboardPage() {
  const [entries, setEntries] = useState([])
  const [loading, setLoading] = useState(true)
  useEffect(() => { client.get('/achievements/leaderboard').then(r => setEntries(r.data)).finally(() => setLoading(false)) }, [])
  return <div className="max-w-4xl mx-auto"><h1 className="text-3xl font-black text-slate-900 mb-2">🏆 Global Leaderboard</h1><p className="text-sm text-slate-500 mb-5">A public snapshot of SportLink activity points and badges.</p>{loading ? <p className="text-slate-400">Loading…</p> : <LeaderboardTable entries={entries}/>}</div>
}
