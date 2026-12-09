import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { useLanguage } from '../hooks/useLanguage'
export default function SettingsPage() {
  const { tr } = useLanguage()
  const client = useQueryClient()
  const profile = useQuery({
    queryKey: ['profile'],
    queryFn: api.profile,
    enabled: !!localStorage.getItem('paperpulse.token'),
  })
  const [name, setName] = useState('')
  const [current, setCurrent] = useState('')
  const [next, setNext] = useState('')
  const [message, setMessage] = useState('')
  async function saveName(e: React.FormEvent) {
    e.preventDefault()
    try {
      await api.updateProfile(name)
      client.invalidateQueries({ queryKey: ['profile'] })
      setMessage(tr('资料已更新', 'Profile updated'))
    } catch {
      setMessage(tr('更新失败', 'Update failed'))
    }
  }
  async function savePassword(e: React.FormEvent) {
    e.preventDefault()
    try {
      await api.changePassword(current, next)
      setCurrent('')
      setNext('')
      setMessage(tr('密码已更新', 'Password updated'))
    } catch {
      setMessage(
        tr(
          '密码修改失败，请检查当前密码',
          'Could not change password. Check your current password.',
        ),
      )
    }
  }
  return (
    <div className="max-w-xl">
      <h1 className="text-3xl font-extrabold">{tr('设置', 'Settings')}</h1>
      {!localStorage.getItem('paperpulse.token') ? (
        <div className="card mt-8 p-8">
          {tr('请先', 'Please')}{' '}
          <Link to="/login" className="text-teal">
            {tr('登录', 'log in')}
          </Link>
          {tr('。', ' first.')}
        </div>
      ) : (
        <>
          <form onSubmit={saveName} className="card mt-8 space-y-4 p-7">
            <h2 className="text-lg font-bold">{tr('个人资料', 'Profile')}</h2>
            <p className="text-sm text-slate-500">{profile.data?.email}</p>
            <input
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder={profile.data?.displayName || tr('显示名称', 'Display name')}
              required
              maxLength={60}
              className="w-full rounded-xl border bg-transparent px-4 py-3"
            />
            <button className="rounded-xl bg-teal px-5 py-2.5 text-sm font-bold text-white">
              {tr('保存资料', 'Save profile')}
            </button>
          </form>
          <form onSubmit={savePassword} className="card mt-6 space-y-4 p-7">
            <h2 className="text-lg font-bold">{tr('修改密码', 'Change password')}</h2>
            <input
              type="password"
              value={current}
              onChange={(e) => setCurrent(e.target.value)}
              placeholder={tr('当前密码', 'Current password')}
              required
              className="w-full rounded-xl border bg-transparent px-4 py-3"
            />
            <input
              type="password"
              value={next}
              onChange={(e) => setNext(e.target.value)}
              placeholder={tr('新密码（至少 8 位）', 'New password (at least 8 characters)')}
              required
              minLength={8}
              className="w-full rounded-xl border bg-transparent px-4 py-3"
            />
            <button className="rounded-xl bg-teal px-5 py-2.5 text-sm font-bold text-white">
              {tr('修改密码', 'Change password')}
            </button>
          </form>
          {message && <p className="mt-4 text-sm text-teal">{message}</p>}
        </>
      )}
    </div>
  )
}
