# API 文档

## 基础信息

- 基础URL: `http://localhost:8080/api`
- 数据格式: JSON

## 健康档案 API

### 获取健康档案

```
GET /health-profile/{userId}
```

响应示例：
```json
{
  "id": 1,
  "userId": 1,
  "name": "张三",
  "gender": 1,
  "age": 30,
  "height": 175.5,
  "bloodType": "A",
  "medicalHistory": "无",
  "familyHistory": "父亲有高血压",
  "allergies": "青霉素过敏"
}
```

### 保存健康档案

```
POST /health-profile
```

请求体：
```json
{
  "userId": 1,
  "name": "张三",
  "gender": 1,
  "age": 30,
  ...
}
```

## 体征数据 API

### 获取体征数据

```
GET /vital-signs/user/{userId}?startDate=2024-01-01&endDate=2024-12-31
```

### 添加体征数据

```
POST /vital-signs
```

请求体：
```json
{
  "userId": 1,
  "recordDate": "2024-03-12",
  "heartRate": 75,
  "systolicPressure": 120,
  "diastolicPressure": 80,
  "bloodSugar": 5.5,
  "weight": 70.5,
  "sleepHours": 7.5,
  "temperature": 36.5
}
```

## 知识库 API

### 搜索知识

```
GET /knowledge/search?keyword=高血压
```

### 获取知识详情

```
GET /knowledge/{id}
```

## Agent API

### 分析健康档案

```
POST /agent/analyze-profile
```

请求体：健康档案对象

响应：
```json
{
  "analysis": "根据您的家族病史，您有高血压的遗传风险..."
}
```

### 检测体征异常

```
POST /agent/detect-abnormal
```

请求体：体征数据对象

响应：
```json
{
  "analysis": "您的血压偏高，建议..."
}
```

### 健康咨询

```
POST /agent/query-knowledge
```

请求体：
```json
{
  "query": "高血压应该注意什么？"
}
```

响应：
```json
{
  "query": "高血压应该注意什么？",
  "answer": "高血压患者应注意..."
}
```

### 获取健康建议

```
POST /agent/health-advice
```

请求体：
```json
{
  "vitalSigns": {
    "heartRate": 75,
    "systolicPressure": 120,
    ...
  }
}
```

响应：
```json
{
  "advice": "根据您的体征数据，建议..."
}
```
