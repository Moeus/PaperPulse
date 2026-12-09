import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { useLanguage } from '../hooks/useLanguage'
export default function NotificationsPage() {
  const { language, tr } = useLanguage()
  const [pushStatus, setPushStatus] = useState('')
  const client = useQueryClient()
  const result = useQuery({
    queryKey: ['notifications'],
    queryFn: api.notifications,
    enabled: !!localStorage.getItem('paperpulse.token'),
  })
  async function read(id: string) {
    await api.readNotification(id)
    client.invalidateQueries({ queryKey: ['notifications'] })
  }
  async function readAll() {
    await api.readAllNotifications()
    client.invalidateQueries({ queryKey: ['notifications'] })
  }
  async function enablePush() {
    try {
      if (!('serviceWorker' in navigator) || !('PushManager' in window))
        throw new Error(tr('浏览器不支持推送', 'This browser does not support push notifications'))
      const key = await api.pushPublicKey()
      if (!key) throw new Error(tr('尚未配置 VAPID 密钥', 'VAPID keys are not configured'))
      const registration = await navigator.serviceWorker.register('/sw.js')
      const permission = await Notification.requestPermission()
      if (permission !== 'granted')
        throw new Error(tr('未获得通知权限', 'Notification permission was not granted'))
      const bytes = Uint8Array.from(atob(key.replace(/-/g, '+').replace(/_/g, '/')), (c) =>
        c.charCodeAt(0),
      )
      const subscription = await registration.pushManager.subscribe({
        userVisibleOnly: true,
        applicationServerKey: bytes,
      })
      const json = subscription.toJSON()
      await api.pushSubscribe({
        endpoint: subscription.endpoint,
        p256dh: json.keys?.p256dh || '',
        auth: json.keys?.auth || '',
      })
      setPushStatus(tr('浏览器推送已开启', 'Browser push is enabled'))
    } catch (e) {
      setPushStatus(e instanceof Error ? e.message : tr('推送开启失败', 'Could not enable push'))
    }
  }
  return (
    <div className="max-w-4xl">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-extrabold">{tr('通知', 'Notifications')}</h1>
        <button onClick={readAll} className="text-sm font-semibold text-teal">
          {tr('全部标记已读', 'Mark all as read')}
        </button>
      </div>
      {!localStorage.getItem('paperpulse.token') ? (
        <div className="card mt-8 p-8">
          {tr('请先', 'Please')}{' '}
          <Link to="/login" className="text-teal">
            {tr('登录', 'log in')}
          </Link>
          {tr('。', ' first.')}
        </div>
      ) : (
        <>
          <div className="card mt-6 flex items-center justify-between gap-4 p-5">
            <div>
              <h2 className="font-bold">{tr('浏览器推送', 'Browser push')}</h2>
              <p className="mt-1 text-sm text-slate-500">
                {tr(
                  '授权后，在新论文到来时接收提醒。',
                  'Get alerts when new papers arrive after granting permission.',
                )}
              </p>
              {pushStatus && <p className="mt-2 text-xs text-teal">{pushStatus}</p>}
            </div>
            <button
              onClick={enablePush}
              className="rounded-xl bg-teal px-4 py-2 text-sm font-bold text-white"
            >
              {tr('开启', 'Enable')}
            </button>
          </div>
          <div className="mt-8 space-y-3">
            {result.data?.content.map((n) => (
              <div
                key={n.id}
                className={`card flex items-center justify-between gap-4 p-5 ${!n.readAt ? 'border-teal/40' : ''}`}
              >
                <div>
                  <Link
                    to={`/papers/${n.paperId}`}
                    onClick={() => read(n.id)}
                    className="font-semibold hover:text-teal"
                  >
                    {language === 'en' && n.type === 'NEW_PAPER'
                      ? `New paper: ${n.title.replace(/^新论文：/, '')}`
                      : language === 'en' && n.type === 'COMMENT_REPLY'
                        ? 'Your comment received a reply'
                        : n.title}
                  </Link>
                  <p className="mt-1 text-xs text-slate-500">
                    {new Date(n.createdAt).toLocaleString(language === 'zh' ? 'zh-CN' : 'en-US')}
                  </p>
                </div>
                {!n.readAt && (
                  <button onClick={() => read(n.id)} className="text-sm text-teal">
                    {tr('标记已读', 'Mark as read')}
                  </button>
                )}
              </div>
            ))}
            {result.data?.content.length === 0 && (
              <div className="card p-8 text-slate-500">
                {tr('暂无通知。', 'No notifications yet.')}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  )
}
