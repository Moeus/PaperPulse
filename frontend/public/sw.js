self.addEventListener('push', (event) => {
  let data = {}
  try {
    data = event.data?.json() || {}
  } catch {}
  event.waitUntil(
    self.registration.showNotification(data.title || 'PaperPulse 新通知', {
      body: '有新的论文动态',
      data: { url: data.url || '/notifications' },
      icon: '/favicon.svg',
    }),
  )
})
self.addEventListener('notificationclick', (event) => {
  event.notification.close()
  event.waitUntil(clients.openWindow(event.notification.data?.url || '/notifications'))
})
