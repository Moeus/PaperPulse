# 开发任务与进度

顺序遵循 `dev.md`。已完成代码按模块实现，构建和测试在每阶段后持续复跑。

- [x] Phase 0：检查初始仓库；确定目录、模块依赖、数据模型、API 契约和实施顺序。初始仓库只有 `dev.md`。
- [x] Phase 1：React/Tailwind、Spring Boot 三层模块、MongoDB/Redis、统一响应与异常、JWT、Compose、Nginx。本地前后端及数据库服务已启动。
- [x] Phase 2：arXiv RSS 请求与安全 XML 解析、去重存储、分类、最新/近期热门、搜索、详情和 Redis 缓存。解析和重复数据有单元测试，论文 API 用临时集成记录验证。
- [x] Phase 3：注册登录、刷新令牌、个人资料与密码、点赞、收藏、评论与回复、书架和计数。HTTP 集成流程验证了幂等性。
- [x] Phase 4：OpenAI 兼容 Provider、双语概述、分析、异步任务、Redis 限流与锁、结果缓存、对话历史及 SSE 流式输出。无密钥时的 503 与异常处理已验证。
- [x] Phase 5：订阅的创建/编辑/暂停/删除、分类与关键词匹配、站内通知、已读状态、VAPID Web Push 订阅和发送。定时匹配已在本地生成通知。
- [ ] Phase 6：性能、索引、安全、测试和部署验证。已添加索引、关键单元测试、前端状态测试及 k6 方案；完整容器构建和外部服务验证待完成。

## 验证记录

- `mvn package`：通过；后端 8 个单元测试通过。
- `npm test`：4 个前端测试通过（含英文空状态和书架取消收藏）；`npm run build`：通过。
- 前端导航、主要页面、订阅与通知支持中文和 English 切换，书架提供标题筛选和取消收藏/点赞。
- 本地 Spring Boot + MongoDB + Redis + Vite：健康检查、认证、论文列表/详情、点赞幂等、收藏、评论、订阅、通知、刷新令牌及未配置 AI 时的 503 均通过 HTTP 检查。
- `docker compose config`：通过（需提供 `.env` 中的密码和 JWT 密钥）。

## 外部验证条件

- 当前 Cloud 环境访问 `export.arxiv.org` 时收到网络策略 403，因此未能在此环境验证实时 RSS 导入；代码没有使用模拟论文替代生产数据。
- 未提供 AI API Key 和 VAPID 密钥，无法验证真实模型输出及浏览器推送投递。
- 本环境 Docker 使用 VFS 存储，完整 `docker compose up --build` 两次、精简 Alpine 后的后端单独构建一次，均在基础镜像解包时遇到 `no space left on device`；失败缓存已清理，本地运行链路已独立验证。桌面浏览器运行时不可用，视觉检查仍待进行。

## 后续验收

1. 在允许访问 arXiv 的环境执行 RSS 导入，检查多分类论文和版本去重。
2. 配置测试 AI 服务和 VAPID 密钥，验证生成、SSE 与浏览器推送。
3. 在空间充足的 Docker 主机执行 `docker compose up --build -d`，检查容器健康，再运行 `tests/load/smoke.js`。
4. 补充 MongoDB Repository 和浏览器交互测试，并复核生产索引与速率限制。
