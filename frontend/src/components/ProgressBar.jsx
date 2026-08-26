export default function ProgressBar({ current, target, label }) {
  const pct = Math.min(100, Math.round((current / target) * 100))
  return (
    <div>
      {label && (
        <div className="flex justify-between text-xs text-slate-500 mb-1">
          <span>{label}</span>
          <span>{current} / {target} pts</span>
        </div>
      )}
      <div className="w-full h-3 bg-slate-200 rounded-full overflow-hidden">
        <div
          className="h-full bg-gradient-to-r from-sport-primary to-sport-secondary rounded-full animate-progress-fill"
          style={{ '--progress-width': `${pct}%`, width: `${pct}%` }}
        />
      </div>
    </div>
  )
}
