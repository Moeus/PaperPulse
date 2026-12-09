import { afterEach, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import PaperCard from './PaperCard'
import { LanguageProvider } from '../hooks/useLanguage'
import { api } from '../api/client'
import type { Paper } from '../types/api'

vi.mock('../api/client', () => ({ api: { unbookmark: vi.fn(), unlike: vi.fn() } }))

afterEach(() => {
  cleanup()
  localStorage.removeItem('paperpulse.token')
  vi.clearAllMocks()
})

const paper: Paper = {
  id: 'paper-1',
  arxivId: '1234.5678',
  title: 'A useful paper',
  authors: ['Researcher'],
  abstractText: 'Abstract',
  categories: ['cs.AI'],
  publishedAt: '2026-01-01T00:00:00Z',
  updatedAt: '2026-01-01T00:00:00Z',
  arxivUrl: 'https://arxiv.org/abs/1234.5678',
  pdfUrl: 'https://arxiv.org/pdf/1234.5678',
  likeCount: 3,
  commentCount: 0,
}

it('removes an existing bookmark from the library', async () => {
  localStorage.setItem('paperpulse.token', 'test-token')
  vi.mocked(api.unbookmark).mockResolvedValue(undefined)
  const changed = vi.fn()
  render(
    <MemoryRouter>
      <LanguageProvider>
        <PaperCard paper={paper} initialSaved onChanged={changed} />
      </LanguageProvider>
    </MemoryRouter>,
  )
  fireEvent.click(screen.getByRole('button', { name: '收藏' }))
  await waitFor(() => expect(api.unbookmark).toHaveBeenCalledWith('paper-1'))
  expect(changed).toHaveBeenCalledOnce()
})
