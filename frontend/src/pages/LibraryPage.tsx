import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import PaperCard from '../components/PaperCard'
import { useLanguage } from '../hooks/useLanguage'
export default function LibraryPage() {
  const { tr } = useLanguage()
  const queryClient = useQueryClient()
  const [type, setType] = useState('bookmarked')
  const [q, setQ] = useState('')
  const result = useQuery({
    queryKey: ['library', type],
    queryFn: () => api.library(type),
    enabled: !!localStorage.getItem('paperpulse.token'),
  })
  const filtered = result.data?.filter((paper) =>
    paper.title.toLowerCase().includes(q.toLowerCase()),
  )
  return (
    <div className="max-w-4xl">
      <h1 className="text-3xl font-extrabold">{tr('我的书架', 'My library')}</h1>
      <p className="mt-2 text-slate-500">
        {tr('集中管理你想继续阅读的论文。', 'Keep the papers you want to read again in one place.')}
      </p>
      <div className="my-7 flex gap-2">
        {[
          ['bookmarked', tr('已收藏', 'Bookmarked')],
          ['liked', tr('已点赞', 'Liked')],
        ].map(([value, label]) => (
          <button
            key={value}
            onClick={() => setType(value)}
            className={`rounded-xl px-4 py-2 text-sm font-semibold ${type === value ? 'bg-teal text-white' : 'border'}`}
          >
            {label}
          </button>
        ))}
      </div>
      <input
        value={q}
        onChange={(e) => setQ(e.target.value)}
        placeholder={tr('搜索书架中的论文标题', 'Search titles in your library')}
        className="mb-5 w-full rounded-xl border bg-transparent px-4 py-3 text-sm"
      />
      {!localStorage.getItem('paperpulse.token') ? (
        <div className="card p-10 text-center">
          {tr('请先', 'Please')}{' '}
          <Link to="/login" className="font-semibold text-teal">
            {tr('登录', 'log in')}
          </Link>{' '}
          {tr('查看书架。', 'to view your library.')}
        </div>
      ) : result.isLoading ? (
        <div className="card h-48 animate-pulse" />
      ) : result.isError ? (
        <div className="card p-10">
          {tr('书架加载失败，请稍后重试。', 'Could not load your library. Please try again.')}
        </div>
      ) : filtered?.length ? (
        <div className="space-y-4">
          {filtered.map((p) => (
            <PaperCard
              key={`${type}-${p.id}`}
              paper={p}
              initialLiked={type === 'liked'}
              initialSaved={type === 'bookmarked'}
              onChanged={() => queryClient.invalidateQueries({ queryKey: ['library'] })}
            />
          ))}
        </div>
      ) : (
        <div className="card p-10 text-center">
          {tr('这里还没有论文。', 'No papers here yet.')}
          <Link to="/" className="text-teal">
            {tr('去发现论文', 'Discover papers')}
          </Link>
        </div>
      )}
    </div>
  )
}
