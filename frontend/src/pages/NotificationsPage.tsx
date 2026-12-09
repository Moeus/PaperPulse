import { useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
export default function NotificationsPage() {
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
        throw new Error('浏览器不支持推送')
      const key = await api.pushPublicKey()
      if (!key) throw new Error('尚未配置 VAPID 密钥')
      const registration = await navigator.serviceWorker.register('/sw.js')
      const permission = await Notification.requestPermission()
      if (permission !== 'granted') throw new Error('未获得通知权限')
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
      setPushStatus('浏览器推送已开启')
    } catch (e) {
      setPushStatus(e instanceof Error ? e.message : '推送开启失败')
    }
  }
  return (
    <div className="max-w-4xl">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-extrabold">通知</h1>
        <button onClick={readAll} className="text-sm font-semibold text-teal">
          全部标记已读
        </button>
      </div>
      {!localStorage.getItem('paperpulse.token') ? (
        <div className="card mt-8 p-8">
          请先{' '}
          <Link to="/login" className="text-teal">
            登录
          </Link>
          。
        </div>
      ) : (
        <>
          <div className="card mt-6 flex items-center justify-between gap-4 p-5">
            <div>
              <h2 className="font-bold">浏览器推送</h2>
              <p className="mt-1 text-sm text-slate-500">授权后，在新论文到来时接收提醒。</p>
              {pushStatus && <p className="mt-2 text-xs text-teal">{pushStatus}</p>}
            </div>
            <button
              onClick={enablePush}
              className="rounded-xl bg-teal px-4 py-2 text-sm font-bold text-white"
            >
              开启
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
                    {n.title}
                  </Link>
                  <p className="mt-1 text-xs text-slate-500">
                    {new Date(n.createdAt).toLocaleString('zh-CN')}
                  </p>
                </div>
                {!n.readAt && (
                  <button onClick={() => read(n.id)} className="text-sm text-teal">
                    标记已读
                  </button>
                )}
              </div>
            ))}
            {result.data?.content.length === 0 && (
              <div className="card p-8 text-slate-500">暂无通知。</div>
            )}
          </div>
        </>
      )}
    </div>
  )
}
