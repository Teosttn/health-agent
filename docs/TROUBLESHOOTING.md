# 配置保存失败排查指南

## 问题排查步骤

### 1. 检查浏览器控制台
打开浏览器开发者工具（F12），查看：
- Console 标签页：是否有 JavaScript 错误
- Network 标签页：查看 `/api/admin/config` 请求的详细信息
  - 请求状态码
  - 请求 payload
  - 响应内容

### 2. 检查后端服务
```bash
# 查看后端日志
tail -f /tmp/backend.log

# 测试配置接口
curl -X POST http://localhost:8080/api/admin/config \
  -H "Content-Type: application/json" \
  -d '{"key":"test","value":"test","description":"test"}'
```

### 3. 检查数据库
```bash
# 连接数据库
mysql -u health -phealth123 health_agent

# 查看表结构
DESCRIBE system_config;

# 查看数据
SELECT * FROM system_config;
```

## 常见问题

### 问题1: CORS 跨域错误
**症状**: 浏览器控制台显示 CORS 错误
**解决**: 后端已配置 `@CrossOrigin`，应该不会有此问题

### 问题2: 网络请求失败
**症状**: Network 标签显示请求失败或超时
**解决**: 
- 检查后端服务是否运行: `curl http://localhost:8080/api/admin/config`
- 检查防火墙设置

### 问题3: 数据库连接失败
**症状**: 后端日志显示数据库连接错误
**解决**:
- 检查 MySQL 是否运行: `systemctl status mysql`
- 检查数据库配置: `backend/src/main/resources/application.yml`

### 问题4: 前端请求格式错误
**症状**: 后端返回 400 错误
**解决**: 检查前端发送的数据格式是否正确

## 临时解决方案

如果前端保存失败，可以直接通过命令行配置：

```bash
# 方法1: 直接插入数据库
mysql -u health -phealth123 health_agent -e "
INSERT INTO system_config (config_key, config_value, description) 
VALUES ('api_key', 'your-api-key', 'API Key'),
       ('api_base_url', 'https://api.openai.com/v1', 'API Base URL'),
       ('api_model', 'gpt-3.5-turbo', 'AI Model')
ON DUPLICATE KEY UPDATE 
  config_value = VALUES(config_value),
  update_time = CURRENT_TIMESTAMP;
"

# 方法2: 通过 curl 直接调用后端接口
curl -X POST http://localhost:8080/api/admin/config \
  -H "Content-Type: application/json" \
  -d '{"key":"api_key","value":"your-api-key","description":"API Key"}'

curl -X POST http://localhost:8080/api/admin/config \
  -H "Content-Type: application/json" \
  -d '{"key":"api_base_url","value":"https://api.openai.com/v1","description":"API Base URL"}'

curl -X POST http://localhost:8080/api/admin/config \
  -H "Content-Type: application/json" \
  -d '{"key":"api_model","value":"gpt-3.5-turbo","description":"AI Model"}'

# 方法3: 更新 Agent 服务配置
curl -X POST http://localhost:5000/api/config \
  -H "Content-Type: application/json" \
  -d '{
    "api_key": "your-api-key",
    "api_base_url": "https://api.openai.com/v1",
    "model": "gpt-3.5-turbo"
  }'
```

## 验证配置

```bash
# 查看数据库中的配置
mysql -u health -phealth123 health_agent -e "SELECT * FROM system_config;"

# 查看 Agent 服务配置
curl http://localhost:5000/api/config

# 测试 Agent 服务
curl http://localhost:5000/health
```
