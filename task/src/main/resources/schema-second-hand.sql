-- 二手商品分类表
CREATE TABLE IF NOT EXISTS second_hand_category (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手商品分类表';

-- 二手商品表
CREATE TABLE IF NOT EXISTS second_hand_item (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID',
    user_id BIGINT NOT NULL COMMENT '发布者ID',
    title VARCHAR(200) NOT NULL COMMENT '商品标题',
    content TEXT COMMENT '商品描述',
    price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    category_id INT COMMENT '分类ID',
    images VARCHAR(500) COMMENT '商品图片，逗号分隔',
    status TINYINT DEFAULT 0 COMMENT '状态：0-在售，1-已售出，2-已下架',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    collect_count INT DEFAULT 0 COMMENT '收藏次数',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (category_id) REFERENCES second_hand_category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手商品表';

-- 二手订单表
CREATE TABLE IF NOT EXISTS second_hand_order (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '订单编号',
    buyer_id BIGINT NOT NULL COMMENT '买家ID',
    seller_id BIGINT NOT NULL COMMENT '卖家ID',
    item_id INT NOT NULL COMMENT '商品ID',
    price DECIMAL(10,2) NOT NULL COMMENT '交易价格',
    status TINYINT DEFAULT 0 COMMENT '订单状态：0-待付款，1-已付款待发货，2-已发货待确认，3-交易完成，4-已取消',
    pay_time TIMESTAMP NULL COMMENT '付款时间',
    ship_time TIMESTAMP NULL COMMENT '发货时间',
    finish_time TIMESTAMP NULL COMMENT '完成时间',
    address VARCHAR(500) COMMENT '交易地点/地址',
    remark VARCHAR(500) COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (buyer_id) REFERENCES user(id),
    FOREIGN KEY (seller_id) REFERENCES user(id),
    FOREIGN KEY (item_id) REFERENCES second_hand_item(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手订单表';

-- 二手商品收藏表
CREATE TABLE IF NOT EXISTS second_hand_collect (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    item_id INT NOT NULL COMMENT '商品ID',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (item_id) REFERENCES second_hand_item(id),
    UNIQUE KEY uk_user_item (user_id, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手商品收藏表';

-- 初始化分类数据
INSERT INTO second_hand_category (name, icon, sort_order) VALUES
('书籍教材', '📚', 1),
('电子产品', '📱', 2),
('生活用品', '🏠', 3),
('体育用品', '⚽', 4),
('服饰鞋包', '👔', 5),
('美妆护肤', '💄', 6),
('其他', '📦', 99);