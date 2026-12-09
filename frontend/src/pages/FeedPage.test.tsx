import { afterEach, describe, expect, it, vi } from 'vitest'
import { render, screen, cleanup } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter } from 'react-router-dom'
import FeedPage from './FeedPage'
import { api } from '../api/client'
vi.mock('../api/client', () => ({ api: { papers: vi.fn(), categories: vi.fn() } }))
afterEach(() => {
  cleanup()
  vi.clearAllMocks()
})
function page() {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } })
  return render(
    <QueryClientProvider client={client}>
      <MemoryRouter>
        <FeedPage />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}
describe('FeedPage', () => {
  it('shows a useful error when the paper API fails', async () => {
    vi.mocked(api.papers).mockRejectedValue(new Error('offline'))
    vi.mocked(api.categories).mockResolvedValue([])
    page()
    expect(await screen.findByText(/论文加载失败/)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /重试/ })).toBeInTheDocument()
  })
  it('does not invent papers for an empty feed', async () => {
    vi.mocked(api.papers).mockResolvedValue({
      content: [],
      number: 0,
      size: 20,
      totalPages: 0,
      totalElements: 0,
      last: true,
    })
    vi.mocked(api.categories).mockResolvedValue([])
    page()
    expect(await screen.findByText('还没有找到论文')).toBeInTheDocument()
  })
})
