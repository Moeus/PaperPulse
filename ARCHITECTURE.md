# PaperPulse 架构设计

## 范围与目录

这是一个模块化单体：`backend/` 为 Java 21 / Spring Boot 3 API，`frontend/` 为 React / TypeScript 客户端，根目录的 Compose 负责本地部署。论文是核心实体。作者是论文元数据，不建立作者主页。

后端按 `modules/{auth,user,paper,feed,interaction,comment,ai,subscription,notification}/{controller,service,repository,model,dto}` 划分。Controller 只校验输入和包装响应；Service 管理业务、事务边界和跨模块调用；Repository 只访问 MongoDB。`common/` 放统一响应与异常，`security/` 放 JWT 过滤器和授权，`config/` 放基础设施配置。跨模块只调用 Service 公共方法，依赖方向为 `feed → paper → 无`、`interaction/comment/ai/subscription → paper`、`notification → subscription/user`，以避免循环依赖。

前端按 `pages/`、`components/`、`api/`、`hooks/`、`types/` 分层。TanStack Query 管理服务端状态；登录状态由 Zustand 管理。所有 API 使用 `/api/v1`，错误和加载状态在页面显式处理。

## 数据流

定时任务获取 arXiv RSS，解析标准化 arXiv ID，经 paper Service 批量 upsert 到 MongoDB。Redis `SET NX` 加到期时间防止多实例同时采集。论文查询优先 MongoDB 索引；短 TTL 缓存热门列表及详情，写入时失效。用户交互以 MongoDB 唯一索引保证幂等。AI 请求存入任务集合，由有界执行器异步处理，结果按论文、语言和类型缓存。AI 仅在已获得全文时使用全文，否则明确标注依据为摘要。

## 安全与配置

密码使用 BCrypt；访问令牌短期有效，刷新令牌保存在 HttpOnly Cookie，数据库只保存刷新令牌摘要。用户资源按 JWT 主体鉴权。输入使用 Bean Validation，React 默认转义用户文本；Markdown 不允许原始 HTML。AI 密钥、JWT 密钥、数据库密码及 VAPID 密钥均由环境变量注入。登录和 AI 端点按用户或 IP 在 Redis 限流。

## 扩展与运行

单机 Compose 负责开发与演示。生产环境可在负载均衡后运行多个无状态后端实例，MongoDB 使用 Replica Set，Redis 使用高可用方案；定时任务通过 Redis 锁协调。健康检查使用 Actuator。外部 arXiv 和 AI 服务设置连接及读取超时、有限重试。日志记录任务标识和错误原因，不记录密钥与论文聊天隐私。

## 阶段验收

参见 [开发清单](DEVELOPMENT.md)。每阶段完成后执行构建、针对性测试和回归，再更新进度。任何未配置 AI 密钥的环境只显示服务不可用，不伪造生成内容。
