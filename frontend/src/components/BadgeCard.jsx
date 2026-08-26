import { motion } from 'framer-motion'

const TIER_STYLES = {
  BRONZE: 'bg-sport-bronze/15 text-sport-bronze border-sport-bronze/40',
  SILVER: 'bg-sport-silver/15 text-slate-600 border-sport-silver/40',
  GOLD: 'bg-sport-gold/15 text-amber-600 border-sport-gold/50',
  PLATINUM: 'bg-purple-100 text-purple-700 border-purple-300',
  default: 'bg-slate-100 text-slate-600 border-slate-300',
}

export default function BadgeCard({ name, tier = 'default', icon = '🏅' }) {
  const style = TIER_STYLES[tier] || TIER_STYLES.default
  return (
    <motion.div
      initial={{ opacity: 0, scale: 0.85 }}
      animate={{ opacity: 1, scale: 1 }}
      whileHover={{ scale: 1.05 }}
      className={`badge-pill border ${style}`}
    >
      <span>{icon}</span> {name}
    </motion.div>
  )
}
