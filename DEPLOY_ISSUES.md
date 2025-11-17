# 部署前检查清单和问题修复

## ✅ 已修复的问题

### 1. application.properties 重复配置
- **问题**：`spring.application.name` 重复定义
- **修复**：已删除重复行

### 2. 文件上传路径配置不一致
- **问题**：`FileController` 使用 `app.upload.dir`，但配置文件中是 `file.upload-dir`
- **修复**：统一使用 `app.upload.dir`

### 3. Railway 数据库连接字符串格式
- **问题**：Railway 提供的是 `mysql://user:pass@host:port/dbname` 格式，不是标准 JDBC URL
- **修复**：创建了 `DatabaseConfig.java` 自动解析 Railway 格式的连接字符串

### 4. 服务器端口配置
- **问题**：Railway/Render 通过 `PORT` 环境变量指定端口
- **修复**：在 `application-prod.properties` 中添加 `server.port=${PORT:8080}`

---

## ⚠️ 需要注意的问题

### 1. 数据库连接字符串格式

**Railway 提供两种方式：**

#### 方式 A：使用 MYSQL_URL（推荐）
Railway 会自动提供以下环境变量：
- `MYSQL_URL=mysql://user:password@host:port/database`
- `MYSQLUSER=username`
- `MYSQLPASSWORD=password`
- `MYSQLHOST=host`
- `MYSQLPORT=port`
- `MYSQLDATABASE=database`

我们的 `DatabaseConfig.java` 会自动解析 `MYSQL_URL`。

#### 方式 B：手动构建 JDBC URL
如果 `MYSQL_URL` 不可用，可以在 Railway 环境变量中手动设置：
```
DATABASE_URL=jdbc:mysql://host:port/database?useSSL=true&serverTimezone=UTC
DB_USERNAME=username
DB_PASSWORD=password
```

### 2. 文件上传路径

**问题**：Railway/Render 的文件系统是临时的，重启后文件会丢失。

**解决方案：**
- **方案 A（推荐）**：使用云存储（如 AWS S3、阿里云 OSS、腾讯云 COS）
- **方案 B（临时）**：使用 `/tmp/uploads`（重启会丢失，但可以测试）
- **方案 C**：使用数据库存储小文件（Base64 编码）

### 3. 环境变量配置检查

部署前确保在 Railway 设置了以下环境变量：

```
SPRING_PROFILES_ACTIVE=prod
JWT_SECRET=你的32位随机密钥（必须修改！）
CORS_ORIGINS=https://你的前端地址.vercel.app
PORT=8080（Railway 会自动设置，无需手动配置）
```

### 4. 数据库初始化

**重要**：Railway 创建数据库后，需要手动执行建表脚本：
1. 在 Railway 项目页面，点击数据库服务
2. 打开 "Query" 标签
3. 复制 `blog-backend/db/schema.sql` 的内容并执行

### 5. 前端环境变量

在 Vercel 项目设置中添加：
```
VITE_API_BASE_URL=https://你的后端地址.railway.app
```

**注意**：不要带尾随斜杠 `/`

---

## 🔍 部署后检查

### 1. 后端健康检查
访问：`https://你的后端地址.railway.app/api/posts/latest?page=0&size=1`

应该返回 JSON 数据，而不是错误。

### 2. 前端连接测试
1. 打开浏览器开发者工具（F12）
2. 访问前端地址
3. 查看 Network 标签，确认 API 请求是否成功
4. 检查是否有 CORS 错误

### 3. 常见错误排查

#### 错误：数据库连接失败
- 检查 `MYSQL_URL` 或 `DATABASE_URL` 是否正确
- 检查数据库是否已创建并执行了建表脚本
- 查看 Railway 日志

#### 错误：CORS 错误
- 确认 `CORS_ORIGINS` 环境变量包含前端地址（完整 URL，包括 `https://`）
- 确认前端地址没有尾随斜杠
- 重启后端服务

#### 错误：JWT 验证失败
- 确认 `JWT_SECRET` 已设置且足够长（至少32位）
- 确认前后端使用相同的密钥

#### 错误：文件上传失败
- 检查 `UPLOAD_DIR` 环境变量（如果设置了）
- 确认目录有写入权限
- 考虑使用云存储服务

---

## 📝 部署步骤总结

1. ✅ 推送代码到 GitHub
2. ✅ 在 Railway 创建项目并连接数据库
3. ✅ 配置环境变量（JWT_SECRET、CORS_ORIGINS）
4. ✅ 执行数据库建表脚本
5. ✅ 在 Vercel 部署前端
6. ✅ 配置前端环境变量（VITE_API_BASE_URL）
7. ✅ 更新后端 CORS_ORIGINS 为实际前端地址
8. ✅ 测试功能

---

## 🚀 优化建议

1. **使用云存储**：文件上传改用 S3/OSS/COS
2. **添加健康检查**：创建 `/health` 端点
3. **配置日志**：使用 Logback 或 Log4j2
4. **监控告警**：集成 Sentry 或类似服务
5. **CDN 加速**：前端静态资源使用 CDN

