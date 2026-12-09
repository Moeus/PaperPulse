import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { api } from '../api/client'
import { useLanguage } from '../hooks/useLanguage'
export default function AuthPage() {
  const { tr } = useLanguage()
  const [register, setRegister] = useState(false)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [name, setName] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const navigate = useNavigate()
  async function submit(e: React.FormEvent) {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      const session = register
        ? await api.register(email, password, name)
        : await api.login(email, password)
      localStorage.setItem('paperpulse.token', session.accessToken)
      localStorage.setItem('paperpulse.userId', session.user.id)
      navigate('/')
    } catch {
      setError(
        tr(
          '登录或注册失败，请检查输入后重试。',
          'Login or registration failed. Check your details and try again.',
        ),
      )
    } finally {
      setBusy(false)
    }
  }
  return (
    <div className="mx-auto max-w-md pt-12">
      <div className="card p-8">
        <Link to="/" className="text-sm font-semibold text-teal">
          ← {tr('返回首页', 'Back to home')}
        </Link>
        <h1 className="mt-7 text-3xl font-extrabold">
          {register ? tr('创建账户', 'Create an account') : tr('欢迎回来', 'Welcome back')}
        </h1>
        <p className="mt-2 text-sm text-slate-500">
          {tr(
            '登录后管理你的论文收藏与研究动态。',
            'Sign in to manage saved papers and research updates.',
          )}
        </p>
        <form onSubmit={submit} className="mt-8 space-y-4">
          {register && (
            <label className="block text-sm font-semibold">
              {tr('显示名称', 'Display name')}
              <input
                required
                maxLength={60}
                value={name}
                onChange={(e) => setName(e.target.value)}
                className="mt-2 w-full rounded-xl border bg-transparent px-4 py-3 outline-none focus:border-teal"
              />
            </label>
          )}
          <label className="block text-sm font-semibold">
            {tr('邮箱', 'Email')}
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-2 w-full rounded-xl border bg-transparent px-4 py-3 outline-none focus:border-teal"
            />
          </label>
          <label className="block text-sm font-semibold">
            {tr('密码', 'Password')}
            <input
              type="password"
              required
              minLength={register ? 8 : 1}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-2 w-full rounded-xl border bg-transparent px-4 py-3 outline-none focus:border-teal"
            />
          </label>
          {error && (
            <p role="alert" className="text-sm text-red-600">
              {error}
            </p>
          )}
          <button
            disabled={busy}
            className="w-full rounded-xl bg-teal py-3 font-bold text-white disabled:opacity-50"
          >
            {busy
              ? tr('请稍候...', 'Please wait...')
              : register
                ? tr('注册', 'Sign up')
                : tr('登录', 'Log in')}
          </button>
        </form>
        <button
          onClick={() => {
            setRegister(!register)
            setError('')
          }}
          className="mt-5 w-full text-sm font-semibold text-teal"
        >
          {register
            ? tr('已有账户？立即登录', 'Already have an account? Log in')
            : tr('没有账户？创建账户', 'New here? Create an account')}
        </button>
      </div>
    </div>
  )
}
