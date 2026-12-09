import { useState } from 'react'
import ReactMarkdown from 'react-markdown'
import { api } from '../api/client'
import { useLanguage } from '../hooks/useLanguage'
type Message = { role: 'user' | 'assistant'; content: string }
export default function AssistantPanel({ paperId }: { paperId: string }) {
  const { tr } = useLanguage()
  const [conversationId, setConversationId] = useState('')
  const [messages, setMessages] = useState<Message[]>([])
  const [input, setInput] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  async function send(e: React.FormEvent) {
    e.preventDefault()
    if (!input.trim() || busy) return
    if (!localStorage.getItem('paperpulse.token')) {
      setError(tr('请先登录使用论文助手。', 'Log in to use the paper assistant.'))
      return
    }
    setBusy(true)
    setError('')
    const question = input.trim()
    setInput('')
    setMessages((old) => [
      ...old,
      { role: 'user', content: question },
      { role: 'assistant', content: '' },
    ])
    try {
      let id = conversationId
      if (!id) {
        id = (await api.conversation(paperId)).id
        setConversationId(id)
      }
      const response = await fetch(`/api/v1/ai/conversations/${id}/messages/stream`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('paperpulse.token')}`,
        },
        body: JSON.stringify({ question }),
      })
      if (!response.ok || !response.body) throw new Error(tr('请求失败', 'Request failed'))
      const reader = response.body.getReader(),
        decoder = new TextDecoder()
      let buffer = ''
      while (true) {
        const { done, value } = await reader.read()
        if (done) break
        buffer += decoder.decode(value, { stream: true })
        const chunks = buffer.split('\n\n')
        buffer = chunks.pop() || ''
        for (const chunk of chunks) {
          const event = chunk.match(/event:\s?(.*)/)?.[1],
            data = chunk.match(/data:\s?(.*)/)?.[1]
          if (event === 'error') throw new Error(data || tr('模型服务错误', 'Model service error'))
          if (event === 'delta' && data)
            setMessages((old) => {
              const next = [...old]
              next[next.length - 1] = {
                role: 'assistant',
                content: next[next.length - 1].content + data,
              }
              return next
            })
        }
      }
    } catch {
      setError(
        tr(
          '回答失败，请检查 AI 配置并重试。',
          'Could not get an answer. Check the AI settings and try again.',
        ),
      )
    } finally {
      setBusy(false)
    }
  }
  return (
    <section className="mt-6 card p-7 md:p-10">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-xl font-bold">{tr('论文助手', 'Paper assistant')}</h2>
          <p className="mt-1 text-xs text-slate-500">
            {tr(
              '基于摘要回答；缺少全文证据时会说明。',
              'Answers use the abstract and will note when full-text evidence is unavailable.',
            )}
          </p>
        </div>
        <button
          onClick={() => {
            setConversationId('')
            setMessages([])
          }}
          className="text-xs font-semibold text-teal"
        >
          {tr('新对话', 'New chat')}
        </button>
      </div>
      <div className="mt-6 max-h-96 space-y-4 overflow-y-auto">
        {messages.length === 0 ? (
          <div className="rounded-xl bg-slate-50 p-5 text-sm text-slate-500 dark:bg-slate-800">
            {tr(
              '试着问：这篇论文主要解决什么问题？',
              'Try asking: What problem does this paper address?',
            )}
          </div>
        ) : (
          messages.map((m, i) => (
            <div
              key={i}
              className={`rounded-xl p-4 text-sm ${m.role === 'user' ? 'ml-8 bg-teal/10' : 'mr-8 bg-slate-50 dark:bg-slate-800'}`}
            >
              <div className="mb-2 text-xs font-bold text-teal">
                {m.role === 'user' ? tr('你', 'You') : tr('AI 助手', 'AI assistant')}
              </div>
              <ReactMarkdown>{m.content || tr('正在思考...', 'Thinking...')}</ReactMarkdown>
            </div>
          ))
        )}
      </div>
      <form onSubmit={send} className="mt-5 flex gap-2">
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          maxLength={2000}
          placeholder={tr('针对这篇论文提问...', 'Ask about this paper...')}
          className="min-w-0 flex-1 rounded-xl border bg-transparent px-4 py-3 text-sm outline-none focus:border-teal"
        />
        <button
          disabled={busy}
          className="rounded-xl bg-teal px-5 text-sm font-bold text-white disabled:opacity-50"
        >
          {tr('发送', 'Send')}
        </button>
      </form>
      {error && (
        <p role="alert" className="mt-3 text-sm text-red-600">
          {error}
        </p>
      )}
    </section>
  )
}
