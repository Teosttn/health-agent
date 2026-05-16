# 健康小助手 (Health Agent Assistant)

基于开源框架和 Agent 技术的智能健康管理系统

## 项目简介

本项目是一个智能健康管理助手，集成了健康档案管理、体征监测、AI健康指导和知识库查询功能。

## 核心功能

- **健康档案管理**: 个人信息、既往病史、遗传病风险分析
- **体征管理**: 心率、血压、血糖、体重、睡眠等数据记录和可视化
- **健康指导**: 基于 AI Agent 的个性化健康建议和异常预警
- **健康知识库**: 疾病信息查询、自然语言搜索
- **智能对话**: 支持上下文的健康咨询对话
- **配置管理**: 后台 API Key 配置管理

## 技术栈

### 后端
- Spring Boot 3.x
- MySQL 8.0
- MyBatis Plus
- Redis

### 前端
- Vue 3
- Element Plus
- ECharts (数据可视化)
- Axios

### AI Agent
- LangChain
- OpenAI API / 其他 LLM
- 对话记忆管理
- 多 Agent 协作

## 项目结构

```
health-agent/
├── backend/          # Spring Boot 后端
├── frontend/         # Vue 3 前端
├── agent-service/    # Python Agent 服务
└── docs/            # 文档
```

## 快速开始

### 后端启动
```bash
cd backend
./mvnw spring-boot:run
```

### 前端启动
```bash
cd frontend
npm install
npm run dev
```

### Agent 服务启动
```bash
cd agent-service
pip install -r requirements.txt
python main.py
```

## 新增功能

### 1. API Key 配置管理
- 后端提供 `/api/admin/config` 接口管理系统配置
- 支持动态更新 OpenAI API Key 和模型配置
- Agent 服务支持运行时配置更新

### 2. 智能对话功能
- 新增 ChatAgent 支持上下文对话
- 对话历史记录和会话管理
- 支持多会话并发

### 3. 代码优化
- 更新 LangChain 导入为最新版本
- 添加完善的错误处理和日志记录
- 所有 Agent 支持动态配置 API Key 和模型

## API 接口

### Agent 服务接口

- `GET /health` - 健康检查
- `GET /api/config` - 获取配置
- `POST /api/config` - 更新配置
- `POST /api/agent/analyze-profile` - 分析健康档案
- `POST /api/agent/detect-abnormal` - 检测体征异常
- `POST /api/agent/query-knowledge` - 查询健康知识
- `POST /api/agent/health-advice` - 提供健康建议
- `POST /api/agent/chat` - 智能对话
- `GET /api/agent/chat/history/<session_id>` - 获取对话历史
- `DELETE /api/agent/chat/clear/<session_id>` - 清除对话历史

### 后端配置接口

- `GET /api/admin/config` - 获取所有配置
- `GET /api/admin/config/{key}` - 获取指定配置
- `POST /api/admin/config` - 保存或更新配置
- `DELETE /api/admin/config/{key}` - 删除配置

## 开发进度

- [x] 项目结构搭建
- [x] 数据库设计
- [x] 后端 API 实现
- [x] Agent 功能集成
- [x] API Key 配置管理
- [x] 智能对话功能
- [x] 代码优化和错误处理
- [ ] 前端界面开发
- [ ] 完整测试和部署
