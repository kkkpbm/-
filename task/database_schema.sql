-- ===================================================
-- 校园任务悬赏平台 - 完整数据库结构
-- 根据项目实体类生成
-- ===================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ===================================================
-- 1. 用户模块
-- ===================================================

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名，唯一，用于登录',
  `password` VARCHAR(100) NOT NULL COMMENT '密码，加密存储',
  `nickname` VARCHAR(100) DEFAULT NULL COMMENT '用户昵称',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '用户头像',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '用户手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `role` INT(11) DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
  `score` INT(11) DEFAULT 0 COMMENT '用户积分',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ===================================================
-- 2. 任务模块
-- ===================================================

-- 服务模块表
DROP TABLE IF EXISTS `service_module`;
CREATE TABLE `service_module` (
  `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '服务ID',
  `title` VARCHAR(50) NOT NULL COMMENT '服务名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '服务描述',
  `icon` VARCHAR(20) DEFAULT NULL COMMENT '图标/表情',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校园服务模块表';

-- 任务表
DROP TABLE IF EXISTS `task`;
CREATE TABLE `task` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '任务唯一标识',
  `user_id` BIGINT(20) NOT NULL COMMENT '发布人ID，关联user表',
  `title` VARCHAR(100) NOT NULL COMMENT '任务标题',
  `content` TEXT COMMENT '任务详情描述',
  `money` INT(11) DEFAULT 0 COMMENT '悬赏积分',
  `status` INT(11) DEFAULT 0 COMMENT '任务状态：0-待接单，1-已接单，2-待验收，3-已完成，4-已取消',
  `audit_status` TINYINT(4) DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过，2-驳回',
  `end_time` DATETIME DEFAULT NULL COMMENT '任务截止时间',
  `server_module` INT(11) DEFAULT NULL COMMENT '任务类型ID，关联service_module.id',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- 任务接单表
DROP TABLE IF EXISTS `task_accept`;
CREATE TABLE `task_accept` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '接单ID',
  `task_id` BIGINT(20) NOT NULL COMMENT '任务ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '接单用户ID',
  `status` INT(11) DEFAULT 0 COMMENT '状态',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `complete_img` VARCHAR(500) DEFAULT NULL COMMENT '完成截图',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务接单表';

-- 评价表
DROP TABLE IF EXISTS `evaluate`;
CREATE TABLE `evaluate` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评价唯一标识',
  `task_id` BIGINT(20) NOT NULL COMMENT '任务ID，关联task表',
  `from_user_id` BIGINT(20) NOT NULL COMMENT '评价人ID，关联user表',
  `to_user_id` BIGINT(20) NOT NULL COMMENT '被评价人ID，关联user表',
  `score` INT(11) NOT NULL COMMENT '评分（1-5星）',
  `content` VARCHAR(255) DEFAULT NULL COMMENT '评价文字内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_from_user_id` (`from_user_id`),
  KEY `idx_to_user_id` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ===================================================
-- 3. 消息通知模块
-- ===================================================

-- 消息表
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '消息唯一标识',
  `user_id` BIGINT(20) NOT NULL COMMENT '接收人ID，关联user表',
  `content` VARCHAR(255) NOT NULL COMMENT '消息内容',
  `type` INT(11) DEFAULT 0 COMMENT '消息类型：0-接单通知，1-审核通知，2-验收通知，3-评价通知，4-系统公告，5-点赞通知',
  `is_read` INT(11) DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '消息生成时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ===================================================
-- 4. 积分商城模块
-- ===================================================

-- 积分商品表
DROP TABLE IF EXISTS `score_goods`;
CREATE TABLE `score_goods` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '商品描述',
  `price` INT(11) NOT NULL COMMENT '所需积分',
  `icon` VARCHAR(20) DEFAULT '🎁' COMMENT '商品图标emoji',
  `stock` INT(11) DEFAULT -1 COMMENT '库存（-1表示不限）',
  `status` INT(11) DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分商品表';

-- 积分记录表
DROP TABLE IF EXISTS `score_log`;
CREATE TABLE `score_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '积分流水唯一标识',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID，关联user表',
  `type` INT(11) DEFAULT 0 COMMENT '流水类型：0-支出，1-收入',
  `score` INT(11) NOT NULL COMMENT '积分金额（正数）',
  `remark` VARCHAR(255) DEFAULT '' COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '流水生成时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水表';

-- 积分兑换订单表
DROP TABLE IF EXISTS `score_order`;
CREATE TABLE `score_order` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `goods_id` BIGINT(20) NOT NULL COMMENT '商品ID',
  `goods_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `score_cost` INT(11) NOT NULL COMMENT '消耗积分',
  `status` INT(11) DEFAULT 0 COMMENT '状态：0-待领取，1-已完成，2-已取消',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `admin_remark` VARCHAR(255) DEFAULT NULL COMMENT '管理员备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分兑换订单表';

-- 签到记录表
DROP TABLE IF EXISTS `sign_record`;
CREATE TABLE `sign_record` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `sign_date` DATE NOT NULL COMMENT '签到日期',
  `continuous_days` INT(11) DEFAULT 1 COMMENT '连续签到天数',
  `reward_score` INT(11) NOT NULL COMMENT '获得积分',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `sign_date`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- ===================================================
-- 5. 校园论坛模块
-- ===================================================

-- 论坛分类表
DROP TABLE IF EXISTS `forum_category`;
CREATE TABLE `forum_category` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `sort` INT(11) DEFAULT 0 COMMENT '排序（数字越小越靠前）',
  `status` TINYINT(4) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛分类表';

-- 论坛帖子表
DROP TABLE IF EXISTS `forum_post`;
CREATE TABLE `forum_post` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '发布人用户ID',
  `nickname` VARCHAR(50) DEFAULT '' COMMENT '发布人昵称',
  `title` VARCHAR(100) NOT NULL COMMENT '帖子标题',
  `content` TEXT NOT NULL COMMENT '帖子内容',
  `category_id` BIGINT(20) DEFAULT 0 COMMENT '分类ID',
  `img_list` VARCHAR(500) DEFAULT '' COMMENT '图片集合，多个逗号分隔',
  `view_count` INT(11) DEFAULT 0 COMMENT '浏览量',
  `like_count` INT(11) DEFAULT 0 COMMENT '点赞数',
  `comment_count` INT(11) DEFAULT 0 COMMENT '评论数',
  `collect_count` INT(11) DEFAULT 0 COMMENT '收藏数',
  `status` TINYINT(4) DEFAULT 0 COMMENT '状态：0-正常，1-屏蔽，2-草稿',
  `is_top` TINYINT(4) DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
  `is_essence` TINYINT(4) DEFAULT 0 COMMENT '是否精华：0-否，1-是',
  `is_anonymous` TINYINT(4) DEFAULT 0 COMMENT '是否匿名：0-否，1-是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_comment_time` DATETIME DEFAULT NULL COMMENT '最后评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛帖子表';

-- 论坛评论表
DROP TABLE IF EXISTS `forum_comment`;
CREATE TABLE `forum_comment` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `post_id` BIGINT(20) NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '评论人ID',
  `nickname` VARCHAR(50) DEFAULT '' COMMENT '评论人昵称',
  `content` VARCHAR(500) NOT NULL COMMENT '评论内容',
  `parent_id` BIGINT(20) DEFAULT 0 COMMENT '父评论ID，楼中楼',
  `like_count` INT(11) DEFAULT 0 COMMENT '评论点赞数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛评论表';

-- 论坛点赞表
DROP TABLE IF EXISTS `forum_like`;
CREATE TABLE `forum_like` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `post_id` BIGINT(20) NOT NULL COMMENT '帖子ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '点赞用户ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`, `user_id`),
  KEY `idx_post_id` (`post_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='论坛点赞表';

-- ===================================================
-- 6. 校园外卖模块
-- ===================================================

-- 外卖餐厅表
DROP TABLE IF EXISTS `takeaway_restaurant`;
CREATE TABLE `takeaway_restaurant` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '餐厅ID',
  `name` VARCHAR(100) NOT NULL COMMENT '餐厅名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '餐厅描述',
  `icon` VARCHAR(20) DEFAULT '🍔' COMMENT '图标emoji',
  `rating` DECIMAL(2,1) DEFAULT 4.5 COMMENT '评分(0-5)',
  `status` INT(11) DEFAULT 1 COMMENT '状态：0-停业，1-营业中',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外卖餐厅表';

-- 外卖商品表（小卖铺商品表）
DROP TABLE IF EXISTS `shop_product`;
CREATE TABLE `shop_product` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '商品描述',
  `icon` VARCHAR(20) DEFAULT '📦' COMMENT '图标emoji',
  `price` DECIMAL(10,2) NOT NULL COMMENT '商品价格',
  `status` INT(11) DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `restaurant_id` BIGINT(20) DEFAULT NULL COMMENT '餐厅ID，关联takeaway_restaurant',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_restaurant_id` (`restaurant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外卖商品表';

-- 外卖订单表
DROP TABLE IF EXISTS `takeaway_order`;
CREATE TABLE `takeaway_order` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `restaurant_id` BIGINT(20) NOT NULL COMMENT '商家ID',
  `restaurant_name` VARCHAR(100) NOT NULL COMMENT '商家名称',
  `product_ids` VARCHAR(500) NOT NULL COMMENT '商品ID列表(逗号分隔)',
  `product_names` VARCHAR(1000) NOT NULL COMMENT '商品名称列表',
  `total_price` DECIMAL(10,2) NOT NULL COMMENT '订单总额',
  `status` TINYINT(4) DEFAULT 0 COMMENT '状态：0-待接单，1-已接单，2-配送中，3-已送达，4-已取消',
  `address` VARCHAR(500) NOT NULL COMMENT '配送地址',
  `phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '用户备注',
  `admin_remark` VARCHAR(500) DEFAULT NULL COMMENT '商家备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_restaurant_id` (`restaurant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外卖订单表';

-- ===================================================
-- 7. 二手交易模块
-- ===================================================

-- 二手商品分类表
DROP TABLE IF EXISTS `second_hand_category`;
CREATE TABLE `second_hand_category` (
  `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `icon` VARCHAR(100) DEFAULT NULL COMMENT '分类图标(emoji)',
  `sort_order` INT(11) DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手商品分类表';

-- 二手商品表
DROP TABLE IF EXISTS `second_hand_item`;
CREATE TABLE `second_hand_item` (
  `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `title` VARCHAR(200) NOT NULL COMMENT '商品标题',
  `content` TEXT COMMENT '商品描述',
  `price` DECIMAL(10,2) NOT NULL COMMENT '售价',
  `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
  `category_id` INT(11) DEFAULT NULL COMMENT '分类ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '卖家ID',
  `status` TINYINT(4) DEFAULT 0 COMMENT '状态：0-在售，1-已售出，2-已下架',
  `audit_status` TINYINT(4) DEFAULT 0 COMMENT '审核状态：0-待审核，1-通过，2-拒绝',
  `view_count` INT(11) DEFAULT 0 COMMENT '浏览量',
  `collect_count` INT(11) DEFAULT 0 COMMENT '收藏数',
  `images` TEXT COMMENT '图片路径(JSON)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_audit_status` (`audit_status`),
  CONSTRAINT `fk_sh_item_category` FOREIGN KEY (`category_id`) REFERENCES `second_hand_category` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_sh_item_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手商品表';

-- 二手订单表
DROP TABLE IF EXISTS `second_hand_order`;
CREATE TABLE `second_hand_order` (
  `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
  `buyer_id` BIGINT(20) NOT NULL COMMENT '买家ID',
  `seller_id` BIGINT(20) NOT NULL COMMENT '卖家ID',
  `item_id` INT(11) NOT NULL COMMENT '商品ID',
  `price` DECIMAL(10,2) NOT NULL COMMENT '交易价格',
  `status` TINYINT(4) DEFAULT 0 COMMENT '状态：0-待支付，1-已支付，2-已发货，3-已完成，4-已取消',
  `address` VARCHAR(500) DEFAULT NULL COMMENT '交易地点',
  `remark` TEXT COMMENT '备注',
  `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `ship_time` DATETIME DEFAULT NULL COMMENT '发货时间',
  `finish_time` DATETIME DEFAULT NULL COMMENT '完成时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_buyer_id` (`buyer_id`),
  KEY `idx_seller_id` (`seller_id`),
  KEY `idx_item_id` (`item_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_sh_order_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_sh_order_seller` FOREIGN KEY (`seller_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_sh_order_item` FOREIGN KEY (`item_id`) REFERENCES `second_hand_item` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二手订单表';

-- ===================================================
-- 8. 其他辅助表
-- ===================================================

-- API请求日志表
DROP TABLE IF EXISTS `api_request_log`;
CREATE TABLE `api_request_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `api_type` VARCHAR(50) NOT NULL COMMENT 'API类型',
  `request_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '请求时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_request_time` (`request_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='API请求日志表';

-- 项目表（代码生成器使用）
DROP TABLE IF EXISTS `project`;
CREATE TABLE `project` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '所属用户ID',
  `name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `description` TEXT COMMENT '项目描述',
  `type` VARCHAR(20) DEFAULT 'general' COMMENT '项目类型',
  `status` TINYINT(4) DEFAULT 1 COMMENT '状态：0-删除，1-正常',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  CONSTRAINT `fk_project_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 文件表（代码生成器使用）
DROP TABLE IF EXISTS `file`;
CREATE TABLE `file` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `project_id` BIGINT(20) NOT NULL COMMENT '所属项目ID',
  `name` VARCHAR(255) NOT NULL COMMENT '文件名',
  `path` VARCHAR(500) NOT NULL COMMENT '文件路径',
  `content` LONGTEXT COMMENT '文件内容',
  `file_type` VARCHAR(20) DEFAULT 'text' COMMENT '文件类型',
  `status` TINYINT(4) DEFAULT 1 COMMENT '状态：0-删除，1-正常',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_path` (`path`),
  CONSTRAINT `fk_file_project` FOREIGN KEY (`project_id`) REFERENCES `project` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

SET FOREIGN_KEY_CHECKS = 1;

-- ===================================================
-- 初始化数据
-- ===================================================

-- 初始化服务模块
INSERT INTO `service_module` (`id`, `title`, `description`, `icon`) VALUES
(1, '快递代取', '代取快递，送到宿舍，方便快捷', '📦'),
(2, '校园跑腿', '校园内各类跑腿服务，随叫随到', '🏃'),
(3, '校园小卖铺', '零食饮料，生活用品，送货上门', '🛒'),
(4, '校园外卖', '校内食堂外卖，快速配送', '🍔'),
(5, '洗衣洗鞋', '衣物清洗，鞋子护理，干净整洁', '🧺'),
(6, '二手交易', '闲置物品交易，环保又实惠', '♻️'),
(7, '打印服务', '文档打印，资料复印，快捷方便', '🖨️'),
(8, '积分商城', '积分兑换好礼，福利多多', '🎁'),
(9, '校园论坛', '校园话题讨论，交流分享', '💬'),
(10, '任务互助', '发布任务，相互帮助，共同成长', '🤝');

-- 初始化论坛分类
INSERT INTO `forum_category` (`name`, `sort`, `status`) VALUES
('学习交流', 1, 1),
('生活分享', 2, 1),
('求助问答', 3, 1),
('活动通知', 4, 1),
('其他', 99, 1);

-- 初始化积分商品
INSERT INTO `score_goods` (`name`, `description`, `price`, `icon`, `stock`) VALUES
('奶茶一杯', '校园奶茶店指定饮品一杯', 50, '🧋', -1),
('电影票', '校园周边影院通用兑换券', 150, '🎬', -1),
('书籍借阅卡', '图书馆延长借阅权限一个月', 80, '📚', -1),
('校园零食礼包', '精选零食大礼包一份', 120, '🍿', -1),
('打印券', '打印店50张打印券', 30, '🖨️', -1),
('咖啡券', '校园咖啡店咖啡一杯', 40, '☕', -1);

-- 初始化外卖餐厅
INSERT INTO `takeaway_restaurant` (`name`, `description`, `icon`, `rating`) VALUES
('一食堂快餐', '经济实惠 · 快速出餐', '🍚', 4.8),
('二食堂面馆', '手工拉面 · 汤鲜味美', '🍜', 4.6),
('校园炸鸡店', '外酥里嫩 · 多种口味', '🍗', 4.7),
('奶茶水果吧', '鲜榨果汁 · 网红奶茶', '🧋', 4.5),
('面包烘焙坊', '现烤面包 · 新鲜出炉', '🍞', 4.4),
('特色小炒店', '现点现炒 · 锅气十足', '🍳', 4.9);

-- 初始化外卖商品
INSERT INTO `shop_product` (`name`, `description`, `icon`, `price`, `status`, `restaurant_id`) VALUES
('薯片大礼包', '多种口味可选，追剧必备', '🍟', 15.00, 1, 1),
('饮料组合装', '可乐+雪碧+芬达各一瓶', '🥤', 12.00, 1, 1),
('泡面套装', '经典红烧牛肉面×5包', '🍜', 18.00, 1, 1),
('纸巾抽纸', '原生木浆，6包装', '🧻', 22.00, 1, 2),
('洗发沐浴套', '洗发水+沐浴露旅行装', '🧴', 28.00, 1, 2),
('学习文具包', '笔+本+便签+修正带', '📝', 16.00, 1, 2),
('饼干零食盒', '奥利奥+曲奇+威化饼', '🍪', 20.00, 1, 3),
('牛奶一箱', '纯牛奶250ml×12盒', '🥛', 45.00, 1, 3);

-- 初始化二手商品分类
INSERT INTO `second_hand_category` (`name`, `icon`, `sort_order`) VALUES
('书籍教材', '📚', 1),
('电子产品', '📱', 2),
('生活电器', '🔌', 3),
('服饰鞋包', '👔', 4),
('运动户外', '⚽', 5),
('美妆护肤', '💄', 6),
('其他物品', '📦', 99);
