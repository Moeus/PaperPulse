# API 契约 v1

统一前缀 `/api/v1`。成功返回 `{ "code": 200, "message": "success", "data": ..., "timestamp": 0 }`；错误使用对应 HTTP 状态和同形响应。分页采用 Spring Page 结构，含 `content`、`number`、`size`、`totalElements`、`totalPages`、`last`。JWT 放在 `Authorization: Bearer`，刷新令牌使用 HttpOnly Cookie。

| 模块 | 路由 | 用途 |
| --- | --- | --- |
| auth | `POST /auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout` | 注册、登录、续期、退出 |
| user | `GET/PATCH /users/me`, `PUT /users/me/password` | 用户资料与密码 |
| paper | `GET /papers?tab=&category=&q=&page=&size=`, `GET /papers/{id}`, `GET /papers/categories` | Feed、搜索、详情、分类 |
| interaction | `PUT/DELETE /papers/{id}/like`, `PUT/DELETE /papers/{id}/bookmark`, `GET /users/me/library?type=` | 幂等交互与书架 |
| comment | `GET/POST /papers/{id}/comments`, `DELETE /comments/{id}` | 评论与回复，POST 的 `parentId` 可选 |
| ai | `GET/POST /papers/{id}/ai/overview?language=`, `GET/POST /papers/{id}/ai/analysis?language=`, `GET /ai/tasks/{id}`, `POST /papers/{id}/ai/conversations`, `GET /ai/conversations/{id}`, `POST /ai/conversations/{id}/messages/stream` | 生成任务、结果、聊天 SSE |
| subscription | `GET/POST /subscriptions`, `PUT/DELETE /subscriptions/{id}`, `GET /subscriptions/{id}/papers`, `GET /subscriptions/{id}/history`, `GET /subscriptions/recommendations` | 订阅管理、历史与个性化推荐 |
| notification | `GET /notifications`, `GET /notifications/unread-count`, `PUT /notifications/{id}/read`, `PUT /notifications/read-all`, `GET /push-subscriptions/public-key`, `POST/DELETE /push-subscriptions` | 站内和浏览器推送 |

公开读取论文接口及注册登录；其他写入接口必须认证。POST 请求校验字段长度和格式；无权限时返回 401/403，不存在返回 404，冲突返回 409。AI 生成端点返回任务 ID 和状态，客户端轮询结果；流式聊天使用 `text/event-stream`，事件包含 `delta`、`done`、`error`。AI 请求在未配置密钥时返回 503。`source: ABSTRACT` 表示分析依据只有摘要。
