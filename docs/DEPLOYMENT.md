# 健康小助手 - 部署指南

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- Redis (可选)

## 后端部署

### 1. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source backend/src/main/resources/schema.sql
```

### 2. 配置文件

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/health_agent
    username: your_username
    password: your_password
  ai:
    openai:
      api-key: your_openai_api_key
```

### 3. 启动后端

```bash
cd backend
./mvnw clean install
./mvnw spring-boot:run
```

后端将在 http://localhost:8080 启动

## 前端部署

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

前端将在 http://localhost:3000 启动

### 3. 生产构建

```bash
npm run build
```

构建产物在 `dist/` 目录

## API 密钥配置

### OpenAI API

1. 访问 https://platform.openai.com/
2. 创建 API Key
3. 配置到 `application.yml` 中

### 其他 LLM 提供商

Spring AI 支持多种 LLM 提供商：
- Azure OpenAI
- Anthropic Claude
- Google Vertex AI
- 本地模型 (Ollama)

## 测试

### 后端测试

```bash
cd backend
./mvnw test
```

### 前端测试

```bash
cd frontend
npm run test
```

## 常见问题

### 1. 数据库连接失败

检查 MySQL 是否启动，用户名密码是否正确

### 2. API 调用失败

检查 OpenAI API Key 是否配置正确，网络是否可访问

### 3. 前端无法连接后端

检查后端是否启动，端口是否被占用
