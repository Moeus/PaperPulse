import { useEffect, useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import remarkMath from 'remark-math'
import rehypeKatex from 'rehype-katex'
import { api } from '../api/client'
export default function AiPanel({ paperId }: { paperId: string }) {
  const [language, setLanguage] = useState('zh')
  const [type, setType] = useState('overview')
  const [taskId, setTaskId] = useState('')
  const [error, setError] = useState('')
  const queryClient = useQueryClient()
  const result = useQuery({
    queryKey: ['ai', paperId, type, language],
    queryFn: () => api.aiResult(paperId, type, language),
  })
  const task = useQuery({
    queryKey: ['ai-task', taskId],
    queryFn: () => api.aiTask(taskId),
    enabled: !!taskId,
    refetchInterval: (q) =>
      ['PENDING', 'PROCESSING'].includes(q.state.data?.status || '') ? 2000 : false,
  })
  useEffect(() => {
    if (task.data?.status === 'SUCCESS' && taskId) {
      setTaskId('')
      queryClient.invalidateQueries({ queryKey: ['ai', paperId, type, language] })
    }
  }, [task.data?.status, taskId, queryClient, paperId, type, language])
  async function generate() {
    if (!localStorage.getItem('paperpulse.token')) {
      setError('请先登录，再生成 AI 内容。')
      return
    }
    setError('')
    try {
      const next = await api.aiGenerate(paperId, type, language)
      setTaskId(next.id)
    } catch {
      setError('生成请求失败，请稍后重试。')
    }
  }
  return (
    <section className="mt-6 card p-7 md:p-10">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold">AI 论文解读</h2>
          <p className="mt-1 text-xs text-slate-500">
            生成内容仅依据 arXiv 摘要，不代表同行评审结论。
          </p>
        </div>
        <select
          value={language}
          onChange={(e) => setLanguage(e.target.value)}
          className="rounded-lg border bg-transparent px-3 py-2 text-sm"
        >
          <option value="zh">中文</option>
          <option value="en">English</option>
        </select>
      </div>
      <div className="my-6 flex gap-2">
        {[
          ['overview', '概述'],
          ['analysis', '深度分析'],
        ].map(([value, label]) => (
          <button
            key={value}
            onClick={() => setType(value)}
            className={`rounded-lg px-4 py-2 text-sm font-semibold ${type === value ? 'bg-teal text-white' : 'bg-slate-100 dark:bg-slate-800'}`}
          >
            {label}
          </button>
        ))}
      </div>
      {result.isLoading ? (
        <p className="text-slate-500">加载中...</p>
      ) : result.data ? (
        <div className="prose max-w-none text-sm leading-7 dark:prose-invert">
          <ReactMarkdown remarkPlugins={[remarkGfm, remarkMath]} rehypePlugins={[rehypeKatex]}>
            {result.data.content}
          </ReactMarkdown>
        </div>
      ) : (
        <div className="rounded-xl bg-slate-50 p-6 text-sm text-slate-500 dark:bg-slate-800">
          尚未生成{type === 'overview' ? '概述' : '分析'}。AI 只会根据摘要作答，不会声称已阅读 PDF
          全文。
        </div>
      )}
      {taskId && (
        <p className="mt-4 text-sm text-teal">
          任务状态：{task.data?.status || 'PENDING'}
          {task.data?.error && ` · ${task.data.error}`}
        </p>
      )}
      {error && <p className="mt-4 text-sm text-red-600">{error}</p>}
      <button
        onClick={generate}
        disabled={!!taskId}
        className="mt-5 rounded-xl bg-teal px-5 py-2.5 text-sm font-bold text-white disabled:opacity-50"
      >
        {result.data ? '重新生成' : '生成内容'}
      </button>
    </section>
  )
}
