import { lazy, Suspense } from 'react'
import { Routes, Route } from 'react-router-dom'
import Layout from './components/Layout'
import { useLanguage } from './hooks/useLanguage'
const FeedPage = lazy(() => import('./pages/FeedPage'))
const PaperPage = lazy(() => import('./pages/PaperPage'))
const AuthPage = lazy(() => import('./pages/AuthPage'))
const LibraryPage = lazy(() => import('./pages/LibraryPage'))
const SubscriptionsPage = lazy(() => import('./pages/SubscriptionsPage'))
const NotificationsPage = lazy(() => import('./pages/NotificationsPage'))
const SettingsPage = lazy(() => import('./pages/SettingsPage'))
export default function App() {
  const { tr } = useLanguage()
  return (
    <Suspense
      fallback={
        <div className="p-10 text-center text-slate-500">{tr('加载中...', 'Loading...')}</div>
      }
    >
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<FeedPage />} />
          <Route path="latest" element={<FeedPage />} />
          <Route path="trending" element={<FeedPage />} />
          <Route path="papers/:id" element={<PaperPage />} />
          <Route path="login" element={<AuthPage />} />
          <Route path="library" element={<LibraryPage />} />
          <Route path="subscriptions" element={<SubscriptionsPage />} />
          <Route path="notifications" element={<NotificationsPage />} />
          <Route path="settings" element={<SettingsPage />} />
        </Route>
      </Routes>
    </Suspense>
  )
}
