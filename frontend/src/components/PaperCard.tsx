import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ArrowUpRight, Bookmark, Heart, MessageCircle } from 'lucide-react'
import { api } from '../api/client'
import type { Paper } from '../types/api'
import { useLanguage } from '../hooks/useLanguage'
export default function PaperCard({
  paper,
  initialLiked = false,
  initialSaved = false,
  onChanged,
}: {
  paper: Paper
  initialLiked?: boolean
  initialSaved?: boolean
  onChanged?: () => void
}) {
  const { language, tr } = useLanguage()
  const navigate = useNavigate(),
    [liked, setLiked] = useState(initialLiked),
    [saved, setSaved] = useState(initialSaved),
    [busy, setBusy] = useState(false)
  async function act(type: 'like' | 'bookmark') {
    if (!localStorage.getItem('paperpulse.token')) {
      navigate('/login')
      return
    }
    setBusy(true)
    try {
      if (type === 'like') {
        await (liked ? api.unlike(paper.id) : api.like(paper.id))
        setLiked(!liked)
      } else {
        await (saved ? api.unbookmark(paper.id) : api.bookmark(paper.id))
        setSaved(!saved)
      }
      onChanged?.()
    } finally {
      setBusy(false)
    }
  }
  return (
    <article className="card p-6 hover:border-teal/40 md:p-7">
      <div className="mb-4 flex flex-wrap items-center gap-2">
        {paper.categories?.map((c) => (
          <span key={c} className="pill bg-teal/10 text-teal">
            {c}
          </span>
        ))}
        <span className="ml-auto text-xs text-slate-400">
          {new Date(paper.publishedAt).toLocaleDateString(language === 'zh' ? 'zh-CN' : 'en-US')}
        </span>
      </div>
      <Link to={`/papers/${paper.id}`} className="group">
        <h2 className="mb-3 text-xl font-bold leading-snug group-hover:text-teal">{paper.title}</h2>
      </Link>
      <p className="mb-4 text-sm text-slate-500 dark:text-slate-400">
        {paper.authors?.join(' · ')}
      </p>
      <p className="line-clamp-3 text-sm leading-7 text-slate-600 dark:text-slate-300">
        {paper.abstractText}
      </p>
      <div className="mt-6 flex items-center gap-5 border-t border-slate-100 pt-5 text-sm text-slate-500 dark:border-slate-700">
        <button
          disabled={busy}
          onClick={() => act('like')}
          className={`flex items-center gap-1.5 ${liked ? 'text-rose-500' : ''}`}
          aria-label={tr('点赞', 'Like')}
        >
          <Heart size={17} fill={liked ? 'currentColor' : 'none'} />
          {paper.likeCount + Number(liked) - Number(initialLiked)}
        </button>
        <span className="flex items-center gap-1.5">
          <MessageCircle size={17} />
          {paper.commentCount}
        </span>
        <button
          disabled={busy}
          onClick={() => act('bookmark')}
          className={`flex items-center gap-1.5 ${saved ? 'text-teal' : ''}`}
          aria-label={tr('收藏', 'Bookmark')}
        >
          <Bookmark size={17} fill={saved ? 'currentColor' : 'none'} />
          {saved ? tr('已收藏', 'Saved') : tr('收藏', 'Save')}
        </button>
        <a
          className="ml-auto flex items-center gap-1 font-semibold text-teal"
          href={paper.arxivUrl}
          target="_blank"
          rel="noopener noreferrer"
        >
          arXiv <ArrowUpRight size={16} />
        </a>
      </div>
    </article>
  )
}
