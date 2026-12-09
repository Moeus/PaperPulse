import { useParams, Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { ArrowLeft, ArrowUpRight, FileText } from 'lucide-react'
import { api } from '../api/client'
import Comments from '../components/Comments'
import AiPanel from '../components/AiPanel'
import AssistantPanel from '../components/AssistantPanel'
export default function PaperPage() {
  const { id } = useParams()
  const paper = useQuery({ queryKey: ['paper', id], queryFn: () => api.paper(id!), enabled: !!id })
  if (paper.isLoading) return <div className="card h-80 animate-pulse" />
  if (paper.isError || !paper.data)
    return (
      <div className="card p-8">
        论文加载失败。
        <Link to="/" className="ml-2 text-teal">
          返回首页
        </Link>
      </div>
    )
  const p = paper.data
  return (
    <div>
      <Link
        to="/"
        className="mb-7 inline-flex items-center gap-2 text-sm font-semibold text-slate-500 hover:text-teal"
      >
        <ArrowLeft size={17} />
        返回论文列表
      </Link>
      <div className="card p-7 md:p-10">
        <div className="mb-5 flex flex-wrap gap-2">
          {p.categories?.map((c) => (
            <span key={c} className="pill bg-teal/10 text-teal">
              {c}
            </span>
          ))}
        </div>
        <h1 className="text-2xl font-extrabold leading-tight md:text-4xl">{p.title}</h1>
        <p className="mt-5 text-sm leading-7 text-slate-500">{p.authors?.join(' · ')}</p>
        <p className="mt-2 text-xs text-slate-400">
          arXiv:{p.arxivId} · 发布于 {new Date(p.publishedAt).toLocaleDateString('zh-CN')}
        </p>
        <div className="mt-7 flex flex-wrap gap-3">
          <a
            href="#pdf"
            className="inline-flex items-center gap-2 rounded-xl bg-teal px-5 py-3 text-sm font-bold text-white"
          >
            <FileText size={17} />
            阅读 PDF
          </a>
          <a
            href={p.arxivUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="inline-flex items-center gap-2 rounded-xl border px-5 py-3 text-sm font-bold"
          >
            arXiv 原文
            <ArrowUpRight size={17} />
          </a>
        </div>
      </div>
      <div className="mt-6 grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_340px]">
        <div className="min-w-0">
          <section className="card p-7 md:p-10">
            <h2 className="mb-5 text-xl font-bold">Abstract</h2>
            <p className="whitespace-pre-line leading-8 text-slate-700 dark:text-slate-300">
              {p.abstractText}
            </p>
          </section>
          <AiPanel paperId={p.id} />
          <section id="pdf" className="mt-6 card p-7">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-xl font-bold">PDF Reader</h2>
              <a
                href={p.pdfUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="text-sm font-semibold text-teal"
              >
                新窗口打开 <ArrowUpRight size={14} className="inline" />
              </a>
            </div>
            <p className="mb-4 text-xs text-slate-500">
              如果浏览器无法嵌入 arXiv PDF，请使用上方的原文链接。
            </p>
            <iframe
              src={p.pdfUrl}
              title={`${p.title} PDF`}
              loading="lazy"
              className="h-[70vh] w-full rounded-xl border dark:border-slate-700"
            />
          </section>
          <Comments paperId={p.id} />
        </div>
        <aside className="xl:sticky xl:top-24">
          <AssistantPanel paperId={p.id} />
        </aside>
      </div>
    </div>
  )
}
