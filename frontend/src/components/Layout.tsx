import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import {
  Bell,
  BookMarked,
  BookOpen,
  Compass,
  Flame,
  Home,
  Menu,
  Moon,
  Search,
  Settings,
  Sun,
  X,
} from 'lucide-react'
import { api } from '../api/client'
import { useLanguage } from '../hooks/useLanguage'
const links = [
  { to: '/', zh: '发现', en: 'Discover', icon: Home },
  { to: '/latest', zh: '最新论文', en: 'Latest papers', icon: Compass },
  { to: '/trending', zh: '热门论文', en: 'Trending papers', icon: Flame },
  { to: '/library', zh: '我的书架', en: 'My library', icon: BookMarked },
  { to: '/subscriptions', zh: '我的订阅', en: 'Subscriptions', icon: BookOpen },
  { to: '/notifications', zh: '通知', en: 'Notifications', icon: Bell },
]
export default function Layout() {
  const { language, setLanguage, tr } = useLanguage()
  const [dark, setDark] = useState(localStorage.getItem('paperpulse.theme') === 'dark')
  const [open, setOpen] = useState(false)
  const [q, setQ] = useState('')
  const navigate = useNavigate()
  useEffect(() => {
    document.documentElement.classList.toggle('dark', dark)
  }, [dark])
  function toggle() {
    setDark(!dark)
    localStorage.setItem('paperpulse.theme', !dark ? 'dark' : 'light')
  }
  return (
    <div className="min-h-screen">
      <div className="fixed inset-y-0 left-0 z-40 hidden w-64 border-r border-slate-200 bg-white px-5 py-7 dark:border-slate-700 dark:bg-[#101c1d] lg:block">
        <Sidebar close={() => setOpen(false)} />
      </div>
      {open && (
        <div className="fixed inset-0 z-40 bg-black/40 lg:hidden" onClick={() => setOpen(false)}>
          <div
            className="h-full w-64 bg-white px-5 py-7 dark:bg-[#101c1d]"
            onClick={(e) => e.stopPropagation()}
          >
            <button
              className="mb-5"
              onClick={() => setOpen(false)}
              aria-label={tr('关闭菜单', 'Close menu')}
            >
              <X />
            </button>
            <Sidebar close={() => setOpen(false)} />
          </div>
        </div>
      )}
      <div className="lg:pl-64">
        <header className="sticky top-0 z-30 flex h-20 items-center gap-4 border-b border-slate-200 bg-white/90 px-5 backdrop-blur dark:border-slate-700 dark:bg-[#101c1d]/90 md:px-9">
          <button
            className="lg:hidden"
            onClick={() => setOpen(true)}
            aria-label={tr('打开菜单', 'Open menu')}
          >
            <Menu />
          </button>
          <form
            className="flex max-w-xl flex-1 items-center gap-3 rounded-xl border border-slate-200 bg-slate-50 px-4 py-2.5 dark:border-slate-700 dark:bg-slate-800"
            onSubmit={(e) => {
              e.preventDefault()
              navigate('/?q=' + encodeURIComponent(q))
            }}
          >
            <Search className="h-5 w-5 text-slate-400" />
            <input
              value={q}
              onChange={(e) => setQ(e.target.value)}
              placeholder={tr('搜索论文标题或摘要...', 'Search paper titles or abstracts...')}
              className="w-full bg-transparent text-sm outline-none"
            />
          </form>
          <button
            onClick={() => setLanguage(language === 'zh' ? 'en' : 'zh')}
            className="rounded-xl border px-2.5 py-2 text-xs font-bold dark:border-slate-700"
            aria-label={tr('切换到英文', 'Switch to Chinese')}
          >
            {language === 'zh' ? 'EN' : '中文'}
          </button>
          <button
            onClick={toggle}
            className="rounded-xl p-2.5 hover:bg-slate-100 dark:hover:bg-slate-800"
            aria-label={tr('切换主题', 'Toggle theme')}
          >
            {dark ? <Sun size={20} /> : <Moon size={20} />}
          </button>
          {localStorage.getItem('paperpulse.token') ? (
            <button
              onClick={async () => {
                await api.logout().catch(() => {})
                localStorage.removeItem('paperpulse.token')
                localStorage.removeItem('paperpulse.userId')
                navigate('/login')
              }}
              className="rounded-xl border px-4 py-2.5 text-sm font-semibold"
            >
              {tr('退出', 'Log out')}
            </button>
          ) : (
            <Link
              to="/login"
              className="rounded-xl bg-teal px-4 py-2.5 text-sm font-semibold text-white hover:bg-teal/90"
            >
              {tr('登录', 'Log in')}
            </Link>
          )}
        </header>
        <main className="mx-auto max-w-7xl px-5 py-8 md:px-9">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
function Sidebar({ close }: { close: () => void }) {
  const { tr } = useLanguage()
  return (
    <>
      <Link to="/" onClick={close} className="mb-11 flex items-center gap-3 px-2">
        <span className="grid h-10 w-10 place-items-center rounded-xl bg-teal text-white">
          <BookOpen size={23} />
        </span>
        <span className="text-xl font-extrabold tracking-tight">
          Paper<span className="text-teal">Pulse</span>
        </span>
      </Link>
      <div className="mb-4 px-3 text-[11px] font-bold uppercase tracking-[.18em] text-slate-400">
        {tr('探索', 'Explore')}
      </div>
      <nav className="space-y-1">
        {links.map(({ to, zh, en, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            end={to === '/'}
            onClick={close}
            className={({ isActive }) =>
              `flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-semibold ${isActive ? 'bg-teal/10 text-teal' : 'text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800'}`
            }
          >
            <Icon size={19} />
            {tr(zh, en)}
          </NavLink>
        ))}
      </nav>
      <div className="my-7 border-t border-slate-200 dark:border-slate-700" />
      <div className="mb-4 px-3 text-[11px] font-bold uppercase tracking-[.18em] text-slate-400">
        {tr('个人空间', 'Personal')}
      </div>
      <Link
        to="/settings"
        className="flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-semibold text-slate-600 hover:bg-slate-100 dark:text-slate-300"
      >
        <Settings size={19} />
        {tr('设置', 'Settings')}
      </Link>
      <div className="absolute bottom-8 left-5 right-5 rounded-2xl bg-teal/10 p-4 text-sm text-teal">
        <div className="mb-2 font-bold">{tr('让研究更清晰', 'Make research clearer')}</div>
        <p className="leading-relaxed">
          {tr(
            '从最新论文开始，追踪值得关注的想法。',
            'Start with new papers and follow ideas worth exploring.',
          )}
        </p>
      </div>
    </>
  )
}
