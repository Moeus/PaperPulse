# PaperPulse

PaperPulse 是以 arXiv RSS 为数据源的论文发现与阅读平台，包含论文 Feed 与详情、账户、收藏讨论、AI 解读与问答、研究订阅和通知。项目蓝图见 [dev.md](dev.md)，验证进度见 [DEVELOPMENT.md](DEVELOPMENT.md)。

页面右上角可切换中文和 English，选择会保存在浏览器中。书架支持按论文标题筛选。

## 技术栈与目录

- `frontend/`：React 19、TypeScript、Vite、Tailwind CSS、TanStack Query。
- `backend/`：Java 21、Spring Boot 3、MongoDB、Redis、Spring Security、JWT。
- `docker-compose.yml`：Nginx 前端、API、MongoDB、Redis。
- [ARCHITECTURE.md](ARCHITECTURE.md)、[DATABASE.md](DATABASE.md)、[API.md](API.md)：架构、数据和接口契约。

## 启动

安装 Docker Compose，复制 `.env.example` 为 `.env`，修改 MongoDB 密码与 JWT 密钥。执行 `docker compose up --build -d`，访问 `http://localhost:3000`。停止服务：`docker compose down`。数据库数据保存在 Compose Volume 中。首次 RSS 定时采集约在后端启动 15 秒后开始；服务需要能够访问 `export.arxiv.org`。API 文档位于 `/swagger-ui/index.html`，健康检查位于 `/actuator/health`。无数据时页面会显示空状态，不会注入假论文。

也可分别在 `backend/` 执行 `mvn test spring-boot:run`，在 `frontend/` 执行 `npm ci && npm run dev`。本地运行需先启动 MongoDB 和 Redis。前端开发服务器将 `/api` 代理到 `localhost:8080`。

## 配置

`MONGODB_URI`、`REDIS_HOST`、`REDIS_PORT`、`JWT_SECRET`、`ARXIV_CATEGORIES`、`FEED_ENABLED` 控制基础服务。设置 `AI_BASE_URL`、`AI_API_KEY`、`AI_MODEL` 后才能使用真实模型；未配置 AI Key 时生成接口返回 503。生成只依据摘要，页面明确标注来源。浏览器推送需要配置 `VAPID_PUBLIC_KEY`、`VAPID_PRIVATE_KEY`、`VAPID_SUBJECT`（可用 `npx web-push generate-vapid-keys` 生成密钥），并在通知页面由用户授权。请勿提交 `.env` 或真实密钥。

## 验证

在 `backend/` 运行 `mvn test`；在 `frontend/` 运行 `npm ci && npm test && npm run build`；在根目录运行 `docker compose config` 检查配置。可以访问 `/api/v1/papers` 确认真实采集结果。安装 k6 后，可用 `BASE_URL=http://localhost:3000 PAPER_ID=<论文 ID> k6 run tests/load/smoke.js` 测试 Feed 和详情在 10 个并发用户下的延迟。
