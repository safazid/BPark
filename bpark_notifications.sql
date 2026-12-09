-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: bpark
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `notification_id` int NOT NULL AUTO_INCREMENT,
  `subscriber_code` int DEFAULT NULL,
  `message` text COLLATE utf8mb4_unicode_ci,
  `sent_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  KEY `subscriber_code` (`subscriber_code`),
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`subscriber_code`) REFERENCES `subscribers` (`subscriber_code`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (6,1007,'⚠️ Your reservation was cancelled due to late arrival.','2025-06-24 03:16:22'),(7,1005,'retrieved on time','2025-06-25 20:20:25'),(8,1005,'Delivered via subscription','2025-06-25 20:20:58'),(9,1005,'Extension of parking time by 60 minutes.','2025-06-25 23:29:29'),(10,1005,'retrieved on time','2025-06-26 00:24:13'),(11,1002,'Auto delivery via code','2025-06-26 02:51:02'),(12,1002,'Extension of parking time by 75 minutes.','2025-06-26 02:52:24'),(13,1002,'Extension of parking time by 75 minutes.','2025-06-26 02:52:36'),(14,1002,'retrieval late','2025-06-26 15:52:26'),(15,1001,'Delivered via subscription','2025-06-26 16:57:12'),(16,1001,'Extension of parking time by 240 minutes.','2025-06-26 16:57:39'),(17,1001,'retrieval late','2025-06-26 23:13:26'),(18,1009,'Auto delivery via code','2025-06-27 02:40:17'),(19,1005,'Delivered via subscription','2025-06-27 02:45:15'),(20,1005,'Extension of parking time by 15 minutes.','2025-06-27 02:53:08'),(21,1009,'retrieval late','2025-06-27 02:56:45'),(22,1009,'retrieval late','2025-06-27 02:57:37'),(23,1002,'retrieval late','2025-06-27 03:25:18'),(24,1005,'retrieval late','2025-06-27 07:06:20'),(25,1001,'retrieval late','2025-06-28 01:42:44'),(26,1011,'Auto delivery via code','2025-06-28 03:25:39'),(27,1011,'Extension of parking time by 15 minutes.','2025-06-28 03:26:53'),(28,1011,'retrieval late','2025-06-28 07:12:06'),(29,1001,'⚠️ Your reservation was cancelled due to late arrival.','2025-06-29 22:17:37'),(30,1001,'⚠️ Your reservation was cancelled due to late arrival.','2025-06-29 22:20:28'),(31,1005,'retrieval late','2025-06-29 22:41:30'),(32,1011,'Extension of parking time by 12 minutes.','2025-06-29 22:42:06'),(33,1011,'retrieval late','2025-06-29 22:42:23'),(34,1009,'Auto delivery via code','2025-06-29 22:55:02'),(35,1009,'Extension of parking time by 100 minutes.','2025-06-29 23:30:05');
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-06-29 23:44:14
