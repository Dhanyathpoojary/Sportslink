import { useEffect, useMemo, useState } from 'react'
import { motion } from 'framer-motion'
import { Award, MapPin, Pencil, Plus, Sparkles, Target, Upload, X } from 'lucide-react'
import client from '../api/client.js'
import { useAuth } from '../context/AuthContext.jsx'
import BadgeCard from '../components/BadgeCard.jsx'
import ProgressBar from '../components/ProgressBar.jsx'
import RoadmapCard from '../components/RoadmapCard.jsx'
import RecommendationCard from '../components/RecommendationCard.jsx'
import UnifiedFeed from '../components/UnifiedFeed.jsx'

const ROLES = ['PLAYER', 'COACH', 'CLUB', 'MANAGER']
const SPORTS = ['Football', 'Cricket', 'Badminton', 'Athletics', 'Basketball', 'Hockey', 'Tennis']
const LEVELS = ['SCHOOL', 'CLUB', 'LEAGUE', 'NATIONAL', 'PROFESSIONAL']
const TARGETS = { SCHOOL: 50, CLUB: 150, LEAGUE: 400, NATIONAL: 900, PROFESSIONAL: 900 }

export default function Dashboard() {
  const { updateSession } = useAuth()
  const [profile, setProfile] = useState(null)
  const [roadmap, setRoadmap] = useState(null)
  const [recommendations, setRecommendations] = useState([])
  const [achievements, setAchievements] = useState([])
  const [posts, setPosts] = useState([])
  const [loading, setLoading] = useState(true)
  const [editing, setEditing] = useState(false)
  const [saving, setSaving] = useState(false)
  const [notice, setNotice] = useState('')
  const [achievementForm, setAchievementForm] = useState({ title: '', description: '', category: 'Training', pointsAwarded: 10, files: [] })
  const [postForm, setPostForm] = useState({ content: '', files: [] })
  const [profileForm, setProfileForm] = useState(null)
  const [photoUploading, setPhotoUploading] = useState(false)

  async function loadAll() {
    setLoading(true)
    try {
      const p = await client.get('/profile/me')
      const profileData = p.data
      setProfile(profileData)
      setProfileForm({ ...profileData, roles: profileData.roles || [profileData.primaryRole], sports: profileData.sports || [] })
      const requests = [client.get(`/achievements/user/${profileData.id}`), client.get('/posts/feed'), client.get('/recommendations/me')]
      if ((profileData.roles || []).includes('PLAYER')) requests.push(client.get('/roadmap/me'))
      const [a, po, rec, rm] = await Promise.all(requests)
      setAchievements(a.data)
      setPosts(po.data)
      setRecommendations(rec.data)
      setRoadmap(rm?.data || null)
    } finally { setLoading(false) }
  }

  useEffect(() => { loadAll().catch(() => setNotice('Could not load your profile. Check that the backend is running.')) }, [])

  const playerReady = useMemo(() => profile?.roles?.includes('PLAYER'), [profile])
  const target = TARGETS[profile?.level] || 50
  const progress = Math.min(100, Math.round(((profile?.points || 0) / target) * 100))

  function toggle(list, value) { return list.includes(value) ? list.filter(v => v !== value) : [...list, value] }

  async function saveProfile(e) {
    e.preventDefault()
    if (!profileForm.roles.length || !profileForm.sports.length) return setNotice('Choose at least one role and one sport.')
    setSaving(true)
    try {
      const { data } = await client.put('/profile/me', {
        fullName: profileForm.fullName,
        bio: profileForm.bio,
        location: profileForm.location,
        level: profileForm.level,
        roles: profileForm.roles,
        sports: profileForm.sports,
      })
      setProfile(data)
      updateSession(data)
      setEditing(false)
      setNotice('Profile updated. Recommendations were refreshed next time you open the dashboard.')
      await loadAll()
    } catch (err) { setNotice(err.response?.data?.message || 'Could not update profile.') } finally { setSaving(false) }
  }

  async function submitAchievement(e) {
    e.preventDefault()
    const fd = new FormData()
    fd.append('title', achievementForm.title)
    fd.append('description', achievementForm.description)
    fd.append('category', achievementForm.category)
    fd.append('pointsAwarded', String(achievementForm.pointsAwarded))
    achievementForm.files.forEach(file => fd.append('files', file))
    await client.post('/achievements/with-media', fd)
    setAchievementForm({ title: '', description: '', category: 'Training', pointsAwarded: 10, files: [] })
    await loadAll()
  }

  async function uploadPhoto(file) {
    if (!file) return
    setPhotoUploading(true)
    try {
      const fd = new FormData()
      fd.append('file', file)
      const { data } = await client.post('/profile/me/photo', fd)
      setProfile(data)
      setProfileForm(current => ({ ...current, ...data, roles: data.roles || current?.roles || [], sports: data.sports || current?.sports || [] }))
      updateSession(data)
    } finally { setPhotoUploading(false) }
  }

  async function submitPost(e) {
    e.preventDefault()
    const fd = new FormData()
    fd.append('content', postForm.content)
    postForm.files.forEach(file => fd.append('files', file))
    await client.post('/posts/with-media', fd)
    setPostForm({ content: '', files: [] })
    await loadAll()
  }

  function profileRoles() { return profile?.roles?.join(' · ') || profile?.primaryRole }

  if (loading || !profile) return <div className="py-20 text-center text-slate-400">Loading your SportLink profile…</div>

  return (
    <div className="space-y-6">
      {notice && <div className="bg-teal-50 text-teal-800 px-4 py-3 rounded-xl border border-teal-100 flex items-center justify-between"><span>{notice}</span><button onClick={() => setNotice('')}><X size={16}/></button></div>}

      <div className="grid lg:grid-cols-[1.45fr_0.55fr] gap-6">
        <motion.section initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} className="card relative overflow-hidden">
          <div className="absolute -right-20 -top-20 w-56 h-56 rounded-full bg-sport-primary/10 blur-3xl" />
          <div className="flex flex-col md:flex-row md:items-center gap-5 relative">
            <div className="relative"><div className="w-20 h-20 rounded-2xl overflow-hidden bg-gradient-to-br from-sport-primary to-sport-secondary text-white flex items-center justify-center text-2xl font-black shadow-lg">{profile.profileImageUrl ? <img src={profile.profileImageUrl} alt="Profile" className="w-full h-full object-cover"/> : profile.fullName?.slice(0, 1)?.toUpperCase()}</div><label className="absolute -bottom-2 -right-2 cursor-pointer bg-white border border-slate-200 rounded-full p-2 shadow-sm" title="Change profile photo"><Upload size={13}/><input type="file" accept="image/*" className="hidden" disabled={photoUploading} onChange={e => uploadPhoto(e.target.files?.[0])}/></label></div>
            <div className="flex-1">
              <div className="flex items-center gap-2 flex-wrap"><h1 className="text-2xl font-black text-slate-900">{profile.fullName}</h1><BadgeCard name={profile.badge} tier={profile.badge?.includes('Legend') ? 'PLATINUM' : profile.badge?.includes('Playmaker') ? 'SILVER' : profile.points >= 50 ? 'BRONZE' : 'BRONZE'} icon="🏅" /></div>
              <div className="flex flex-wrap gap-2 mt-2"><span className="chip chip-active">{profileRoles()}</span>{profile.sports.map(s => <span className="chip" key={s}>{s}</span>)}</div>
              <div className="flex flex-wrap items-center gap-4 text-sm text-slate-500 mt-3"><span className="flex items-center gap-1"><MapPin size={15}/> {profile.location || 'Location not added'}</span><span>{profile.achievementCount} achievements</span><span>{profile.points} points</span></div>
            </div>
            <button onClick={() => setEditing(v => !v)} className="self-start md:self-center px-3 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 flex items-center gap-2"><Pencil size={15}/> Edit profile</button>
          </div>
          {playerReady && <div className="mt-5"><ProgressBar current={profile.points} target={target} label={`Progress toward ${roadmap?.suggestedNextLevel || 'next milestone'}`} /></div>}
        </motion.section>

        <section className="card bg-sport-dark text-white border-slate-700">
          <p className="text-xs uppercase tracking-[0.2em] text-teal-200">SportLink Career Score</p>
          <p className="text-5xl font-black mt-3">{profile.points}</p>
          <p className="text-sm text-slate-300 mt-1">Points earned through verified activity, achievements and contributions.</p>
          <div className="mt-4 w-full h-2 bg-white/10 rounded-full overflow-hidden"><div className="h-full bg-gradient-to-r from-sport-primary via-cyan-300 to-sport-secondary" style={{ width: `${playerReady ? progress : Math.min(100, profile.points / 10)}%` }} /></div>
        </section>
      </div>

      {editing && <motion.form onSubmit={saveProfile} initial={{ opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} className="card space-y-4">
        <div className="flex items-center justify-between"><h2 className="font-black text-lg">Edit profile</h2><span className="text-xs text-slate-400">Changes apply immediately</span></div>
        <div className="grid md:grid-cols-2 gap-4"><div><label className="label-ui">Full name</label><input className="input-ui" value={profileForm.fullName} onChange={e => setProfileForm({ ...profileForm, fullName: e.target.value })}/></div><div><label className="label-ui">Location</label><input className="input-ui" value={profileForm.location || ''} onChange={e => setProfileForm({ ...profileForm, location: e.target.value })} placeholder="Mangalore taluk"/></div></div>
        <div><label className="label-ui">Roles</label><div className="flex flex-wrap gap-2 mt-2">{ROLES.map(r => <button type="button" key={r} onClick={() => setProfileForm({ ...profileForm, roles: toggle(profileForm.roles, r) })} className={`chip ${profileForm.roles.includes(r) ? 'chip-active' : ''}`}>{r}</button>)}</div></div>
        <div><label className="label-ui">Sports</label><div className="flex flex-wrap gap-2 mt-2">{SPORTS.map(s => <button type="button" key={s} onClick={() => setProfileForm({ ...profileForm, sports: toggle(profileForm.sports, s) })} className={`chip ${profileForm.sports.includes(s) ? 'chip-active' : ''}`}>{s}</button>)}</div></div>
        {profileForm.roles.includes('PLAYER') && <div><label className="label-ui">Career level</label><select className="input-ui" value={profileForm.level || 'SCHOOL'} onChange={e => setProfileForm({ ...profileForm, level: e.target.value })}>{LEVELS.map(l => <option key={l}>{l}</option>)}</select></div>}
        <div><label className="label-ui">Bio</label><textarea className="input-ui" rows={3} value={profileForm.bio || ''} onChange={e => setProfileForm({ ...profileForm, bio: e.target.value })}/></div>
        <div className="flex justify-end gap-2"><button type="button" onClick={() => setEditing(false)} className="px-4 py-2 rounded-xl bg-slate-100">Cancel</button><button disabled={saving} className="btn-primary disabled:opacity-60">{saving ? 'Saving…' : 'Save profile'}</button></div>
      </motion.form>}

      <div className="grid lg:grid-cols-[1.35fr_0.65fr] gap-6">
        <div className="space-y-6">
          {playerReady && <RoadmapCard roadmap={roadmap} />}

          <section className="card">
            <div className="flex items-center gap-2 mb-4"><Sparkles className="text-sport-secondary" size={20}/><h2 className="text-lg font-black">Context-aware recommendations</h2></div>
            <div className="grid md:grid-cols-2 gap-4">{recommendations.length ? recommendations.map(r => <RecommendationCard key={r.id} item={r}/>) : <p className="text-sm text-slate-400">No recommendations yet. Complete your profile to improve matches.</p>}</div>
          </section>

          <section className="grid md:grid-cols-2 gap-6">
            <form onSubmit={submitPost} className="card space-y-3">
              <div className="flex items-center gap-2"><Plus className="text-sport-primary" size={19}/><h2 className="font-black">Share an update</h2></div>
              <textarea required rows={5} className="input-ui" placeholder="Share a training insight, trial update, match result or career milestone…" value={postForm.content} onChange={e => setPostForm({ ...postForm, content: e.target.value })}/>
              <div className="flex items-center justify-between gap-3"><label className="inline-flex items-center gap-2 px-3 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 cursor-pointer text-sm"><Upload size={16}/> Add media<input type="file" accept="image/*,video/*" multiple className="hidden" onChange={e => setPostForm({ ...postForm, files: [...e.target.files] })}/></label><span className="text-xs text-slate-400">{postForm.files.length} file(s)</span></div>
              <button className="btn-primary w-full">Post to your network</button>
            </form>

            <form onSubmit={submitAchievement} className="card space-y-3">
              <div className="flex items-center gap-2"><Award className="text-sport-gold" size={19}/><h2 className="font-black">Add an achievement</h2></div>
              <input required className="input-ui" placeholder="Achievement title" value={achievementForm.title} onChange={e => setAchievementForm({ ...achievementForm, title: e.target.value })}/>
              <textarea rows={3} className="input-ui" placeholder="What happened?" value={achievementForm.description} onChange={e => setAchievementForm({ ...achievementForm, description: e.target.value })}/>
              <div className="grid grid-cols-2 gap-3"><select className="input-ui" value={achievementForm.category} onChange={e => setAchievementForm({ ...achievementForm, category: e.target.value })}><option>Training</option><option>Tournament</option><option>Selection</option><option>Leadership</option><option>Certification</option></select><input type="number" min="1" max="100" className="input-ui" value={achievementForm.pointsAwarded} onChange={e => setAchievementForm({ ...achievementForm, pointsAwarded: Number(e.target.value) })}/></div>
              <div className="flex items-center justify-between gap-3"><label className="inline-flex items-center gap-2 px-3 py-2 rounded-xl bg-slate-100 hover:bg-slate-200 cursor-pointer text-sm"><Upload size={16}/> Add image/video<input type="file" accept="image/*,video/*" multiple className="hidden" onChange={e => setAchievementForm({ ...achievementForm, files: [...e.target.files] })}/></label><span className="text-xs text-slate-400">{achievementForm.files.length} file(s)</span></div>
              <button className="btn-secondary w-full">Save achievement</button>
            </form>
          </section>

          <section><div className="flex items-center justify-between mb-3"><h2 className="text-lg font-black">Your network feed</h2><span className="text-xs text-slate-400">Posts + achievements</span></div><UnifiedFeed posts={posts} achievements={achievements}/></section>
        </div>

        <aside className="space-y-6">
          <section className="card"><div className="flex items-center gap-2 mb-3"><Target className="text-sport-secondary" size={18}/><h3 className="font-black">Career actions</h3></div><div className="space-y-2 text-sm text-slate-600"><p>Keep your location and sports updated so the recommendation engine can find nearby opportunities.</p>{playerReady && <p>School-level players should collect at least 3 meaningful achievements and target club trials.</p>}<p>Coaches can discover clubs; clubs can discover coaches; managers can monitor competition opportunities.</p></div></section>
          <section className="card"><h3 className="font-black mb-3">What makes a strong profile?</h3><div className="space-y-3 text-sm"><div className="flex gap-3"><span className="text-sport-primary">01</span><span>Clear role(s) and multiple sports.</span></div><div className="flex gap-3"><span className="text-sport-primary">02</span><span>Accurate location and useful bio.</span></div><div className="flex gap-3"><span className="text-sport-primary">03</span><span>Evidence through achievements, posts and media.</span></div></div></section>
        </aside>
      </div>
    </div>
  )
}
