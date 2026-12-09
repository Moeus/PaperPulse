import axios from 'axios'
import type {
  ApiResponse,
  Page,
  Paper,
  Session,
  Comment,
  AiResult,
  AiTask,
  Subscription,
  Notification,
} from '../types/api'
export const client = axios.create({ baseURL: '/api/v1', timeout: 15000 })
client.interceptors.request.use((config) => {
  const token = localStorage.getItem('paperpulse.token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
client.interceptors.response.use(
  (response) => response,
  async (error) => {
    const config = error.config as typeof error.config & { _retry?: boolean }
    if (
      error.response?.status === 401 &&
      config &&
      !config._retry &&
      !config.url?.startsWith('/auth/')
    ) {
      config._retry = true
      try {
        const refreshed = (await axios.post<ApiResponse<Session>>('/api/v1/auth/refresh')).data.data
        localStorage.setItem('paperpulse.token', refreshed.accessToken)
        return client(config)
      } catch {
        localStorage.removeItem('paperpulse.token')
      }
    }
    return Promise.reject(error)
  },
)
export const api = {
  papers: async (params: { tab?: string; category?: string; q?: string; page?: number }) =>
    (await client.get<ApiResponse<Page<Paper>>>('/papers', { params })).data.data,
  paper: async (id: string) => (await client.get<ApiResponse<Paper>>(`/papers/${id}`)).data.data,
  categories: async () => (await client.get<ApiResponse<string[]>>('/papers/categories')).data.data,
  login: async (email: string, password: string) =>
    (await client.post<ApiResponse<Session>>('/auth/login', { email, password })).data.data,
  register: async (email: string, password: string, displayName: string) =>
    (await client.post<ApiResponse<Session>>('/auth/register', { email, password, displayName }))
      .data.data,
  like: async (id: string) => (await client.put(`/papers/${id}/like`)).data,
  unlike: async (id: string) => (await client.delete(`/papers/${id}/like`)).data,
  bookmark: async (id: string) => (await client.put(`/papers/${id}/bookmark`)).data,
  unbookmark: async (id: string) => (await client.delete(`/papers/${id}/bookmark`)).data,
  library: async (type: string) =>
    (await client.get<ApiResponse<Paper[]>>('/users/me/library', { params: { type } })).data.data,
  comments: async (id: string, page = 0) =>
    (await client.get<ApiResponse<Page<Comment>>>(`/papers/${id}/comments`, { params: { page } }))
      .data.data,
  comment: async (id: string, content: string, parentId?: string) =>
    (await client.post<ApiResponse<Comment>>(`/papers/${id}/comments`, { content, parentId })).data
      .data,
  deleteComment: async (id: string) => (await client.delete(`/comments/${id}`)).data,
  aiResult: async (id: string, type: string, language: string) =>
    (
      await client.get<ApiResponse<AiResult | null>>(`/papers/${id}/ai/${type}`, {
        params: { language },
      })
    ).data.data,
  aiGenerate: async (id: string, type: string, language: string) =>
    (
      await client.post<ApiResponse<AiTask>>(`/papers/${id}/ai/${type}`, null, {
        params: { language },
      })
    ).data.data,
  aiTask: async (id: string) =>
    (await client.get<ApiResponse<AiTask>>(`/ai/tasks/${id}`)).data.data,
  conversation: async (id: string) =>
    (await client.post<ApiResponse<{ id: string }>>(`/papers/${id}/ai/conversations`)).data.data,
  subscriptions: async () =>
    (await client.get<ApiResponse<Subscription[]>>('/subscriptions')).data.data,
  recommendations: async () =>
    (await client.get<ApiResponse<Paper[]>>('/subscriptions/recommendations')).data.data,
  createSubscription: async (input: Omit<Subscription, 'id' | 'createdAt'>) =>
    (await client.post<ApiResponse<Subscription>>('/subscriptions', input)).data.data,
  updateSubscription: async (id: string, input: Omit<Subscription, 'id' | 'createdAt'>) =>
    (await client.put<ApiResponse<Subscription>>(`/subscriptions/${id}`, input)).data.data,
  deleteSubscription: async (id: string) => (await client.delete(`/subscriptions/${id}`)).data,
  subscriptionPapers: async (id: string) =>
    (await client.get<ApiResponse<Paper[]>>(`/subscriptions/${id}/papers`)).data.data,
  subscriptionHistory: async (id: string) =>
    (await client.get<ApiResponse<Notification[]>>(`/subscriptions/${id}/history`)).data.data,
  notifications: async () =>
    (await client.get<ApiResponse<Page<Notification>>>('/notifications')).data.data,
  unreadCount: async () =>
    (await client.get<ApiResponse<number>>('/notifications/unread-count')).data.data,
  readNotification: async (id: string) => (await client.put(`/notifications/${id}/read`)).data,
  readAllNotifications: async () => (await client.put('/notifications/read-all')).data,
  pushPublicKey: async () =>
    (await client.get<ApiResponse<string>>('/push-subscriptions/public-key')).data.data,
  pushSubscribe: async (input: { endpoint: string; p256dh: string; auth: string }) =>
    (await client.post('/push-subscriptions', input)).data,
  logout: async () => (await client.post('/auth/logout')).data,
  profile: async () =>
    (await client.get<ApiResponse<{ id: string; email: string; displayName: string }>>('/users/me'))
      .data.data,
  updateProfile: async (displayName: string) =>
    (
      await client.patch<ApiResponse<{ id: string; email: string; displayName: string }>>(
        '/users/me',
        { displayName },
      )
    ).data.data,
  changePassword: async (currentPassword: string, newPassword: string) =>
    (await client.put('/users/me/password', { currentPassword, newPassword })).data,
}
