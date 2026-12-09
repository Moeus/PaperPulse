export type ApiResponse<T> = { code: number; message: string; data: T; timestamp: number }
export type Paper = {
  id: string
  arxivId: string
  title: string
  authors: string[]
  abstractText: string
  categories: string[]
  publishedAt: string
  updatedAt: string
  arxivUrl: string
  pdfUrl: string
  likeCount: number
  commentCount: number
}
export type Page<T> = {
  content: T[]
  number: number
  size: number
  totalPages: number
  totalElements: number
  last: boolean
}
export type User = { id: string; email: string; displayName: string }
export type Session = { accessToken: string; user: User }
export type Comment = {
  id: string
  paperId: string
  userId: string
  parentId: string | null
  content: string
  createdAt: string
}
export type AiResult = { paperId: string; language: string; source: string; content: string }
export type AiTask = {
  id: string
  status: 'PENDING' | 'PROCESSING' | 'SUCCESS' | 'FAILED'
  error: string | null
}
export type Subscription = {
  id: string
  name: string
  categories: string[]
  keywords: string[]
  frequency: string
  enabled: boolean
  createdAt: string
}
export type Notification = {
  id: string
  paperId: string
  title: string
  type: string
  readAt: string | null
  createdAt: string
}
