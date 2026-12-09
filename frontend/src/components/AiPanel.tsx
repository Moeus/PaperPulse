import { useEffect, useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import remarkMath from 'remark-math'
import rehypeKatex from 'rehype-katex'
import { api } from '../api/client'
import { useLanguage } from '../hooks/useLanguage'
export default function AiPanel({ paperId }: { paperId: string }) {
  const { language: uiLanguage, tr } = useLanguage()
  const [language, setLanguage] = useState(uiLanguage)
  const [type, setType] = useState('overview')
  const [taskId, setTaskId] = useState('')
  const [error, setError] = useState('')
  const queryClient = useQueryClient()
  useEffect(() => setLanguage(uiLanguage), [uiLanguage])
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
      setError(tr('请先登录，再生成 AI 内容。', 'Log in to generate AI content.'))
      return
    }
    setError('')
    try {
      const next = await api.aiGenerate(paperId, type, language)
      setTaskId(next.id)
    } catch {
      setError(tr('生成请求失败，请稍后重试。', 'Could not start generation. Please try again.'))
    }
  }
  return (
    <section className="mt-6 card p-7 md:p-10">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold">{tr('AI 论文解读', 'AI paper insights')}</h2>
          <p className="mt-1 text-xs text-slate-500">
            {tr(
              '生成内容仅依据 arXiv 摘要，不代表同行评审结论。',
              'Generated content uses only the arXiv abstract and is not peer review.',
            )}
          </p>
        </div>
        <select
          value={language}
          onChange={(e) => setLanguage(e.target.value === 'en' ? 'en' : 'zh')}
          className="rounded-lg border bg-transparent px-3 py-2 text-sm"
        >
          <option value="zh">中文</option>
          <option value="en">English</option>
        </select>
      </div>
      <div className="my-6 flex gap-2">
        {[
          ['overview', tr('概述', 'Overview')],
          ['analysis', tr('深度分析', 'Analysis')],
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
        <p className="text-slate-500">{tr('加载中...', 'Loading...')}</p>
      ) : result.data ? (
        <div className="prose max-w-none text-sm leading-7 dark:prose-invert">
          <ReactMarkdown remarkPlugins={[remarkGfm, remarkMath]} rehypePlugins={[rehypeKatex]}>
            {result.data.content}
          </ReactMarkdown>
        </div>
      ) : (
        <div className="rounded-xl bg-slate-50 p-6 text-sm text-slate-500 dark:bg-slate-800">
          {tr(
            '尚未生成内容。AI 只会根据摘要作答，不会声称已阅读 PDF 全文。',
            'No content has been generated. The AI uses only the abstract and will not claim to have read the full PDF.',
          )}
        </div>
      )}
      {taskId && (
        <p className="mt-4 text-sm text-teal">
          {tr('任务状态', 'Task status')}: {task.data?.status || 'PENDING'}
          {task.data?.error && ` · ${task.data.error}`}
        </p>
      )}
      {error && <p className="mt-4 text-sm text-red-600">{error}</p>}
      <button
        onClick={generate}
        disabled={!!taskId}
        className="mt-5 rounded-xl bg-teal px-5 py-2.5 text-sm font-bold text-white disabled:opacity-50"
      >
        {result.data ? tr('重新生成', 'Regenerate') : tr('生成内容', 'Generate')}
      </button>
    </section>
  )
}
