-- MySQL dump 10.13  Distrib 8.0.22, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: taskflow
-- ------------------------------------------------------
-- Server version	8.0.22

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
-- Current Database: `taskflow`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `taskflow` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `taskflow`;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '账号',
  `password` varchar(100) NOT NULL COMMENT '加密后的密码',
  `nickname` varchar(50) NOT NULL COMMENT '昵称',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `status` tinyint DEFAULT '1' COMMENT '状态：1启用 0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tf_artifact`
--

DROP TABLE IF EXISTS `tf_artifact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_artifact` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `artifact_name` varchar(100) NOT NULL COMMENT '工件名称',
  `artifact_type` varchar(50) DEFAULT NULL COMMENT '工件类型：文件/链接/文本',
  `content` text COMMENT '内容或者文件地址',
  `task_id` bigint NOT NULL COMMENT '所属任务',
  `create_user_id` bigint NOT NULL COMMENT '上传人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `task_id` (`task_id`),
  KEY `create_user_id` (`create_user_id`),
  CONSTRAINT `tf_artifact_ibfk_1` FOREIGN KEY (`task_id`) REFERENCES `tf_task` (`id`),
  CONSTRAINT `tf_artifact_ibfk_2` FOREIGN KEY (`create_user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tf_artifact`
--

LOCK TABLES `tf_artifact` WRITE;
/*!40000 ALTER TABLE `tf_artifact` DISABLE KEYS */;
/*!40000 ALTER TABLE `tf_artifact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tf_group`
--

DROP TABLE IF EXISTS `tf_group`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_group` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `group_name` varchar(100) NOT NULL COMMENT '组名称',
  `description` varchar(255) DEFAULT NULL COMMENT '组描述',
  `create_user_id` bigint NOT NULL COMMENT '创建人id',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `create_user_id` (`create_user_id`),
  CONSTRAINT `tf_group_ibfk_1` FOREIGN KEY (`create_user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tf_group`
--

LOCK TABLES `tf_group` WRITE;
/*!40000 ALTER TABLE `tf_group` DISABLE KEYS */;
/*!40000 ALTER TABLE `tf_group` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tf_task`
--

DROP TABLE IF EXISTS `tf_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_name` varchar(100) NOT NULL COMMENT '任务名称',
  `description` text COMMENT '任务详情',
  `priority` tinyint DEFAULT '2' COMMENT '优先级：1高 2中 3低',
  `status` tinyint DEFAULT '0' COMMENT '状态：0待办 1进行中 2已完成 3取消',
  `deadline` datetime DEFAULT NULL COMMENT '截止时间',
  `create_user_id` bigint NOT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `create_user_id` (`create_user_id`),
  CONSTRAINT `tf_task_ibfk_1` FOREIGN KEY (`create_user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tf_task`
--

LOCK TABLES `tf_task` WRITE;
/*!40000 ALTER TABLE `tf_task` DISABLE KEYS */;
/*!40000 ALTER TABLE `tf_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tf_task_group_rel`
--

DROP TABLE IF EXISTS `tf_task_group_rel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tf_task_group_rel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_id` bigint NOT NULL,
  `group_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_group` (`task_id`,`group_id`),
  KEY `group_id` (`group_id`),
  CONSTRAINT `tf_task_group_rel_ibfk_1` FOREIGN KEY (`task_id`) REFERENCES `tf_task` (`id`),
  CONSTRAINT `tf_task_group_rel_ibfk_2` FOREIGN KEY (`group_id`) REFERENCES `tf_group` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tf_task_group_rel`
--

LOCK TABLES `tf_task_group_rel` WRITE;
/*!40000 ALTER TABLE `tf_task_group_rel` DISABLE KEYS */;
/*!40000 ALTER TABLE `tf_task_group_rel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'taskflow'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-10-29 19:26:15
