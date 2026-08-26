import { motion } from 'framer-motion'
import { Image as ImageIcon, Trophy } from 'lucide-react'

function Media({ item }) {
  if (!item.media?.length) return null
  return <div className="grid grid-cols-2 gap-2 mt-3">{item.media.map(media => media.mediaType?.startsWith('video/') ? <video key={media.id} controls className="rounded-xl w-full max-h-72 object-cover" src={media.url} /> : <img key={media.id} src={media.url} alt={media.originalName || 'Sports media'} className="rounded-xl w-full max-h-72 object-cover" />)}</div>
}

export default function UnifiedFeed({ posts = [], achievements = [] }) {
  const items = [
    ...posts.map(p => ({ ...p, kind: 'POST', sortDate: p.createdAt })),
    ...achievements.map(a => ({ ...a, kind: 'ACHIEVEMENT', sortDate: a.createdAt })),
  ].sort((a, b) => new Date(b.sortDate) - new Date(a.sortDate))

  if (!items.length) return <div className="card text-sm text-slate-400">Your network is quiet right now. Add a post or achievement to get discovered.</div>

  return <div className="space-y-4">{items.map((item, index) => <motion.article key={`${item.kind}-${item.id}`} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: index * 0.03 }} className="card">
    <div className="flex items-start justify-between gap-4">
      <div><p className="font-bold text-slate-800">{item.kind === 'POST' ? item.authorName : item.authorName}</p><p className="text-xs text-slate-400">{new Date(item.sortDate).toLocaleString()} · {item.kind.toLowerCase()}</p></div>
      {item.kind === 'ACHIEVEMENT' ? <span className="badge-pill bg-sport-gold/10 text-amber-700 border border-sport-gold/30"><Trophy size={13}/> +{item.pointsAwarded} pts</span> : null}
    </div>
    {item.kind === 'ACHIEVEMENT' ? <><h4 className="font-semibold text-slate-900 mt-3">{item.title}</h4>{item.description && <p className="text-sm text-slate-500 mt-1">{item.description}</p>}{item.category && <span className="inline-block mt-2 text-[11px] uppercase tracking-wide text-slate-400">{item.category}</span>}</> : <p className="text-sm text-slate-700 mt-3 whitespace-pre-wrap">{item.content}</p>}
    <Media item={item} />
    {item.media?.length ? <p className="text-[11px] text-slate-400 mt-2 flex items-center gap-1"><ImageIcon size={12}/> {item.media.length} media item{item.media.length > 1 ? 's' : ''}</p> : null}
  </motion.article>)}</div>
}
