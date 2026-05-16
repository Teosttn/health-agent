-- 健康助手数据库初始化脚本

CREATE DATABASE IF NOT EXISTS health_agent DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE health_agent;

-- 用户表
CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) COMMENT='用户表';

-- 健康档案表
CREATE TABLE health_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT COMMENT '性别 0-女 1-男',
    age INT COMMENT '年龄',
    height DECIMAL(5,2) COMMENT '身高(cm)',
    blood_type VARCHAR(10) COMMENT '血型',
    medical_history TEXT COMMENT '既往病史',
    family_history TEXT COMMENT '家族病史',
    allergies TEXT COMMENT '过敏史',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='健康档案表';

-- 体征数据表
CREATE TABLE vital_signs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_date DATE NOT NULL COMMENT '记录日期',
    heart_rate INT COMMENT '心率(次/分)',
    systolic_pressure INT COMMENT '收缩压(mmHg)',
    diastolic_pressure INT COMMENT '舒张压(mmHg)',
    blood_sugar DECIMAL(5,2) COMMENT '血糖(mmol/L)',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    sleep_hours DECIMAL(3,1) COMMENT '睡眠时长(小时)',
    temperature DECIMAL(4,2) COMMENT '体温(℃)',
    notes TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='体征数据表';

-- 异常记录表
CREATE TABLE abnormal_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    vital_sign_id BIGINT COMMENT '关联体征ID',
    abnormal_type VARCHAR(50) NOT NULL COMMENT '异常类型',
    abnormal_value VARCHAR(100) COMMENT '异常值',
    severity TINYINT COMMENT '严重程度 1-轻微 2-中等 3-严重',
    agent_analysis TEXT COMMENT 'Agent分析结果',
    suggestion TEXT COMMENT '建议',
    is_resolved TINYINT DEFAULT 0 COMMENT '是否已解决',
    record_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='异常记录表';

-- 健康知识库表
CREATE TABLE knowledge_base (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    disease_name VARCHAR(100) NOT NULL COMMENT '疾病名称',
    category VARCHAR(50) COMMENT '分类',
    symptoms TEXT COMMENT '症状',
    causes TEXT COMMENT '病因',
    treatment TEXT COMMENT '治疗方法',
    prevention TEXT COMMENT '预防措施',
    diet_advice TEXT COMMENT '饮食建议',
    related_diseases VARCHAR(500) COMMENT '相关疾病(逗号分隔)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_disease_name (disease_name),
    INDEX idx_category (category)
) COMMENT='健康知识库表';

-- 咨询记录表
CREATE TABLE consultation_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    question TEXT NOT NULL COMMENT '用户问题',
    answer TEXT COMMENT 'Agent回答',
    related_knowledge_ids VARCHAR(200) COMMENT '关联知识库ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) COMMENT='咨询记录表';
