import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import PaperCard from '../components/PaperCard'
export default function LibraryPage() {
  const [type, setType] = useState('bookmarked')
  const result = useQuery({
    queryKey: ['library', type],
    queryFn: () => api.library(type),
    enabled: !!localStorage.getItem('paperpulse.token'),
  })
  return (
    <div className="max-w-4xl">
      <h1 className="text-3xl font-extrabold">我的书架</h1>
      <p className="mt-2 text-slate-500">集中管理你想继续阅读的论文。</p>
      <div className="my-7 flex gap-2">
        {[
          ['bookmarked', '已收藏'],
          ['liked', '已点赞'],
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
      {!localStorage.getItem('paperpulse.token') ? (
        <div className="card p-10 text-center">
          请先{' '}
          <Link to="/login" className="font-semibold text-teal">
            登录
          </Link>{' '}
          查看书架。
        </div>
      ) : result.isLoading ? (
        <div className="card h-48 animate-pulse" />
      ) : result.isError ? (
        <div className="card p-10">书架加载失败，请稍后重试。</div>
      ) : result.data?.length ? (
        <div className="space-y-4">
          {result.data.map((p) => (
            <PaperCard key={p.id} paper={p} />
          ))}
        </div>
      ) : (
        <div className="card p-10 text-center">
          这里还没有论文。
          <Link to="/" className="text-teal">
            去发现论文
          </Link>
        </div>
      )}
    </div>
  )
}
