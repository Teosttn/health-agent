-- 运动字典表
CREATE TABLE IF NOT EXISTS exercise_dict (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '运动名称',
    icon VARCHAR(50) COMMENT '图标标识',
    met DECIMAL(4,2) DEFAULT 4.0 COMMENT 'MET值，用于卡路里估算',
    sort_order INT DEFAULT 0 COMMENT '排序',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用 1-是 0-否',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动字典';

INSERT INTO exercise_dict (name, icon, met, sort_order) VALUES
('跑步',   'running',  8.0,  1),
('快走',   'walking',  3.5,  2),
('游泳',   'swimming', 6.0,  3),
('骑行',   'cycling',  6.8,  4),
('力量训练','strength', 5.0,  5),
('瑜伽',   'yoga',     2.5,  6),
('球类运动','ball',     6.0,  7),
('跳绳',   'rope',     10.0, 8),
('其他',   'other',    4.0,  9);

-- 基础体征表
CREATE TABLE IF NOT EXISTS vital_signs_basic (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_date DATE NOT NULL COMMENT '记录日期',
    heart_rate INT COMMENT '心率(bpm)',
    systolic_pressure INT COMMENT '收缩压(mmHg)',
    diastolic_pressure INT COMMENT '舒张压(mmHg)',
    blood_sugar DECIMAL(5,2) COMMENT '血糖(mmol/L)',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    temperature DECIMAL(4,2) COMMENT '体温(℃)',
    notes TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='基础体征记录';

-- 睡眠记录表
CREATE TABLE IF NOT EXISTS vital_signs_sleep (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_date DATE NOT NULL COMMENT '记录日期',
    sleep_hours DECIMAL(3,1) COMMENT '睡眠时长(h)',
    sleep_quality TINYINT COMMENT '睡眠质量 1-5',
    wake_count INT COMMENT '夜醒次数',
    notes TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='睡眠记录';

-- 饮食记录表
CREATE TABLE IF NOT EXISTS vital_signs_diet (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_date DATE NOT NULL COMMENT '记录日期',
    calories INT COMMENT '总热量(kcal)',
    water_intake DECIMAL(4,2) COMMENT '饮水量(L)',
    meal_count INT COMMENT '进餐次数',
    protein DECIMAL(6,2) COMMENT '蛋白质(g)',
    carbs DECIMAL(6,2) COMMENT '碳水化合物(g)',
    fat DECIMAL(6,2) COMMENT '脂肪(g)',
    notes TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='饮食记录';

-- 运动记录表
CREATE TABLE IF NOT EXISTS vital_signs_exercise (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    record_date DATE NOT NULL COMMENT '记录日期',
    exercise_dict_id BIGINT COMMENT '关联运动字典ID',
    exercise_name VARCHAR(50) COMMENT '运动名称(冗余，防止字典删除后丢失)',
    duration INT COMMENT '运动时长(分钟)',
    intensity VARCHAR(20) COMMENT '运动强度: 低强度/中等/高强度',
    calories_burned INT COMMENT '消耗热量(kcal)',
    notes TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (exercise_dict_id) REFERENCES exercise_dict(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动记录';
