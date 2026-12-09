import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import type { Subscription } from '../types/api'
import { useLanguage } from '../hooks/useLanguage'
export default function SubscriptionsPage() {
  const { language, tr } = useLanguage()
  const [name, setName] = useState(''),
    [category, setCategory] = useState('cs.AI'),
    [keywords, setKeywords] = useState(''),
    [frequency, setFrequency] = useState('DAILY'),
    [editing, setEditing] = useState(''),
    [selected, setSelected] = useState(''),
    [historyId, setHistoryId] = useState(''),
    [error, setError] = useState('')
  const client = useQueryClient()
  const items = useQuery({
    queryKey: ['subscriptions'],
    queryFn: api.subscriptions,
    enabled: !!localStorage.getItem('paperpulse.token'),
  })
  const matches = useQuery({
    queryKey: ['subscription-papers', selected],
    queryFn: () => api.subscriptionPapers(selected),
    enabled: !!selected,
  })
  const history = useQuery({
    queryKey: ['subscription-history', historyId],
    queryFn: () => api.subscriptionHistory(historyId),
    enabled: !!historyId,
  })
  function reset() {
    setName('')
    setCategory('cs.AI')
    setKeywords('')
    setFrequency('DAILY')
    setEditing('')
  }
  async function save(e: React.FormEvent) {
    e.preventDefault()
    setError('')
    const input = {
      name,
      categories: [category],
      keywords: keywords
        .split(',')
        .map((x) => x.trim())
        .filter(Boolean),
      frequency,
      enabled: true,
    }
    try {
      if (editing) await api.updateSubscription(editing, input)
      else await api.createSubscription(input)
      reset()
      client.invalidateQueries({ queryKey: ['subscriptions'] })
    } catch {
      setError(tr('保存失败，请检查输入。', 'Could not save. Check your input.'))
    }
  }
  function edit(s: Subscription) {
    setEditing(s.id)
    setName(s.name)
    setCategory(s.categories[0] || 'cs.AI')
    setKeywords(s.keywords.join(', '))
    setFrequency(s.frequency)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }
  async function toggle(s: Subscription) {
    await api.updateSubscription(s.id, {
      name: s.name,
      categories: s.categories,
      keywords: s.keywords,
      frequency: s.frequency,
      enabled: !s.enabled,
    })
    client.invalidateQueries({ queryKey: ['subscriptions'] })
  }
  async function remove(id: string) {
    await api.deleteSubscription(id)
    client.invalidateQueries({ queryKey: ['subscriptions'] })
    if (selected === id) setSelected('')
    if (historyId === id) setHistoryId('')
  }
  return (
    <div className="max-w-4xl">
      <h1 className="text-3xl font-extrabold">{tr('我的订阅', 'My subscriptions')}</h1>
      <p className="mt-2 text-slate-500">
        {tr(
          '关注研究方向，新论文出现时获取站内通知。',
          'Follow research fields and get notified about new papers.',
        )}
      </p>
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
          <form onSubmit={save} className="card mt-8 grid gap-4 p-7 md:grid-cols-2">
            <h2 className="md:col-span-2 text-lg font-bold">
              {editing
                ? tr('编辑订阅', 'Edit subscription')
                : tr('创建订阅', 'Create subscription')}
            </h2>
            <input
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder={tr('订阅名称', 'Subscription name')}
              className="rounded-xl border bg-transparent px-4 py-3"
            />
            <select
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="rounded-xl border bg-transparent px-4 py-3"
            >
              {['cs.AI', 'cs.LG', 'cs.CL', 'cs.CV', 'stat.ML'].map((c) => (
                <option key={c}>{c}</option>
              ))}
            </select>
            <input
              value={keywords}
              onChange={(e) => setKeywords(e.target.value)}
              placeholder={tr('关键词（逗号分隔，可选）', 'Keywords (comma separated, optional)')}
              className="rounded-xl border bg-transparent px-4 py-3"
            />
            <select
              value={frequency}
              onChange={(e) => setFrequency(e.target.value)}
              className="rounded-xl border bg-transparent px-4 py-3"
            >
              <option value="DAILY">{tr('每日通知', 'Daily digest')}</option>
              <option value="IMMEDIATE">{tr('发现后通知', 'Notify when found')}</option>
            </select>
            {error && <p className="text-sm text-red-600">{error}</p>}
            <div className="flex gap-3 md:col-span-2">
              <button className="rounded-xl bg-teal px-5 py-3 text-sm font-bold text-white">
                {editing ? tr('保存修改', 'Save changes') : tr('创建订阅', 'Create subscription')}
              </button>
              {editing && (
                <button
                  type="button"
                  onClick={reset}
                  className="rounded-xl border px-5 py-3 text-sm"
                >
                  {tr('取消', 'Cancel')}
                </button>
              )}
            </div>
          </form>
          <div className="mt-6 space-y-3">
            {items.data?.map((s) => (
              <div key={s.id} className="card p-5">
                <div className="flex items-center justify-between gap-4">
                  <div>
                    <h3 className="font-bold">
                      {s.name}{' '}
                      {!s.enabled && (
                        <span className="ml-2 text-xs text-slate-400">
                          {tr('已暂停', 'Paused')}
                        </span>
                      )}
                    </h3>
                    <p className="mt-1 text-sm text-slate-500">
                      {s.categories.join(', ')} {s.keywords.join(', ')} ·{' '}
                      {s.frequency === 'DAILY'
                        ? tr('每日通知', 'Daily digest')
                        : tr('发现后通知', 'Notify when found')}
                    </p>
                  </div>
                  <div className="flex flex-wrap gap-3 text-sm">
                    <button onClick={() => edit(s)} className="text-teal">
                      {tr('编辑', 'Edit')}
                    </button>
                    <button onClick={() => toggle(s)} className="text-teal">
                      {s.enabled ? tr('暂停', 'Pause') : tr('启用', 'Enable')}
                    </button>
                    <button onClick={() => remove(s.id)} className="text-red-600">
                      {tr('删除', 'Delete')}
                    </button>
                  </div>
                </div>
                <button
                  onClick={() => setSelected(selected === s.id ? '' : s.id)}
                  className="mt-3 text-xs font-semibold text-teal"
                >
                  {selected === s.id
                    ? tr('收起匹配论文', 'Hide matching papers')
                    : tr('查看匹配论文', 'View matching papers')}
                </button>
                <button
                  onClick={() => setHistoryId(historyId === s.id ? '' : s.id)}
                  className="ml-4 mt-3 text-xs font-semibold text-teal"
                >
                  {historyId === s.id
                    ? tr('收起通知历史', 'Hide notification history')
                    : tr('通知历史', 'Notification history')}
                </button>
                {selected === s.id && (
                  <div className="mt-3 space-y-2 border-t pt-3 dark:border-slate-700">
                    {matches.data?.map((p) => (
                      <Link
                        key={p.id}
                        to={`/papers/${p.id}`}
                        className="block text-sm hover:text-teal"
                      >
                        {p.title}
                      </Link>
                    ))}
                    {matches.data?.length === 0 && (
                      <p className="text-sm text-slate-500">
                        {tr('最近 30 天暂无匹配论文。', 'No matching papers in the last 30 days.')}
                      </p>
                    )}
                  </div>
                )}
                {historyId === s.id && (
                  <div className="mt-3 space-y-2 border-t pt-3 dark:border-slate-700">
                    {history.data?.map((n) => (
                      <Link
                        key={n.id}
                        to={`/papers/${n.paperId}`}
                        className="block text-sm hover:text-teal"
                      >
                        {language === 'en' && n.type === 'NEW_PAPER'
                          ? `New paper: ${n.title.replace(/^新论文：/, '')}`
                          : n.title}{' '}
                        ·{' '}
                        {new Date(n.createdAt).toLocaleDateString(
                          language === 'zh' ? 'zh-CN' : 'en-US',
                        )}
                      </Link>
                    ))}
                    {history.data?.length === 0 && (
                      <p className="text-sm text-slate-500">
                        {tr('暂无通知历史。', 'No notification history yet.')}
                      </p>
                    )}
                  </div>
                )}
              </div>
            ))}
            {items.data?.length === 0 && (
              <div className="card p-8 text-slate-500">
                {tr('还没有订阅。', 'No subscriptions yet.')}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  )
}
