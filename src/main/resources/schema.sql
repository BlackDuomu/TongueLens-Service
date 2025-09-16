-- 用户表
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(20) DEFAULT 'USER',
                       status VARCHAR(20) DEFAULT 'ACTIVE',
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_username ON users(username);

-- 舌像图片表
CREATE TABLE tongue_images (
                               id BIGSERIAL PRIMARY KEY,
                               user_id BIGINT,
                               object_url VARCHAR(500) NOT NULL,
                               original_name VARCHAR(255),
                               hash VARCHAR(64),
                               file_size BIGINT,
                               uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_uploaded ON tongue_images(user_id, uploaded_at);

-- 报告表
CREATE TABLE reports (
                         id BIGSERIAL PRIMARY KEY,
                         user_id BIGINT NOT NULL,
                         tongue_image_id BIGINT NOT NULL,
                         body_type VARCHAR(50),
                         confidence DECIMAL(5,4),
                         suggestions_json TEXT,
                         ai_raw_json TEXT,
                         heatmap_url VARCHAR(500),
                         pdf_url VARCHAR(500),
                         status VARCHAR(20) DEFAULT 'GENERATED',
                         model_version VARCHAR(20),
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_created ON reports(user_id, created_at);

-- AI调用日志表
CREATE TABLE ai_call_logs (
                              id BIGSERIAL PRIMARY KEY,
                              request_id VARCHAR(64) NOT NULL,
                              image_id BIGINT,
                              duration_ms INTEGER,
                              success BOOLEAN NOT NULL,
                              code VARCHAR(20),
                              error_message VARCHAR(500),
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 用户同意记录表
CREATE TABLE consent_records (
                                 id BIGSERIAL PRIMARY KEY,
                                 user_id BIGINT,
                                 consent_type VARCHAR(50) NOT NULL,
                                 version VARCHAR(20),
                                 accepted BOOLEAN NOT NULL,
                                 ip_address VARCHAR(50),
                                 accepted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';

-- 为需要的表创建更新时间触发器
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_reports_updated_at
    BEFORE UPDATE ON reports
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
