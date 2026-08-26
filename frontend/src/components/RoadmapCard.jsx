import { motion } from 'framer-motion'
import { Compass } from 'lucide-react'

export default function RoadmapCard({ roadmap }) {
  if (!roadmap) return null
  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className="card bg-gradient-to-br from-sport-primary to-teal-700 text-white"
    >
      <div className="flex items-center gap-2 mb-2">
        <Compass size={20} />
        <h3 className="font-bold">AI Career Roadmap</h3>
      </div>
      <p className="text-sm text-teal-50 mb-3">{roadmap.suggestion}</p>
      <div className="flex items-center gap-2 text-xs">
        <span className="bg-white/15 px-2 py-1 rounded-full">Current: {roadmap.currentLevel}</span>
        <span>→</span>
        <span className="bg-white/25 px-2 py-1 rounded-full font-semibold">Next: {roadmap.suggestedNextLevel}</span>
      </div>

      {roadmap.recommendedClubs?.length > 0 && (
        <div className="mt-4">
          <p className="text-xs uppercase text-teal-100 mb-1">Recommended Clubs</p>
          <ul className="text-sm space-y-1">
            {roadmap.recommendedClubs.map((c) => (
              <li key={c.id} className="bg-white/10 rounded-lg px-3 py-1.5">{c.name} — {c.location}</li>
            ))}
          </ul>
        </div>
      )}

      {roadmap.recommendedLeagues?.length > 0 && (
        <div className="mt-4">
          <p className="text-xs uppercase text-teal-100 mb-1">Recommended Leagues</p>
          <ul className="text-sm space-y-1">
            {roadmap.recommendedLeagues.map((l) => (
              <li key={l.id} className="bg-white/10 rounded-lg px-3 py-1.5">{l.name} — {l.tier}</li>
            ))}
          </ul>
        </div>
      )}
    </motion.div>
  )
}
