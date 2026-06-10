-- ===================================================
-- 积分记录表
-- ===================================================

CREATE TABLE IF NOT EXISTS score_log (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键，自增',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type INT NOT NULL DEFAULT 0 COMMENT '积分类型：0-收入，1-支出',
    score INT NOT NULL COMMENT '积分值（正为加，负为减）',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注说明',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';
