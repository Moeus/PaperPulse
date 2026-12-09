import { useState } from 'react'
import { useSearchParams, useLocation, Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { ArrowRight, RefreshCw } from 'lucide-react'
import { api } from '../api/client'
import PaperCard from '../components/PaperCard'
import { useLanguage } from '../hooks/useLanguage'
export default function FeedPage() {
  const { tr } = useLanguage()
  const location = useLocation()
  const [params] = useSearchParams()
  const [category, setCategory] = useState('')
  const [page, setPage] = useState(0)
  const home = location.pathname === '/'
  const signedIn = !!localStorage.getItem('paperpulse.token')
  const tab = location.pathname === '/trending' ? 'trending' : 'latest'
  const q = params.get('q') || ''
  const papers = useQuery({
    queryKey: ['papers', home, signedIn, tab, category, q, page],
    queryFn: async () => {
      if (home && signedIn && !category && !q) {
        const content = await api.recommendations()
        return {
          content,
          number: 0,
          size: content.length,
          totalPages: 1,
          totalElements: content.length,
          last: true,
        }
      }
      return api.papers({ tab, category: category || undefined, q: q || undefined, page })
    },
  })
  const categories = useQuery({ queryKey: ['categories'], queryFn: api.categories })
  return (
    <div className="grid gap-9 xl:grid-cols-[minmax(0,1fr)_280px]">
      <section>
        <div className="mb-8">
          <div className="mb-3 inline-flex items-center gap-2 rounded-full bg-teal/10 px-3 py-1 text-xs font-bold text-teal">
            <span className="h-1.5 w-1.5 rounded-full bg-teal" />
            {tr('探索前沿研究', 'Explore new research')}
          </div>
          <h1 className="text-3xl font-extrabold tracking-tight md:text-4xl">
            {q
              ? `${tr('搜索', 'Search')}: ${q}`
              : location.pathname === '/trending'
                ? tr('热门论文', 'Trending papers')
                : location.pathname === '/latest'
                  ? tr('最新论文', 'Latest papers')
                  : tr('发现值得读的研究', 'Discover research worth reading')}
          </h1>
          <p className="mt-3 text-slate-500 dark:text-slate-400">
            {tr(
              '从 arXiv 发现最新成果，保持对研究领域的敏锐。',
              'Follow new work on arXiv and stay close to your research fields.',
            )}
          </p>
        </div>
        <div className="mb-6 flex gap-2 overflow-x-auto border-b border-slate-200 pb-3 dark:border-slate-700">
          {[
            ['/', tr('为你推荐', 'For you')],
            ['/latest', tr('最新发布', 'Latest')],
            ['/trending', tr('近期热门', 'Trending')],
          ].map(([to, label]) => (
            <Link
              key={to}
              to={to}
              className={`whitespace-nowrap rounded-lg px-4 py-2 text-sm font-semibold ${location.pathname === to ? 'bg-ink text-white dark:bg-teal' : 'text-slate-500 hover:bg-white dark:hover:bg-slate-800'}`}
            >
              {label}
            </Link>
          ))}
        </div>
        <div className="mb-5 xl:hidden">
          <select
            value={category}
            onChange={(e) => {
              setCategory(e.target.value)
              setPage(0)
            }}
            className="w-full rounded-xl border bg-white px-4 py-3 text-sm dark:bg-slate-800"
            aria-label={tr('按研究方向筛选', 'Filter by research field')}
          >
            <option value="">{tr('全部领域', 'All fields')}</option>
            {categories.data?.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
        </div>
        {papers.isLoading ? (
          <div className="space-y-4">
            {[1, 2, 3].map((i) => (
              <div key={i} className="card h-56 animate-pulse bg-slate-100 dark:bg-slate-800" />
            ))}
          </div>
        ) : papers.isError ? (
          <div className="card p-8 text-center">
            <p className="mb-4">
              {tr(
                '论文加载失败，请确认 API 和数据库服务已启动。',
                'Could not load papers. Check that the API and database are running.',
              )}
            </p>
            <button
              onClick={() => papers.refetch()}
              className="inline-flex items-center gap-2 font-semibold text-teal"
            >
              <RefreshCw size={16} />
              {tr('重试', 'Retry')}
            </button>
          </div>
        ) : papers.data?.content.length ? (
          <>
            <div className="space-y-4">
              {papers.data.content.map((p) => (
                <PaperCard key={p.id} paper={p} />
              ))}
            </div>
            <div className="mt-8 flex items-center justify-between text-sm">
              <button
                disabled={page === 0}
                onClick={() => setPage(page - 1)}
                className="rounded-xl border px-4 py-2 disabled:opacity-40"
              >
                {tr('上一页', 'Previous')}
              </button>
              <span>
                {tr('第', 'Page')} {page + 1} · {tr('共', 'Total')} {papers.data.totalElements}{' '}
                {tr('篇', 'papers')}
              </span>
              <button
                disabled={papers.data.last}
                onClick={() => setPage(page + 1)}
                className="rounded-xl border px-4 py-2 disabled:opacity-40"
              >
                {tr('下一页', 'Next')}
              </button>
            </div>
          </>
        ) : (
          <div className="card px-8 py-20 text-center">
            <div className="mb-3 text-4xl">📄</div>
            <h2 className="text-lg font-bold">{tr('还没有找到论文', 'No papers found')}</h2>
            <p className="mt-2 text-sm text-slate-500">
              {home && signedIn && !q && !category
                ? tr(
                    '暂无与你的订阅匹配的论文。可以先创建订阅，或查看最新发布。',
                    'No papers match your subscriptions yet. Create a subscription or browse the latest papers.',
                  )
                : tr(
                    '新项目会在 RSS 定时采集完成后显示真实论文。',
                    'Real papers will appear after the scheduled RSS import runs.',
                  )}
            </p>
          </div>
        )}
      </section>
      <aside className="hidden space-y-6 xl:block">
        <div className="card p-6">
          <h3 className="mb-1 text-lg font-bold">{tr('研究方向', 'Research fields')}</h3>
          <p className="mb-5 text-xs text-slate-500">
            {tr('按 arXiv 分类探索', 'Explore arXiv categories')}
          </p>
          <div className="space-y-1">
            <button
              onClick={() => {
                setCategory('')
                setPage(0)
              }}
              className={`block w-full rounded-lg px-3 py-2 text-left text-sm ${!category ? 'bg-teal/10 font-semibold text-teal' : ''}`}
            >
              {tr('全部领域', 'All fields')}
            </button>
            {categories.data?.map((c) => (
              <button
                key={c}
                onClick={() => {
                  setCategory(c)
                  setPage(0)
                }}
                className={`block w-full rounded-lg px-3 py-2 text-left text-sm ${category === c ? 'bg-teal/10 font-semibold text-teal' : 'hover:bg-slate-50 dark:hover:bg-slate-800'}`}
              >
                {c}
              </button>
            ))}
          </div>
        </div>
        <div className="rounded-2xl bg-ink p-6 text-white">
          <div className="mb-4 text-xs font-bold uppercase tracking-[.2em] text-teal-200">
            PAPERPULSE
          </div>
          <h3 className="text-xl font-bold leading-snug">
            {tr('阅读论文，跟上每一次突破。', 'Read papers. Follow every breakthrough.')}
          </h3>
          <p className="mt-3 text-sm leading-6 text-slate-300">
            {tr(
              '一个专注于学术发现与深度阅读的空间。',
              'A space for research discovery and deeper reading.',
            )}
          </p>
          <Link
            to="/latest"
            className="mt-6 inline-flex items-center gap-2 text-sm font-bold text-teal-200"
          >
            {tr('开始探索', 'Start exploring')}
            <ArrowRight size={16} />
          </Link>
        </div>
      </aside>
    </div>
  )
}
