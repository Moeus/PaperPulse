# MongoDB 数据模型

所有主键使用 MongoDB ObjectId；`userId`、`paperId` 等外键以相同字符串形式存储。时间使用 UTC `Instant`。高频关系独立存储，列表按时间或排序键分页。

| 集合 | 核心字段 | 索引 |
| --- | --- | --- |
| `users` | email, passwordHash, displayName, createdAt | email 唯一 |
| `papers` | arxivId, title, authors[], abstract, categories[], publishedAt, updatedAt, arxivUrl, pdfUrl, likeCount, commentCount | arxivId 唯一；publishedAt、categories、likeCount；标题及摘要文本索引 |
| `paper_likes` | userId, paperId, createdAt | userId+paperId 唯一；paperId |
| `paper_bookmarks` | userId, paperId, createdAt | userId+paperId 唯一 |
| `comments` | paperId, userId, parentId, content, createdAt | paperId+createdAt；userId |
| `subscriptions` | userId, name, categories[], keywords[], frequency, enabled, createdAt | userId+enabled |
| `notifications` | eventId, userId, type, title, paperId, readAt, createdAt | eventId 唯一；userId+createdAt；userId+readAt |
| `ai_overviews` | paperId, language, status, source, content, updatedAt | paperId+language 唯一 |
| `ai_analyses` | paperId, language, status, source, sections, updatedAt | paperId+language 唯一 |
| `ai_conversations` | userId, paperId, createdAt, updatedAt | userId+paperId+updatedAt |
| `ai_tasks` | paperId, userId, type, status, error, createdAt | status+createdAt；userId+createdAt |
| `web_push_subscriptions` | userId, endpoint, p256dh, auth, createdAt | endpoint 唯一；userId |

对话消息单独存入 `ai_messages`，以防单一文档无限增长。通知匹配记录应以用户、订阅、论文为唯一键避免重复发送。索引以实际查询为准逐阶段建立并在 Phase 6 复核。
