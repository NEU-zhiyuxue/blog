# 志于学 / tech-blog

语雀风格的个人知识库博客：游客浏览 + 作者后台，医疗蓝白配色。

[English](./README.en.md) | 中文

## 功能

- 游客：首页、知识库目录、文章阅读（侧栏 + 大纲）、搜索、评论、代码块复制
- 作者：知识库 / 文档 / 分组、TipTap 富文本、草稿与发布、评论审核、回收站
- 媒体：图片、视频、本地文件、公式（KaTeX）、行内代码、多级列表
- 知识库：公开 / 私有分区、拖动排序（与游客页顺序一致）
- 移动端：侧栏抽屉适配
- 部署：单 JAR + 可选 Nginx 反代；本地 H2，生产可切 MySQL

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3.3、WebFlux、R2DBC、JWT、Caffeine |
| 前端 | Vue 3、Vite、TipTap、KaTeX、lowlight |
| 数据 | H2（默认）/ MySQL（可选） |

## 目录结构

```
opensource/
├── server/          # Spring Boot 后端
├── web/             # Vue 前端
├── deploy/          # 部署脚本与环境变量示例
├── LICENSE          # MIT
├── README.md
└── README.en.md
```

## 快速开始

### 环境

- JDK 21
- Maven 3.9+
- Node.js 18+

### 前端

```bash
cd web
npm install
npm run build
```

把 `web/dist` 复制到 `server/src/main/resources/static`。

### 后端

```bash
cd server
mvn -DskipTests package
java -jar target/tech-blog-server-1.0.0.jar
```

浏览器打开：`http://127.0.0.1:8090/`

默认账号：`admin` / `admin123`（可用环境变量覆盖）

### 前端热更新（可选）

```bash
cd web
npm run dev
```

Vite 默认：`http://127.0.0.1:5178/`（代理 `/api`、`/uploads` 到 8090）

## 配置

复制 `deploy/.env.example` 为运行目录下的 `.env`。常用项：

| 变量 | 说明 | 默认 |
| --- | --- | --- |
| `SERVER_PORT` | 端口 | `8090` |
| `SERVER_ADDRESS` | 监听地址 | `0.0.0.0` |
| `BLOG_ADMIN_USER` | 管理员用户名 | `admin` |
| `BLOG_ADMIN_PASSWORD` | 管理员密码 | `admin123` |
| `BLOG_JWT_SECRET` | JWT 密钥（请改成足够长的随机串） | — |
| `BLOG_CORS_ORIGINS` | CORS 白名单，逗号分隔 | 本地 Vite 地址 |
| `BLOG_UPLOAD_DIR` | 上传目录 | `./uploads` |

生产示例见 `deploy/.env.example`。启动脚本：`deploy/start.sh`（读取同目录 `.env`）。

## URL

- 游客首页：`/`
- 知识库：`/{kbSlug}`
- 文章：`/{kbSlug}/{docSlug}`
- 后台：`/admin`

`kbSlug` / `docSlug` 为服务端生成的随机短 ID。

## 打包部署

Windows：

```powershell
powershell -File deploy\pack.ps1
```

产物在 `deploy/dist/`。Linux 服务器建议目录 `/opt/tech-blog`，放入 JAR、`.env`、`start.sh` 后执行：

```bash
bash start.sh
```

Nginx 将站点反代到本机端口即可（不要用 HTTPS 直接访问应用端口）。

## 许可

[MIT](./LICENSE)
