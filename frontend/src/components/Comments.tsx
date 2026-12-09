import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from '../api/client'
export default function Comments({ paperId }: { paperId: string }) {
  const [text, setText] = useState('')
  const [reply, setReply] = useState<string>()
  const [page, setPage] = useState(0)
  const [error, setError] = useState('')
  const queryClient = useQueryClient()
  const result = useQuery({
    queryKey: ['comments', paperId, page],
    queryFn: () => api.comments(paperId, page),
  })
  async function submit(e: React.FormEvent) {
    e.preventDefault()
    setError('')
    try {
      await api.comment(paperId, text, reply)
      setText('')
      setReply(undefined)
      queryClient.invalidateQueries({ queryKey: ['comments', paperId] })
    } catch {
      setError('提交失败，请先登录并检查评论内容。')
    }
  }
  return (
    <section className="mt-6 card p-7 md:p-10">
      <h2 className="mb-5 text-xl font-bold">
        讨论{' '}
        <span className="text-sm font-normal text-slate-400">
          {result.data?.totalElements || 0}
        </span>
      </h2>
      <form onSubmit={submit} className="mb-8">
        <textarea
          value={text}
          onChange={(e) => setText(e.target.value)}
          maxLength={2000}
          required
          placeholder={reply ? '写下你的回复...' : '分享你的看法或提问...'}
          className="min-h-28 w-full rounded-xl border bg-transparent p-4 text-sm outline-none focus:border-teal"
        />
        {reply && (
          <button
            type="button"
            onClick={() => setReply(undefined)}
            className="mr-4 text-xs text-slate-500"
          >
            取消回复
          </button>
        )}
        <button className="mt-3 rounded-xl bg-teal px-5 py-2.5 text-sm font-bold text-white">
          发布评论
        </button>
        {error && (
          <p role="alert" className="mt-2 text-sm text-red-600">
            {error}
          </p>
        )}
      </form>
      {result.isLoading ? (
        <p className="text-slate-500">加载评论中...</p>
      ) : result.isError ? (
        <p className="text-red-600">评论加载失败。</p>
      ) : result.data?.content.length ? (
        <>
          <div className="space-y-5">
            {result.data.content.map((c) => (
              <div key={c.id} className="border-t pt-5 dark:border-slate-700">
                <div className="flex items-center gap-3 text-xs text-slate-500">
                  <span className="grid h-8 w-8 place-items-center rounded-full bg-teal/10 font-bold text-teal">
                    {c.userId.slice(0, 2).toUpperCase()}
                  </span>
                  <span>{c.userId.slice(0, 8)}</span>
                  <span>{new Date(c.createdAt).toLocaleString('zh-CN')}</span>
                </div>
                {c.parentId && (
                  <span className="mt-2 block text-xs text-slate-400">
                    回复评论 {c.parentId.slice(0, 8)}
                  </span>
                )}
                <p className="mt-3 whitespace-pre-wrap text-sm leading-7">{c.content}</p>
                <button
                  onClick={() => setReply(c.id)}
                  className="mt-2 text-xs font-semibold text-teal"
                >
                  回复
                </button>
                {c.userId === localStorage.getItem('paperpulse.userId') && (
                  <button
                    onClick={async () => {
                      await api.deleteComment(c.id)
                      queryClient.invalidateQueries({ queryKey: ['comments', paperId] })
                    }}
                    className="ml-4 text-xs text-red-600"
                  >
                    删除
                  </button>
                )}
              </div>
            ))}
          </div>
          <div className="mt-6 flex justify-between text-sm">
            <button
              disabled={page === 0}
              onClick={() => setPage(page - 1)}
              className="disabled:opacity-40"
            >
              上一页
            </button>
            <span>第 {page + 1} 页</span>
            <button
              disabled={result.data.last}
              onClick={() => setPage(page + 1)}
              className="disabled:opacity-40"
            >
              下一页
            </button>
          </div>
        </>
      ) : (
        <p className="text-sm text-slate-500">还没有讨论。欢迎发表第一条评论。</p>
      )}
    </section>
  )
}
