import { motion } from 'framer-motion'
import { MapPin, Sparkles, Trophy, UserRound, Building2 } from 'lucide-react'

const icons = { COACH: UserRound, CLUB: Building2, LEAGUE: Trophy, AI_TIP: Sparkles }

export default function RecommendationCard({ item }) {
  const Icon = icons[item.type] || Sparkles
  return (
    <motion.div whileHover={{ y: -3 }} className="card p-4 hover:shadow-lg transition-shadow">
      <div className="flex gap-3">
        <div className="w-10 h-10 rounded-xl bg-sport-primary/10 text-sport-primary flex items-center justify-center shrink-0"><Icon size={19} /></div>
        <div className="min-w-0">
          <div className="flex items-start justify-between gap-2"><h4 className="font-bold text-slate-800">{item.title}</h4>{item.score ? <span className="text-[11px] font-bold text-sport-primary bg-teal-50 px-2 py-1 rounded-full">{item.score}% match</span> : null}</div>
          <p className="text-sm text-slate-500 mt-1">{item.description}</p>
          <p className="text-xs text-slate-400 mt-2">{item.reason}</p>
          {item.targetLocation && <p className="text-xs text-slate-400 mt-2 flex items-center gap-1"><MapPin size={13} /> {item.targetLocation}</p>}
        </div>
      </div>
    </motion.div>
  )
}
