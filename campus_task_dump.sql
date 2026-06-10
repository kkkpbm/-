mysqldump: [Warning] Using a password on the command line interface can be insecure.
-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: campus_task_reward_platform
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `api_request_log`
--

DROP TABLE IF EXISTS `api_request_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `api_request_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `api_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'API类型',
  `request_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '请求时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_request_time` (`request_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API请求日志表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `api_request_log`
--

LOCK TABLES `api_request_log` WRITE;
/*!40000 ALTER TABLE `api_request_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `api_request_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `evaluate`
--

DROP TABLE IF EXISTS `evaluate`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `evaluate` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价唯一标识，自增',
  `task_id` bigint NOT NULL COMMENT '任务ID，关联task表id',
  `from_user_id` bigint NOT NULL COMMENT '评价人ID，关联user表id',
  `to_user_id` bigint NOT NULL COMMENT '被评价人ID，关联user表id',
  `score` int NOT NULL COMMENT '评分（1-5星）',
  `content` varchar(255) DEFAULT NULL COMMENT '评价文字内容',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间，默认当前时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `evaluate`
--

LOCK TABLES `evaluate` WRITE;
/*!40000 ALTER TABLE `evaluate` DISABLE KEYS */;
INSERT INTO `evaluate` VALUES (1,1,10,20,5,'非常满意，按时完成任务','2026-04-18 15:55:16');
/*!40000 ALTER TABLE `evaluate` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `file`
--

DROP TABLE IF EXISTS `file`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `project_id` bigint NOT NULL COMMENT '所属项目ID',
  `name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件名',
  `path` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件路径',
  `content` longtext COLLATE utf8mb4_unicode_ci COMMENT '文件内容',
  `file_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'text' COMMENT '文件类型: text/code/json/markdown',
  `status` tinyint DEFAULT '1' COMMENT '状态 0:删除 1:正常',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`),
  KEY `idx_path` (`path`),
  CONSTRAINT `file_ibfk_1` FOREIGN KEY (`project_id`) REFERENCES `project` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `file`
--

LOCK TABLES `file` WRITE;
/*!40000 ALTER TABLE `file` DISABLE KEYS */;
/*!40000 ALTER TABLE `file` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `forum_category`
--

DROP TABLE IF EXISTS `forum_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `forum_category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(30) NOT NULL COMMENT '板块名称',
  `sort` int DEFAULT '0' COMMENT '排序权重',
  `status` tinyint DEFAULT '0' COMMENT '0正常 1禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='论坛分类板块';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `forum_category`
--

LOCK TABLES `forum_category` WRITE;
/*!40000 ALTER TABLE `forum_category` DISABLE KEYS */;
INSERT INTO `forum_category` VALUES (1,'学习交流',1,1,'2026-06-01 16:10:43'),(2,'生活分享',2,1,'2026-06-01 16:10:43'),(3,'求助问答',3,1,'2026-06-01 16:10:43'),(4,'活动通知',4,1,'2026-06-01 16:10:43'),(5,'其他',99,1,'2026-06-01 16:10:43');
/*!40000 ALTER TABLE `forum_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `forum_comment`
--

DROP TABLE IF EXISTS `forum_comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `forum_comment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '评论人ID',
  `nickname` varchar(50) DEFAULT '',
  `content` varchar(500) NOT NULL COMMENT '评论内容',
  `parent_id` bigint DEFAULT '0' COMMENT '父评论ID，楼中楼',
  `like_count` int DEFAULT '0' COMMENT '评论点赞数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_post_id` (`post_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='论坛评论表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `forum_comment`
--

LOCK TABLES `forum_comment` WRITE;
/*!40000 ALTER TABLE `forum_comment` DISABLE KEYS */;
INSERT INTO `forum_comment` VALUES (1,6,9,NULL,'你好',0,0,'2026-06-01 21:58:42');
/*!40000 ALTER TABLE `forum_comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `forum_like`
--

DROP TABLE IF EXISTS `forum_like`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `forum_like` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_user` (`post_id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `forum_like`
--

LOCK TABLES `forum_like` WRITE;
/*!40000 ALTER TABLE `forum_like` DISABLE KEYS */;
INSERT INTO `forum_like` VALUES (4,5,8,'2026-05-07 15:27:30'),(5,4,8,'2026-05-07 15:27:32'),(7,5,5,'2026-05-07 15:29:08'),(8,4,5,'2026-05-07 15:29:19'),(9,1,5,'2026-05-07 15:32:18'),(10,6,5,'2026-05-07 15:32:48'),(16,5,9,'2026-06-01 22:04:16'),(20,4,9,'2026-06-01 22:09:32'),(21,3,9,'2026-06-01 22:09:36'),(25,6,9,'2026-06-01 22:09:48'),(26,1,9,'2026-06-01 22:10:11'),(27,2,9,'2026-06-01 22:10:15'),(28,5,11,'2026-06-01 22:10:26');
/*!40000 ALTER TABLE `forum_like` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `forum_post`
--

DROP TABLE IF EXISTS `forum_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `forum_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '发布人用户ID',
  `nickname` varchar(50) DEFAULT '' COMMENT '发布人昵称',
  `title` varchar(100) NOT NULL COMMENT '帖子标题',
  `content` text NOT NULL COMMENT '帖子内容',
  `category_id` bigint DEFAULT '0' COMMENT '分类ID',
  `img_list` varchar(500) DEFAULT '' COMMENT '图片集合，多个逗号分隔',
  `view_count` int DEFAULT '0' COMMENT '浏览量',
  `like_count` int DEFAULT '0' COMMENT '点赞数',
  `comment_count` int DEFAULT '0' COMMENT '评论数',
  `collect_count` int DEFAULT '0' COMMENT '收藏数',
  `status` tinyint DEFAULT '0' COMMENT '状态 0正常 1屏蔽 2草稿',
  `is_top` tinyint DEFAULT '0' COMMENT '是否置顶 0否 1是',
  `is_essence` tinyint DEFAULT '0' COMMENT '是否精华 0否 1是',
  `is_anonymous` tinyint DEFAULT '0' COMMENT '是否匿名 0否 1是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_comment_time` datetime DEFAULT NULL COMMENT '最后评论时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='论坛帖子表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `forum_post`
--

LOCK TABLES `forum_post` WRITE;
/*!40000 ALTER TABLE `forum_post` DISABLE KEYS */;
INSERT INTO `forum_post` VALUES (1,5,NULL,'些许','去',3,NULL,0,1,0,0,0,0,0,0,'2026-04-29 09:36:19','2026-06-01 22:10:11',NULL),(2,5,NULL,'来了','啊',3,NULL,0,1,0,0,0,0,0,0,'2026-04-29 09:36:49','2026-06-01 22:10:15',NULL),(3,5,NULL,'开学第一天','11',3,'',0,1,0,0,0,0,0,0,'2026-04-29 10:19:44','2026-06-01 22:09:36',NULL),(4,5,NULL,'吃饭搭子','嘻嘻',1,'',0,1,0,0,0,0,0,0,'2026-04-29 10:24:22','2026-06-01 22:09:31',NULL),(5,5,NULL,'五一去哪玩','111',4,'',0,2,0,0,0,0,0,0,'2026-05-07 14:22:59','2026-06-01 22:10:58',NULL),(6,5,NULL,'打篮球','1111',2,'',0,1,1,0,0,0,0,0,'2026-05-07 15:32:44','2026-06-01 22:09:47',NULL);
/*!40000 ALTER TABLE `forum_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `message`
--

DROP TABLE IF EXISTS `message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息唯一标识，自增',
  `user_id` bigint NOT NULL COMMENT '接收人ID，关联user表id',
  `content` varchar(255) NOT NULL COMMENT '消息内容',
  `type` int DEFAULT '0' COMMENT '消息类型：0-接单通知，1-审核通知，2-验收通知，3-评价通知，4-系统公告',
  `is_read` int DEFAULT '0' COMMENT '是否已读：0-未读，1-已读，默认0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '消息生成时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=87 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='消息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message`
--

LOCK TABLES `message` WRITE;
/*!40000 ALTER TABLE `message` DISABLE KEYS */;
INSERT INTO `message` VALUES (1,6,'用户发布了新任务：kkkkk',1,1,'2026-04-24 21:51:37'),(2,6,'用户发布了新任务：鹅肉巨魔你',1,1,'2026-04-24 21:55:18'),(3,6,'用户发布了新任务：饿哦i据哦i额 ',1,1,'2026-04-24 22:06:27'),(4,6,'用户发布了新任务：带饭',1,1,'2026-04-25 14:41:46'),(5,6,'用户发布了新任务：春游',1,1,'2026-04-25 14:44:49'),(6,6,'用户发布了新任务：带饭',1,1,'2026-04-25 14:52:25'),(7,6,'用户发布了新任务：嘻嘻嘻',1,1,'2026-04-25 15:15:57'),(8,6,'用户发布了新任务：八嘎',1,1,'2026-04-25 15:19:11'),(9,6,'用户发布了新任务：你们好呀',1,1,'2026-04-25 15:21:01'),(10,6,'用户发布了新任务：酷酷酷酷酷',1,1,'2026-04-25 18:53:02'),(11,6,'用户发布了新任务：哥哥',1,0,'2026-04-27 15:33:00'),(12,6,'用户发布了新任务：哦J',1,0,'2026-04-27 16:00:58'),(13,6,'用户发布了新任务：kk带饭',1,0,'2026-04-28 09:35:06'),(14,6,'用户发布了新任务：买水',1,0,'2026-04-28 14:37:54'),(15,6,'用户发布了新任务：ff',1,0,'2026-05-08 12:06:43'),(16,6,'用户发布了新任务：ff',1,0,'2026-05-08 12:06:44'),(17,6,'用户发布了新任务：ff',1,0,'2026-05-08 12:06:45'),(18,6,'用户发布了新任务：ff',1,0,'2026-05-08 12:06:51'),(19,6,'用户发布了新任务：ff',1,0,'2026-05-08 12:06:51'),(20,6,'用户发布了新任务：ff',1,0,'2026-05-08 12:06:51'),(21,6,'用户发布了新任务：ff',1,0,'2026-05-08 12:07:09'),(22,6,'用户发布了新任务：很多',1,0,'2026-05-08 21:58:04'),(23,6,'用户发布了新任务：test1',1,0,'2026-05-25 09:49:31'),(24,6,'用户发布了新任务：测试1',1,0,'2026-05-25 11:30:02'),(25,6,'用户发布了新任务：测试2',1,0,'2026-05-25 11:31:05'),(26,9,'你的任务「测试2」已被接单',1,0,'2026-05-25 11:32:09'),(27,6,'用户发布了新任务：测试3',1,0,'2026-05-30 08:48:10'),(28,9,'你的任务「测试3」已被接单',1,0,'2026-05-30 08:49:52'),(29,6,'用户发布了新任务：测试4',1,0,'2026-05-30 16:10:08'),(30,9,'你的任务「测试4」已被接单',1,0,'2026-05-30 16:10:32'),(31,9,'你的任务「测试4」已被完成',1,0,'2026-05-30 16:10:36'),(32,6,'用户发布了新任务：高并发测试',1,0,'2026-06-01 08:49:13'),(33,9,'你的任务「高并发测试」已被接单',1,0,'2026-06-01 08:58:18'),(34,9,'你的任务「高并发测试」已被接单',1,0,'2026-06-01 08:58:57'),(35,9,'你的任务「高并发测试」已被接单',1,0,'2026-06-01 09:01:23'),(36,9,'你的任务「高并发测试」已被接单',1,0,'2026-06-01 09:03:05'),(37,9,'你的任务「高并发测试」已被接单',1,0,'2026-06-01 09:05:34'),(38,6,'用户发布了新任务：测试55',1,0,'2026-06-01 09:26:08'),(39,9,'你的任务「测试55」已被接单',1,0,'2026-06-01 09:26:35'),(40,9,'你的任务「测试55」已被完成',1,0,'2026-06-01 09:26:51'),(41,6,'用户发布了新任务：test6',1,0,'2026-06-01 09:28:35'),(42,9,'你的任务「test6」已被接单',1,0,'2026-06-01 09:29:03'),(43,9,'你的任务「test6」已被完成',1,0,'2026-06-01 09:29:06'),(44,6,'用户发布了新任务：测试7',1,0,'2026-06-01 09:31:36'),(45,9,'你的任务「测试7」已被接单',1,0,'2026-06-01 09:31:57'),(46,9,'你的任务「测试7」已被完成',1,0,'2026-06-01 09:31:59'),(47,6,'用户发布了新任务：test8',1,0,'2026-06-01 09:39:36'),(48,9,'你的任务「test8」已被接单',1,0,'2026-06-01 09:40:13'),(49,6,'用户发布了新任务：test9',1,0,'2026-06-01 09:54:40'),(50,9,'你的任务「test8」已被完成',1,0,'2026-06-01 09:56:18'),(51,6,'用户发布了新任务：test10',1,0,'2026-06-01 09:59:53'),(52,11,'你的任务「test10」已被接单',1,0,'2026-06-01 10:00:22'),(53,11,'你的任务「test10」已被完成',1,0,'2026-06-01 10:00:25'),(54,6,'用户发布了新任务：测试11',1,0,'2026-06-01 11:00:42'),(55,15,'你的任务「测试11」已被接单',1,0,'2026-06-01 11:01:23'),(56,15,'你的任务「测试11」已被完成',1,0,'2026-06-01 11:01:29'),(57,6,'用户发布了新任务：奶茶水果吧 - 外卖配送',1,0,'2026-06-01 16:15:35'),(58,5,'你的任务「你们好呀」已被接单',1,0,'2026-06-01 16:34:48'),(59,6,'用户发布了新任务：测试A',1,0,'2026-06-01 16:47:54'),(60,9,'你的任务「测试A」已被接单',1,0,'2026-06-01 16:48:27'),(61,9,'你的任务「测试A」已被完成',1,0,'2026-06-01 16:48:29'),(62,6,'用户发布了新任务：闲置1',1,0,'2026-06-01 16:49:48'),(63,11,'你的任务「闲置1」已被接单',1,0,'2026-06-01 16:53:07'),(64,11,'你的任务「闲置1」已被完成',1,0,'2026-06-01 16:53:09'),(65,6,'用户发布了新任务：闲置2',1,0,'2026-06-01 16:58:22'),(66,6,'用户兑换了积分商品：奶茶一杯，订单号：SC20260601210527216260',1,1,'2026-06-01 21:05:27'),(67,6,'用户兑换了积分商品：奶茶一杯，订单号：SC20260601211046E754C7',1,0,'2026-06-01 21:10:46'),(68,9,'您的积分兑换订单「奶茶一杯」已完成，请前往领取商品',1,0,'2026-06-01 21:13:49'),(69,9,'您的积分兑换订单「奶茶一杯」已被拒绝，原因：没有了，积分已退还',1,0,'2026-06-01 21:15:42'),(70,6,'用户兑换了积分商品：奶茶一杯，订单号：SC20260601211556EDE246',1,0,'2026-06-01 21:15:56'),(71,9,'您的积分兑换订单「奶茶一杯」已被拒绝，原因：没有了，积分已退还',1,0,'2026-06-01 21:16:15'),(72,6,'用户下单：一食堂快餐，订单号：TW202606012139367781，金额：15.00',1,0,'2026-06-01 21:39:36'),(73,9,'您的外卖订单「TW202606012139367781」状态已更新为：已接单',1,0,'2026-06-01 21:41:13'),(74,9,'您的外卖订单「TW202606012139367781」状态已更新为：配送中',1,0,'2026-06-01 21:41:23'),(75,9,'您的外卖订单「TW202606012139367781」状态已更新为：已送达',1,0,'2026-06-01 21:44:29'),(76,5,'9 点赞了你的帖子《吃饭搭子》',4,0,'2026-06-01 22:09:31'),(77,5,'9 点赞了你的帖子《开学第一天》',4,0,'2026-06-01 22:09:36'),(78,5,'9 点赞了你的帖子《打篮球》',4,0,'2026-06-01 22:09:39'),(79,5,'9 点赞了你的帖子《打篮球》',4,0,'2026-06-01 22:09:44'),(80,5,'9 点赞了你的帖子《打篮球》',4,0,'2026-06-01 22:09:46'),(81,5,'9 点赞了你的帖子《打篮球》',4,0,'2026-06-01 22:09:47'),(82,5,'9 点赞了你的帖子《些许》',4,0,'2026-06-01 22:10:11'),(83,5,'9 点赞了你的帖子《来了》',4,0,'2026-06-01 22:10:15'),(84,5,'11 点赞了你的帖子《五一去哪玩》',4,0,'2026-06-01 22:10:26'),(85,6,'用户兑换了积分商品：咖啡券，订单号：SC202606012215070A5E07',1,0,'2026-06-01 22:15:07'),(86,11,'您的积分兑换订单「咖啡券」已完成，请前往领取商品',1,0,'2026-06-01 22:15:42');
/*!40000 ALTER TABLE `message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `project`
--

DROP TABLE IF EXISTS `project`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `project` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `user_id` bigint NOT NULL COMMENT '所属用户ID',
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '项目名称',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '项目描述',
  `type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'general' COMMENT '项目类型: springboot/vue/fastapi/general',
  `status` tinyint DEFAULT '1' COMMENT '状态 0:删除 1:正常',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  CONSTRAINT `project_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='项目表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `project`
--

LOCK TABLES `project` WRITE;
/*!40000 ALTER TABLE `project` DISABLE KEYS */;
/*!40000 ALTER TABLE `project` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `score_goods`
--

DROP TABLE IF EXISTS `score_goods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `score_goods` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` varchar(100) NOT NULL COMMENT '商品名称',
  `description` varchar(255) DEFAULT NULL COMMENT '商品描述',
  `price` int NOT NULL COMMENT '所需积分',
  `icon` varchar(20) DEFAULT 0xF09F8E81 COMMENT '商品图标emoji',
  `stock` int DEFAULT '-1' COMMENT '库存（-1表示不限）',
  `status` int DEFAULT '1' COMMENT '状态：0-下架，1-上架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='积分商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `score_goods`
--

LOCK TABLES `score_goods` WRITE;
/*!40000 ALTER TABLE `score_goods` DISABLE KEYS */;
INSERT INTO `score_goods` VALUES (1,'奶茶一杯','校园奶茶店指定饮品一杯',50,'🧋',-1,1,'2026-06-01 16:10:43'),(2,'电影票','校园周边影院通用兑换券',150,'🎬',-1,1,'2026-06-01 16:10:43'),(3,'书籍借阅卡','图书馆延长借阅权限一个月',80,'📚',-1,1,'2026-06-01 16:10:43'),(4,'校园零食礼包','精选零食大礼包一份',120,'🍿',-1,1,'2026-06-01 16:10:43'),(5,'打印券','打印店50张打印券',30,'🖨️',-1,1,'2026-06-01 16:10:43'),(6,'咖啡券','校园咖啡店咖啡一杯',40,'☕',-1,1,'2026-06-01 16:10:43'),(7,'食堂优惠券','食堂优惠券10元',20,'🎁',3,1,'2026-06-01 21:15:19');
/*!40000 ALTER TABLE `score_goods` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `score_log`
--

DROP TABLE IF EXISTS `score_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `score_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '积分流水唯一标识，自增',
  `user_id` bigint NOT NULL COMMENT '用户ID，关联user表id',
  `type` int DEFAULT '0' COMMENT '流水类型：0-支出，1-收入',
  `score` int NOT NULL COMMENT '积分金额（正数）',
  `remark` varchar(255) DEFAULT '' COMMENT '备注（如：发布任务扣除积分、完成任务获得积分）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '流水生成时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='积分流水表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `score_log`
--

LOCK TABLES `score_log` WRITE;
/*!40000 ALTER TABLE `score_log` DISABLE KEYS */;
INSERT INTO `score_log` VALUES (1,11,0,10,'完成任务奖励积分','2026-05-25 10:45:14'),(2,11,0,10,'完成任务奖励积分','2026-05-30 08:49:57'),(3,11,0,10,'完成任务奖励积分','2026-05-30 16:10:37'),(4,11,0,10,'完成任务奖励积分','2026-06-01 09:26:52'),(5,11,0,10,'完成任务奖励积分','2026-06-01 09:29:06'),(6,11,0,10,'完成任务奖励积分','2026-06-01 09:31:59'),(7,11,0,10,'完成任务奖励积分','2026-06-01 09:56:18'),(8,9,0,10,'完成任务奖励积分','2026-06-01 10:00:25'),(9,9,0,10,'完成任务奖励积分','2026-06-01 11:01:30'),(10,9,1,-50,'兑换商品：奶茶一杯','2026-06-01 16:13:06'),(11,9,1,-50,'兑换商品：奶茶一杯','2026-06-01 16:18:25'),(12,11,0,10,'完成任务奖励积分','2026-06-01 16:48:30'),(13,9,0,10,'完成任务奖励积分','2026-06-01 16:53:10'),(14,9,1,-50,'兑换商品：奶茶一杯','2026-06-01 20:29:00'),(15,9,0,1,'签到奖励（连续1天）','2026-06-01 20:55:51'),(16,9,1,-50,'兑换商品：奶茶一杯','2026-06-01 20:59:18'),(17,9,1,-50,'兑换商品：奶茶一杯','2026-06-01 21:05:27'),(18,9,1,-50,'兑换商品：奶茶一杯','2026-06-01 21:10:47'),(19,9,0,50,'兑换被拒绝，退还积分：奶茶一杯','2026-06-01 21:15:43'),(20,9,1,-50,'兑换商品：奶茶一杯','2026-06-01 21:15:56'),(21,9,0,50,'兑换被拒绝，退还积分：奶茶一杯','2026-06-01 21:16:15'),(22,11,1,-40,'兑换商品：咖啡券','2026-06-01 22:15:07');
/*!40000 ALTER TABLE `score_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `score_order`
--

DROP TABLE IF EXISTS `score_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `score_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) NOT NULL COMMENT '订单编号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `goods_id` bigint NOT NULL COMMENT '商品ID',
  `goods_name` varchar(100) NOT NULL COMMENT '商品名称',
  `score_cost` int NOT NULL COMMENT '消耗积分',
  `status` int DEFAULT '0' COMMENT '状态：0-待领取，1-已完成，2-已取消',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `admin_remark` varchar(255) DEFAULT NULL COMMENT '管理员备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='积分兑换订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `score_order`
--

LOCK TABLES `score_order` WRITE;
/*!40000 ALTER TABLE `score_order` DISABLE KEYS */;
INSERT INTO `score_order` VALUES (1,'SC20260601205918B7E6A1',9,1,'奶茶一杯',50,0,NULL,NULL,'2026-06-01 20:59:18',NULL),(2,'SC20260601210527216260',9,1,'奶茶一杯',50,2,NULL,'没有了','2026-06-01 21:05:27','2026-06-01 21:15:42'),(3,'SC20260601211046E754C7',9,1,'奶茶一杯',50,1,NULL,'请在xxx领取','2026-06-01 21:10:47','2026-06-01 21:13:49'),(4,'SC20260601211556EDE246',9,1,'奶茶一杯',50,2,NULL,'没有了','2026-06-01 21:15:56','2026-06-01 21:16:15'),(5,'SC202606012215070A5E07',11,6,'咖啡券',40,1,NULL,'ok','2026-06-01 22:15:07','2026-06-01 22:15:42');
/*!40000 ALTER TABLE `score_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `second_hand_category`
--

DROP TABLE IF EXISTS `second_hand_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `second_hand_category` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `icon` varchar(100) DEFAULT NULL COMMENT '分类图标(emoji)',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='二手商品分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `second_hand_category`
--

LOCK TABLES `second_hand_category` WRITE;
/*!40000 ALTER TABLE `second_hand_category` DISABLE KEYS */;
INSERT INTO `second_hand_category` VALUES (1,'书籍教材','📚',1,'2026-06-01 17:17:51'),(2,'电子产品','📱',2,'2026-06-01 17:17:51'),(3,'生活电器','🔌',3,'2026-06-01 17:17:51'),(4,'服饰鞋包','👔',4,'2026-06-01 17:17:51'),(5,'运动户外','⚽',5,'2026-06-01 17:17:51'),(6,'美妆护肤','💄',6,'2026-06-01 17:17:51'),(7,'其他物品','📦',99,'2026-06-01 17:17:51');
/*!40000 ALTER TABLE `second_hand_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `second_hand_item`
--

DROP TABLE IF EXISTS `second_hand_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `second_hand_item` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `title` varchar(200) NOT NULL COMMENT '商品标题',
  `content` text COMMENT '商品描述',
  `price` decimal(10,2) NOT NULL COMMENT '售价',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `category_id` int DEFAULT NULL COMMENT '分类ID',
  `user_id` bigint NOT NULL COMMENT '卖家ID',
  `status` tinyint DEFAULT '0' COMMENT '状态(0在售/1已售出/2已下架)',
  `audit_status` tinyint DEFAULT '0' COMMENT '审核状态(0待审核/1通过/2拒绝)',
  `view_count` int DEFAULT '0' COMMENT '浏览量',
  `collect_count` int DEFAULT '0' COMMENT '收藏数',
  `images` text COMMENT '图片路径(JSON)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_audit_status` (`audit_status`),
  CONSTRAINT `fk_sh_item_category` FOREIGN KEY (`category_id`) REFERENCES `second_hand_category` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_sh_item_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='二手商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `second_hand_item`
--

LOCK TABLES `second_hand_item` WRITE;
/*!40000 ALTER TABLE `second_hand_item` DISABLE KEYS */;
INSERT INTO `second_hand_item` VALUES (1,'二首1','二首一',20.00,40.00,2,11,1,0,0,0,NULL,'2026-06-01 17:19:19','2026-06-01 17:27:44');
/*!40000 ALTER TABLE `second_hand_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `second_hand_order`
--

DROP TABLE IF EXISTS `second_hand_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `second_hand_order` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `buyer_id` bigint NOT NULL COMMENT '买家ID',
  `seller_id` bigint NOT NULL COMMENT '卖家ID',
  `item_id` int NOT NULL COMMENT '商品ID',
  `price` decimal(10,2) NOT NULL COMMENT '交易价格',
  `status` tinyint DEFAULT '0' COMMENT '状态(0待支付/1已支付/2已发货/3已完成/4已取消)',
  `address` varchar(500) DEFAULT NULL COMMENT '交易地点',
  `remark` text COMMENT '备注',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `ship_time` datetime DEFAULT NULL COMMENT '发货时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_buyer_id` (`buyer_id`),
  KEY `idx_seller_id` (`seller_id`),
  KEY `idx_item_id` (`item_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_sh_order_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_sh_order_item` FOREIGN KEY (`item_id`) REFERENCES `second_hand_item` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_sh_order_seller` FOREIGN KEY (`seller_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='二手订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `second_hand_order`
--

LOCK TABLES `second_hand_order` WRITE;
/*!40000 ALTER TABLE `second_hand_order` DISABLE KEYS */;
INSERT INTO `second_hand_order` VALUES (1,'SH202606011727444F8C7DD2',9,11,1,20.00,3,'学校','111111111','2026-06-01 17:35:16','2026-06-01 17:35:29','2026-06-01 20:27:40','2026-06-01 17:27:44','2026-06-01 20:27:40');
/*!40000 ALTER TABLE `second_hand_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `service_module`
--

DROP TABLE IF EXISTS `service_module`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `service_module` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(50) NOT NULL COMMENT '服务名称',
  `description` varchar(255) DEFAULT NULL COMMENT '服务描述',
  `icon` varchar(20) DEFAULT NULL COMMENT '图标/表情',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='校园服务模块表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `service_module`
--

LOCK TABLES `service_module` WRITE;
/*!40000 ALTER TABLE `service_module` DISABLE KEYS */;
INSERT INTO `service_module` VALUES (1,'快递代取','代取快递，送到宿舍，方便快捷','📦','2026-04-24 13:30:35','2026-04-24 13:30:35'),(2,'校园跑腿','校园内各类跑腿服务，随叫随到','🏃','2026-04-24 13:30:35','2026-04-24 13:30:35'),(3,'校园小卖铺','零食饮料，生活用品，送货上门','🛒','2026-04-24 13:30:35','2026-04-24 13:30:35'),(4,'校园外卖','校内食堂外卖，快速配送','🍔','2026-04-24 13:30:35','2026-04-24 13:30:35'),(5,'洗衣洗鞋','衣物清洗，鞋子护理，干净整洁','🧺','2026-04-24 13:30:35','2026-04-24 13:30:35'),(6,'二手交易','闲置物品交易，环保又实惠','♻️','2026-04-24 13:30:35','2026-04-24 13:30:35'),(7,'打印服务','文档打印，资料复印，快捷方便','🖨️','2026-04-24 13:30:35','2026-04-24 13:30:35'),(8,'积分商城','积分兑换好礼，福利多多','🎁','2026-04-24 13:30:35','2026-04-24 13:30:35'),(9,'校园论坛','校园话题讨论，交流分享','💬','2026-04-24 13:30:35','2026-04-24 13:30:35'),(10,'任务互助','发布任务，相互帮助，共同成长','🤝','2026-04-24 13:30:35','2026-04-24 13:30:35');
/*!40000 ALTER TABLE `service_module` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shop_product`
--

DROP TABLE IF EXISTS `shop_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shop_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` varchar(100) NOT NULL COMMENT '商品名称',
  `description` varchar(255) DEFAULT NULL COMMENT '商品描述',
  `icon` varchar(20) DEFAULT 0xF09F93A6 COMMENT '图标emoji',
  `price` decimal(10,2) NOT NULL COMMENT '商品价格',
  `status` int DEFAULT '1' COMMENT '状态：0-下架，1-上架',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `restaurant_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='小卖铺商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shop_product`
--

LOCK TABLES `shop_product` WRITE;
/*!40000 ALTER TABLE `shop_product` DISABLE KEYS */;
INSERT INTO `shop_product` VALUES (1,'薯片大礼包','多种口味可选，追剧必备','🍟',15.00,1,'2026-06-01 16:10:43',1),(2,'饮料组合装','可乐+雪碧+芬达各一瓶','🥤',12.00,1,'2026-06-01 16:10:43',1),(3,'泡面套装','经典红烧牛肉面×5包','🍜',18.00,1,'2026-06-01 16:10:43',1),(4,'纸巾抽纸','原生木浆，6包装','🧻',22.00,1,'2026-06-01 16:10:43',2),(5,'洗发沐浴套','洗发水+沐浴露旅行装','🧴',28.00,1,'2026-06-01 16:10:43',2),(6,'学习文具包','笔+本+便签+修正带','📝',16.00,1,'2026-06-01 16:10:43',2),(7,'饼干零食盒','奥利奥+曲奇+威化饼','🍪',20.00,1,'2026-06-01 16:10:43',3),(8,'牛奶一箱','纯牛奶250ml×12盒','🥛',45.00,1,'2026-06-01 16:10:43',3),(9,'汉堡包','大鸡肉汉堡','🍔',10.00,1,'2026-06-01 21:56:32',3);
/*!40000 ALTER TABLE `shop_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sign_record`
--

DROP TABLE IF EXISTS `sign_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sign_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `sign_date` date NOT NULL COMMENT '签到日期',
  `continuous_days` int DEFAULT '1' COMMENT '连续签到天数',
  `reward_score` int NOT NULL COMMENT '获得积分',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_date` (`user_id`,`sign_date`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='签到记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sign_record`
--

LOCK TABLES `sign_record` WRITE;
/*!40000 ALTER TABLE `sign_record` DISABLE KEYS */;
INSERT INTO `sign_record` VALUES (1,9,'2026-06-01',1,1,'2026-06-01 20:55:51');
/*!40000 ALTER TABLE `sign_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `takeaway_order`
--

DROP TABLE IF EXISTS `takeaway_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `takeaway_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `restaurant_id` bigint NOT NULL COMMENT '商家ID',
  `restaurant_name` varchar(100) NOT NULL COMMENT '商家名称',
  `product_ids` varchar(500) NOT NULL COMMENT '商品ID列表(逗号分隔)',
  `product_names` varchar(1000) NOT NULL COMMENT '商品名称列表',
  `total_price` decimal(10,2) NOT NULL COMMENT '订单总额',
  `status` tinyint DEFAULT '0' COMMENT '状态(0待接单/1已接单/2配送中/3已送达/4已取消)',
  `address` varchar(500) NOT NULL COMMENT '配送地址',
  `phone` varchar(20) NOT NULL COMMENT '联系电话',
  `remark` varchar(500) DEFAULT NULL COMMENT '用户备注',
  `admin_remark` varchar(500) DEFAULT NULL COMMENT '商家备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_restaurant_id` (`restaurant_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='外卖订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `takeaway_order`
--

LOCK TABLES `takeaway_order` WRITE;
/*!40000 ALTER TABLE `takeaway_order` DISABLE KEYS */;
INSERT INTO `takeaway_order` VALUES (1,'TW202606012139367781',9,1,'一食堂快餐','1','薯片大礼包x1',15.00,3,'博华1 933','15256352415','无',NULL,'2026-06-01 21:39:36','2026-06-01 21:44:29');
/*!40000 ALTER TABLE `takeaway_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `takeaway_restaurant`
--

DROP TABLE IF EXISTS `takeaway_restaurant`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `takeaway_restaurant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '餐厅ID',
  `name` varchar(100) NOT NULL COMMENT '餐厅名称',
  `description` varchar(255) DEFAULT NULL COMMENT '餐厅描述',
  `icon` varchar(20) DEFAULT 0xF09F8D94 COMMENT '图标emoji',
  `rating` decimal(2,1) DEFAULT '4.5' COMMENT '评分(0-5)',
  `status` int DEFAULT '1' COMMENT '状态：0-停业，1-营业中',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='外卖餐厅表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `takeaway_restaurant`
--

LOCK TABLES `takeaway_restaurant` WRITE;
/*!40000 ALTER TABLE `takeaway_restaurant` DISABLE KEYS */;
INSERT INTO `takeaway_restaurant` VALUES (1,'一食堂快餐','经济实惠 · 快速出餐','🍚',4.8,1,'2026-06-01 16:10:43'),(2,'二食堂面馆','手工拉面 · 汤鲜味美','🍜',4.6,1,'2026-06-01 16:10:43'),(3,'校园炸鸡店','外酥里嫩 · 多种口味','🍗',4.7,1,'2026-06-01 16:10:43'),(4,'奶茶水果吧','鲜榨果汁 · 网红奶茶','🧋',4.5,1,'2026-06-01 16:10:43'),(5,'面包烘焙坊','现烤面包 · 新鲜出炉','🍞',4.4,1,'2026-06-01 16:10:43'),(6,'特色小炒店','现点现炒 · 锅气十足','🍳',4.9,1,'2026-06-01 16:10:43');
/*!40000 ALTER TABLE `takeaway_restaurant` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `task`
--

DROP TABLE IF EXISTS `task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务唯一标识',
  `user_id` bigint NOT NULL COMMENT '发布人id，关联user表id',
  `title` varchar(100) NOT NULL COMMENT '任务标题',
  `content` text COMMENT '任务详情描述',
  `money` int DEFAULT '0' COMMENT '悬赏积分',
  `status` int DEFAULT '0' COMMENT '任务状态：0-待接单，1-已接单，2-待验收，3-已完成，4-已取消',
  `end_time` datetime DEFAULT NULL COMMENT '任务截止时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `server_module` int DEFAULT NULL COMMENT '任务类型ID，关联task_type.id',
  `audit_status` tinyint DEFAULT '0' COMMENT '0-待审核 1-审核通过 2-驳回',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=52 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `task`
--

LOCK TABLES `task` WRITE;
/*!40000 ALTER TABLE `task` DISABLE KEYS */;
INSERT INTO `task` VALUES (1,1,'代取快递','快递在南门驿站，取件码123456',5,3,'2026-12-30 18:00:00','2026-04-18 09:29:52',1,0),(2,6,'ssss','fvfsv',1,1,'2026-04-19 23:18:00','2026-04-19 19:28:54',NULL,0),(3,6,'带饭','三菜一汤',10,0,'2026-04-19 22:52:00','2026-04-19 19:52:58',2,0),(4,5,'帮忙写毕设','帮我写毕设',900,0,'2026-04-26 21:46:00','2026-04-19 21:46:19',3,0),(5,1,'代取','快递在南门驿站，取件码123456',5,0,'2026-12-30 18:00:00','2026-04-20 11:12:20',1,1),(6,5,'帮我带包烟','利群',30,0,'2026-04-20 11:20:00','2026-04-20 11:17:14',NULL,2),(7,5,'寒假工','搬砖，有体力的来',200,0,'2026-04-30 11:33:00','2026-04-20 11:33:36',NULL,1),(9,5,'带饭','一楼食堂',20,3,'2026-04-26 14:44:00','2026-04-24 14:44:52',2,1),(10,1,'帮我写毕业论文','一个项目',800,0,'2026-04-26 21:09:00','2026-04-24 21:09:23',10,0),(11,1,'gogoog','fff',10,0,'2026-04-26 21:20:00','2026-04-24 21:20:19',4,2),(12,1,'kkk','gg',10,0,'2026-04-30 21:25:00','2026-04-24 21:25:44',1,0),(13,6,'kkkkk','njsjbn ',10,0,'2026-04-25 21:51:00','2026-04-24 21:51:38',1,2),(14,6,'鹅肉巨魔你','外贸出口看',78,0,'2026-04-30 21:55:00','2026-04-24 21:55:18',2,2),(15,6,'饿哦i据哦i额 ','二级哦i',52,2,'2026-04-30 22:06:00','2026-04-24 22:06:27',2,2),(16,5,'带饭','三菜一汤',50,0,'2026-04-30 14:41:00','2026-04-25 14:41:46',2,0),(17,5,'春游','找搭子',10,0,'2026-04-30 14:44:00','2026-04-25 14:44:50',9,0),(18,5,'带饭','50',30,1,'2026-04-26 14:52:00','2026-04-25 14:52:26',4,0),(19,5,'嘻嘻嘻','嘻嘻',8,0,'2026-04-30 15:15:00','2026-04-25 15:15:57',4,0),(20,5,'八嘎','50',85,0,'2026-04-26 15:19:00','2026-04-25 15:19:11',3,0),(21,5,'你们好呀','220',2,1,'2026-04-29 15:21:00','2026-04-25 15:21:02',3,1),(22,5,'酷酷酷酷酷','11',85,1,'2026-04-29 18:53:00','2026-04-25 18:53:02',1,1),(23,6,'哥哥','5225',20,1,'2026-04-30 15:32:00','2026-04-27 15:33:01',3,1),(24,6,'哦J','20',52,1,'2026-05-01 16:00:00','2026-04-27 16:00:59',5,1),(25,6,'kk带饭','2500',6200,1,'2026-04-30 09:35:00','2026-04-28 09:35:06',2,1),(26,8,'买水','冰红茶',5,2,'2026-04-30 14:37:00','2026-04-28 14:37:54',2,1),(27,8,'ff','d',2,0,'2026-05-30 12:06:00','2026-05-08 12:06:44',1,0),(28,8,'ff','d',2,0,'2026-05-30 12:06:00','2026-05-08 12:06:45',1,0),(29,8,'ff','d',2,0,'2026-05-30 12:06:00','2026-05-08 12:06:46',1,0),(30,8,'ff','d',2,0,'2026-05-30 12:06:00','2026-05-08 12:06:51',1,0),(31,8,'ff','d',2,1,'2026-05-30 12:06:00','2026-05-08 12:06:52',1,2),(32,8,'ff','d',2,0,'2026-05-30 12:06:00','2026-05-08 12:06:52',1,1),(33,8,'ff','d',2,1,'2026-05-30 12:06:00','2026-05-08 12:07:10',1,2),(34,5,'很多','我',78,1,'2026-05-30 21:58:00','2026-05-08 21:58:05',3,1),(35,9,'test1','test1',20,2,'2026-05-31 09:49:00','2026-05-25 09:49:32',1,1),(36,9,'测试1','嗡嗡嗡',78,4,'2026-05-31 11:27:00','2026-05-25 11:30:02',10,1),(37,9,'测试2','111',85,1,'2026-05-31 11:31:00','2026-05-25 11:31:05',1,1),(38,9,'测试3','测试3',8,2,'2026-05-31 08:48:00','2026-05-30 08:48:10',3,1),(39,9,'测试4','测试4',3,2,'2026-05-31 16:10:00','2026-05-30 16:10:08',4,1),(40,9,'高并发测试','测试',1,0,'2026-06-21 08:49:00','2026-06-01 08:49:14',4,1),(41,9,'测试55','测试5',10,2,'2026-06-13 09:26:00','2026-06-01 09:26:08',4,1),(42,9,'test6','测试6',10,2,'2026-06-14 09:28:00','2026-06-01 09:28:35',2,1),(43,9,'测试7','测试7',5,2,'2026-06-14 09:31:00','2026-06-01 09:31:37',4,1),(44,9,'test8','test8',8,2,'2026-06-28 09:39:00','2026-06-01 09:39:36',4,1),(45,11,'test9','test9',20,0,'2026-06-21 09:54:00','2026-06-01 09:54:40',3,1),(46,11,'test10','test10',7,2,'2026-06-14 09:59:00','2026-06-01 09:59:53',3,1),(47,15,'测试11','测试11',10,2,'2026-06-28 11:00:00','2026-06-01 11:00:42',1,1),(48,9,'奶茶水果吧 - 外卖配送','需要从奶茶水果吧(鲜榨果汁 · 网红奶茶)取餐并配送到宿舍。',10,0,'2026-06-21 16:15:00','2026-06-01 16:15:35',4,1),(49,9,'测试A','测试A',3,2,'2026-06-30 16:47:00','2026-06-01 16:47:54',2,1),(50,11,'闲置1','闲置1',3,2,'2026-06-28 16:49:00','2026-06-01 16:49:48',6,1),(51,9,'闲置2','闲置2',6,2,'2026-06-28 16:58:00','2026-06-01 16:58:23',6,1);
/*!40000 ALTER TABLE `task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `task_accept`
--

DROP TABLE IF EXISTS `task_accept`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `task_accept` (
  `id` int NOT NULL AUTO_INCREMENT,
  `task_id` int NOT NULL,
  `user_id` int NOT NULL,
  `remark` varchar(255) DEFAULT NULL,
  `status` int DEFAULT '0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `complete_img` varchar(500) DEFAULT NULL COMMENT '完成截图',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `task_accept`
--

LOCK TABLES `task_accept` WRITE;
/*!40000 ALTER TABLE `task_accept` DISABLE KEYS */;
INSERT INTO `task_accept` VALUES (1,1,1,'我现在去取，半小时到',0,'2026-04-18 14:39:54',NULL),(2,1,1,'我来了',0,'2026-04-18 14:48:35',NULL),(3,25,7,NULL,0,'2026-04-28 10:08:37',NULL),(4,25,7,NULL,0,'2026-04-28 10:09:01',NULL),(5,25,7,NULL,0,'2026-04-28 10:10:23',NULL),(6,24,5,NULL,0,'2026-04-28 10:29:28',NULL),(7,23,8,NULL,0,'2026-04-28 10:39:20',NULL),(8,22,8,NULL,0,'2026-04-28 11:22:40',NULL),(9,26,5,NULL,0,'2026-04-28 14:41:23',NULL),(10,15,8,NULL,0,'2026-05-08 12:25:02',NULL),(11,2,8,NULL,0,'2026-05-08 21:34:14',NULL),(12,2,8,NULL,0,'2026-05-08 21:36:36',NULL),(13,2,8,NULL,0,'2026-05-08 21:37:24',NULL),(14,2,1001,NULL,0,'2026-05-08 21:44:16',NULL),(15,33,5,NULL,0,'2026-05-09 22:24:15',NULL),(16,18,8,NULL,0,'2026-05-20 16:08:29',NULL),(17,34,8,NULL,0,'2026-05-20 16:28:47',NULL),(18,31,5,NULL,0,'2026-05-25 09:42:31',NULL),(19,35,11,NULL,0,'2026-05-25 10:45:11',NULL),(20,37,11,NULL,0,'2026-05-25 11:32:09',NULL),(21,38,11,NULL,0,'2026-05-30 08:49:52',NULL),(22,39,11,NULL,0,'2026-05-30 16:10:33',NULL),(23,40,11,NULL,0,'2026-06-01 08:58:19',NULL),(24,40,11,NULL,0,'2026-06-01 08:58:57',NULL),(25,40,11,NULL,0,'2026-06-01 09:01:24',NULL),(26,40,11,NULL,0,'2026-06-01 09:03:06',NULL),(27,40,11,NULL,0,'2026-06-01 09:05:35',NULL),(28,41,11,NULL,0,'2026-06-01 09:26:36',NULL),(29,42,11,NULL,0,'2026-06-01 09:29:04',NULL),(30,43,11,NULL,0,'2026-06-01 09:31:57',NULL),(31,44,11,NULL,0,'2026-06-01 09:40:14',NULL),(32,46,9,NULL,0,'2026-06-01 10:00:22',NULL),(33,47,9,NULL,0,'2026-06-01 11:01:24',NULL),(34,21,9,NULL,0,'2026-06-01 16:34:48',NULL),(35,49,11,NULL,0,'2026-06-01 16:48:27',NULL),(36,50,9,NULL,0,'2026-06-01 16:53:07',NULL);
/*!40000 ALTER TABLE `task_accept` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
  `username` varchar(50) NOT NULL COMMENT '用户名，唯一，用于登录',
  `password` varchar(100) NOT NULL COMMENT '密码，加密存储（MD5+盐值）',
  `nickname` varchar(100) NOT NULL COMMENT '用户昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '用户头像',
  `phone` varchar(20) NOT NULL COMMENT '用户手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `role` int DEFAULT '0' COMMENT '角色：0普通用户 1管理员',
  `score` int DEFAULT '0' COMMENT '用户积分',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='校园任务奖励平台-用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'testuser','a8092864162c2152516814e088304183','凯凯','xxx','13900139001',NULL,0,0,'2026-04-17 18:28:12'),(2,'testuser1','a8092864162c2152516814e088304183','测试用户1',NULL,'13800138002',NULL,0,0,'2026-04-17 22:37:51'),(3,'newuser','a8092864162c2152516814e088304183','newuser',NULL,'13900139000',NULL,0,0,'2026-04-17 22:39:34'),(4,'unifieduser','a8092864162c2152516814e088304183','finalNickname','finalAvatarUrl','13700137000',NULL,0,0,'2026-04-17 23:38:53'),(5,'kkkkkk','bd76572ff277a831641f18ed8dbf34e2','kkkkkk',NULL,'13981264252',NULL,0,0,'2026-04-19 10:30:44'),(6,'王麻子','753810b8b71ac13b88b13e51a8bb3638','王麻子',NULL,'16325263523',NULL,1,0,'2026-04-19 15:35:30'),(7,'111','a8092864162c2152516814e088304183','111',NULL,'16325256352',NULL,0,0,'2026-04-28 09:42:36'),(8,'lll','753810b8b71ac13b88b13e51a8bb3638','lll',NULL,'15236366526',NULL,0,0,'2026-04-28 10:38:38'),(9,'test1','6931b418a9318703b5814b60c2ad9c04','test1','/api/uploads/avatars/ff11b337-25bd-4f75-8228-e3fadeb1bbaa.png','15632030252',NULL,0,60,'2026-05-25 09:49:02'),(10,'newuser2025','de6443cecf408ac6beefced5eadf2a0d','???2025',NULL,'',NULL,0,0,'2026-05-25 10:42:42'),(11,'test2','6931b418a9318703b5814b60c2ad9c04','test2','/api/uploads/avatars/145e9945-b251-47b2-84ca-d345f645a788.png','15369526852',NULL,0,0,'2026-05-25 10:44:11'),(12,'campususer001','38af3e1058b00b89bb00ee4847837807','????',NULL,'15800158000',NULL,0,0,'2026-05-30 14:54:09'),(13,'test4','6931b418a9318703b5814b60c2ad9c04','test4',NULL,'16359622562',NULL,0,0,'2026-06-01 10:23:11'),(15,'test5','6931b418a9318703b5814b60c2ad9c04','test5',NULL,'15636526523',NULL,0,0,'2026-06-01 10:59:42'),(16,'onekk','6931b418a9318703b5814b60c2ad9c04','kk',NULL,'13981264186','3462828189@qq.com',0,0,'2026-06-02 15:23:04'),(17,'lrq','7ddab3e3fa6549a05ea481269a8fcf7d','刘睿卿',NULL,'15709569049','3541300378@qq.com',0,0,'2026-06-02 15:37:30');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-02 18:34:43
