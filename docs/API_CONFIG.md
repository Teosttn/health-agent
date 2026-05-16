# API 配置说明

## 概述

健康小助手现在支持多种 AI 服务提供商，包括：
- OpenAI 官方
- Claude (Anthropic)
- 自定义中转站（支持兼容 OpenAI 格式的各种中转服务）

## 配置方式

### 1. 通过后台管理界面配置（推荐）

1. 登录系统后，进入"管理后台"
2. 点击左侧菜单的"系统配置"
3. 选择服务提供商类型
4. 填写相应的配置信息
5. 点击"保存配置"

### 2. 通过环境变量配置

编辑 `agent-service/.env` 文件：

```bash
# API Key
OPENAI_API_KEY=your-api-key-here

# API Base URL
API_BASE_URL=https://api.openai.com/v1

# 模型名称
MODEL=gpt-3.5-turbo

# 服务提供商
PROVIDER=openai
```

## 不同服务提供商的配置

### OpenAI 官方

```
服务提供商: OpenAI 官方
API Base URL: https://api.openai.com/v1
API Key: sk-...
模型: gpt-3.5-turbo / gpt-4 / gpt-4o
```

**获取 API Key:**
1. 访问 https://platform.openai.com/
2. 注册/登录账号
3. 进入 API Keys 页面创建新的 API Key

### Claude (Anthropic)

```
服务提供商: Claude (Anthropic)
API Base URL: https://api.anthropic.com/v1
API Key: sk-ant-...
模型: claude-3-5-sonnet-20241022 / claude-3-opus-20240229
```

**获取 API Key:**
1. 访问 https://console.anthropic.com/
2. 注册/登录账号
3. 进入 API Keys 页面创建新的 API Key

**注意:** 使用 Claude 时，需要确保 LangChain 支持 Anthropic API。

### 自定义中转站

```
服务提供商: 自定义中转站
API Base URL: 中转站提供的地址（如 https://api.example.com/v1）
API Key: 中转站提供的 API Key
模型: 根据中转站支持的模型填写
```

**常见中转站示例:**

1. **使用 OpenAI 兼容的中转站**
   - API Base URL: `https://your-proxy.com/v1`
   - 模型: `gpt-3.5-turbo` 或中转站支持的其他模型

2. **使用 Claude 中转站**
   - API Base URL: 中转站提供的地址
   - 模型: `claude-3-5-sonnet-20241022` 或其他 Claude 模型

## 测试配置

配置完成后，点击"测试连接"按钮验证配置是否正确：
- ✅ 连接成功：显示当前使用的模型
- ❌ 连接失败：检查 API Key 和 Base URL 是否正确

## 配置存储

- **后端数据库**: 配置保存在 MySQL 的 `system_config` 表中
- **Agent 服务**: 配置同步到 Agent 服务的内存中，重启后需要重新配置

## 常见问题

### 1. 配置保存后不生效？
- 确保 Agent 服务正在运行
- 检查浏览器控制台是否有错误信息
- 尝试重启 Agent 服务

### 2. 测试连接失败？
- 检查 API Key 是否正确
- 检查 API Base URL 是否可访问
- 检查网络连接是否正常
- 如果使用中转站，确认中转站服务是否正常

### 3. 如何切换不同的 AI 服务？
- 在系统配置页面选择不同的服务提供商
- 填写对应的 API Key 和 Base URL
- 保存配置即可切换

### 4. 支持哪些模型？
- **OpenAI**: gpt-3.5-turbo, gpt-4, gpt-4-turbo-preview, gpt-4o
- **Claude**: claude-3-5-sonnet-20241022, claude-3-opus-20240229, claude-3-sonnet-20240229, claude-3-haiku-20240307
- **自定义**: 根据中转站支持的模型填写

## 安全建议

1. **不要泄露 API Key**: API Key 具有敏感性，请妥善保管
2. **定期更换**: 建议定期更换 API Key
3. **权限控制**: 只有管理员可以访问系统配置页面
4. **HTTPS**: 生产环境建议使用 HTTPS 加密传输

## 技术实现

配置更新流程：
1. 前端提交配置到 Spring Boot 后端
2. 后端保存配置到 MySQL 数据库
3. 前端同时调用 Agent 服务的配置接口
4. Agent 服务更新内存配置并重新初始化所有 Agent

配置项说明：
- `api_provider`: 服务提供商类型
- `api_key`: API 密钥
- `api_base_url`: API 服务端点
- `api_model`: 使用的模型名称
- `agent_service_url`: Agent 服务地址
