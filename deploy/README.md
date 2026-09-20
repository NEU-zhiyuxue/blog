# 部署

目录：`/opt/tech-blog`

把 `tech-blog-server-1.0.0.jar`、`.env`、`start.sh` 放到该目录。先改 `.env` 里的 `BLOG_ADMIN_PASSWORD`。

```bash
cd /opt/tech-blog
chmod +x start.sh
./start.sh
```

`start.sh` 会读取同目录的 `.env`。文章和上传文件在该目录的 `data`、`uploads`。
