-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: bpark
-- ------------------------------------------------------
-- Server version	8.0.41
CREATE DATABASE IF NOT EXISTS bpark;
USE bpark;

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
-- Table structure for table `attendants`
--

DROP TABLE IF EXISTS `attendants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `attendants` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `attendants`
--

LOCK TABLES `attendants` WRITE;
/*!40000 ALTER TABLE `attendants` DISABLE KEYS */;
INSERT INTO `attendants` VALUES (1,'attendant1','pass123'),(2,'huda_salem','huda2024');
/*!40000 ALTER TABLE `attendants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `extensions`
--

DROP TABLE IF EXISTS `extensions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `extensions` (
  `extension_id` int NOT NULL AUTO_INCREMENT,
  `subscriber_code` int DEFAULT NULL,
  `original_event_id` int DEFAULT NULL,
  `extension_time` datetime DEFAULT NULL,
  `duration_in_minutes` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`extension_id`),
  KEY `subscriber_code` (`subscriber_code`),
  KEY `original_event_id` (`original_event_id`),
  CONSTRAINT `extensions_ibfk_1` FOREIGN KEY (`subscriber_code`) REFERENCES `subscribers` (`subscriber_code`),
  CONSTRAINT `extensions_ibfk_2` FOREIGN KEY (`original_event_id`) REFERENCES `parking_events` (`event_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `extensions`
--

LOCK TABLES `extensions` WRITE;
/*!40000 ALTER TABLE `extensions` DISABLE KEYS */;
INSERT INTO `extensions` VALUES (3,1009,19,'2025-06-24 03:46:02',15),(4,1009,24,'2025-06-24 08:08:18',60),(5,1005,40,'2025-06-26 01:20:58',60),(6,1002,41,'2025-06-26 07:06:03',75),(7,1002,41,'2025-06-26 08:21:03',75),(8,1001,42,'2025-06-26 23:12:12',240),(9,1005,45,'2025-06-27 05:15:16',15),(10,1011,46,'2025-06-28 07:10:40',15),(11,1011,46,'2025-06-28 07:22:40',12),(12,1009,47,'2025-06-30 04:05:03',100);
/*!40000 ALTER TABLE `extensions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `managers`
--

DROP TABLE IF EXISTS `managers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `managers` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `managers`
--

LOCK TABLES `managers` WRITE;
/*!40000 ALTER TABLE `managers` DISABLE KEYS */;
INSERT INTO `managers` VALUES (1,'admin1','admin123'),(2,'nabil_manager','nb2024');
/*!40000 ALTER TABLE `managers` ENABLE KEYS */;
UNLOCK TABLES;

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
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (6,1007,'⚠️ Your reservation was cancelled due to late arrival.','2025-06-24 03:16:22'),(7,1005,'retrieved on time','2025-06-25 20:20:25'),(8,1005,'Delivered via subscription','2025-06-25 20:20:58'),(9,1005,'Extension of parking time by 60 minutes.','2025-06-25 23:29:29'),(10,1005,'retrieved on time','2025-06-26 00:24:13'),(11,1002,'Auto delivery via code','2025-06-26 02:51:02'),(12,1002,'Extension of parking time by 75 minutes.','2025-06-26 02:52:24'),(13,1002,'Extension of parking time by 75 minutes.','2025-06-26 02:52:36'),(14,1002,'retrieval late','2025-06-26 15:52:26'),(15,1001,'Delivered via subscription','2025-06-26 16:57:12'),(16,1001,'Extension of parking time by 240 minutes.','2025-06-26 16:57:39'),(17,1001,'retrieval late','2025-06-26 23:13:26'),(18,1009,'Auto delivery via code','2025-06-27 02:40:17'),(19,1005,'Delivered via subscription','2025-06-27 02:45:15'),(20,1005,'Extension of parking time by 15 minutes.','2025-06-27 02:53:08'),(21,1009,'retrieval late','2025-06-27 02:56:45'),(22,1009,'retrieval late','2025-06-27 02:57:37'),(23,1002,'retrieval late','2025-06-27 03:25:18'),(24,1005,'retrieval late','2025-06-27 07:06:20'),(25,1001,'retrieval late','2025-06-28 01:42:44'),(26,1011,'Auto delivery via code','2025-06-28 03:25:39'),(27,1011,'Extension of parking time by 15 minutes.','2025-06-28 03:26:53'),(28,1011,'retrieval late','2025-06-28 07:12:06'),(29,1001,'⚠️ Your reservation was cancelled due to late arrival.','2025-06-29 22:17:37'),(30,1001,'⚠️ Your reservation was cancelled due to late arrival.','2025-06-29 22:20:28'),(31,1005,'retrieval late','2025-06-29 22:41:30'),(32,1011,'Extension of parking time by 12 minutes.','2025-06-29 22:42:06'),(33,1011,'retrieval late','2025-06-29 22:42:23'),(34,1009,'Auto delivery via code','2025-06-29 22:55:02'),(35,1009,'Extension of parking time by 100 minutes.','2025-06-29 23:30:05'),(36,1009,'retrieval late','2025-06-30 16:26:20'),(37,1009,'retrieval late','2025-06-30 16:39:10');
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `parking_events`
--

DROP TABLE IF EXISTS `parking_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `parking_events` (
  `event_id` int NOT NULL AUTO_INCREMENT,
  `parking_code` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `subscriber_code` int DEFAULT NULL,
  `spot_id` int DEFAULT NULL,
  `event_type` enum('delivery','retrieval','late_exit') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `event_time` datetime DEFAULT NULL,
  `notes` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`event_id`),
  KEY `subscriber_code` (`subscriber_code`),
  KEY `spot_id` (`spot_id`),
  CONSTRAINT `parking_events_ibfk_1` FOREIGN KEY (`subscriber_code`) REFERENCES `subscribers` (`subscriber_code`),
  CONSTRAINT `parking_events_ibfk_2` FOREIGN KEY (`spot_id`) REFERENCES `parking_spaces` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=48 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `parking_events`
--

LOCK TABLES `parking_events` WRITE;
/*!40000 ALTER TABLE `parking_events` DISABLE KEYS */;
INSERT INTO `parking_events` VALUES (17,'P25772',1002,2,'retrieval','2025-06-24 03:21:25','2025-06-24 03:21:25','2025-06-24 02:10:34','retrieved on time'),(19,'P2477',1009,2,'retrieval','2025-06-24 03:39:38','2025-06-24 03:39:38','2025-06-24 03:30:02','retrieved on time'),(20,'P34120',1003,7,'retrieval','2025-06-24 03:59:50','2025-06-24 03:59:50','2025-06-24 02:43:54','retrieved on time'),(21,'P45701',1004,9,'retrieval','2025-06-24 04:02:55','2025-06-24 04:02:55','2025-06-24 02:50:46','retrieved on time'),(24,'P74711',1009,1,'retrieval','2025-06-24 05:00:32','2025-06-24 05:00:32','2025-06-24 04:53:18','retrieved on time'),(27,'P50232',1009,1,'retrieval','2025-06-24 05:31:59','2025-06-24 05:31:59','2025-06-24 05:17:45','retrieved on time'),(28,'P19540',1009,2,'retrieval','2025-06-24 07:57:35','2025-06-24 07:57:35','2025-06-24 05:20:10','retrieval late'),(30,'P30157',1007,1,'retrieval','2025-06-24 17:22:42','2025-06-24 17:22:42','2025-06-24 17:20:30','retrieved on time'),(31,'P32933',1001,2,'retrieval','2025-06-24 18:50:33','2025-06-25 00:13:42','2025-06-24 18:50:33','retrieval late'),(32,'P55293',1001,1,'retrieval','2025-06-25 00:14:18','2025-06-25 18:21:13','2025-06-25 00:14:18','retrieval late'),(33,'P84693',1006,4,'retrieval','2025-06-25 04:23:05','2025-06-25 18:21:56','2025-06-25 04:23:05','retrieval late'),(34,'P82009',1008,2,'retrieval','2025-06-25 04:25:59','2025-06-25 18:22:44','2025-06-25 04:25:58','retrieval late'),(35,'P29876',1001,3,'retrieval','2025-06-25 18:47:46','2025-06-25 18:51:55','2025-06-25 18:47:45','retrieval late'),(36,'P80519',1005,3,'retrieval','2025-06-25 19:24:41','2025-06-25 19:25:54','2025-06-25 19:24:41','retrieved on time'),(37,'P76541',1005,3,'retrieval','2025-06-25 19:36:17','2025-06-25 19:41:15','2025-06-25 19:36:17','retrieved on time'),(38,'P96291',1005,3,'retrieval','2025-06-25 19:41:36','2025-06-25 20:06:51','2025-06-25 19:41:36','retrieved on time'),(39,'P50034',1005,3,'retrieval','2025-06-25 20:07:30','2025-06-25 20:20:25','2025-06-25 20:07:30','retrieved on time'),(40,'P58008',1005,3,'retrieval','2025-06-25 20:20:58','2025-06-26 00:24:13','2025-06-25 20:20:58','retrieved on time'),(41,'P5954',1002,4,'retrieval','2025-06-26 02:51:03','2025-06-27 03:25:18','2025-06-26 02:51:02','retrieval late'),(42,'P32260',1001,3,'retrieval','2025-06-26 16:57:12','2025-06-28 01:42:44','2025-06-26 16:57:12','retrieval late'),(44,'P65657',1009,2,'retrieval','2025-06-27 02:40:18','2025-06-27 02:57:37','2025-06-27 02:40:17','retrieval late'),(45,'P33113',1005,5,'retrieval','2025-06-27 02:45:16','2025-06-29 22:41:30','2025-06-27 02:45:15','retrieval late'),(46,'P99792',1011,6,'retrieval','2025-06-28 03:25:40','2025-06-29 22:42:23','2025-06-28 03:25:39','retrieval late'),(47,'P63435',1009,1,'retrieval','2025-06-29 22:55:03','2025-06-30 16:39:10','2025-06-29 22:55:02','retrieval late');
/*!40000 ALTER TABLE `parking_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `parking_spaces`
--

DROP TABLE IF EXISTS `parking_spaces`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `parking_spaces` (
  `id` int NOT NULL AUTO_INCREMENT,
  `status` enum('available','occupied') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `parking_spaces`
--

LOCK TABLES `parking_spaces` WRITE;
/*!40000 ALTER TABLE `parking_spaces` DISABLE KEYS */;
INSERT INTO `parking_spaces` VALUES (1,'available'),(2,'available'),(3,'occupied'),(4,'available'),(5,'available'),(6,'available'),(7,'available'),(8,'available'),(9,'available'),(10,'available');
/*!40000 ALTER TABLE `parking_spaces` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservations`
--

DROP TABLE IF EXISTS `reservations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reservations` (
  `reservation_id` int NOT NULL AUTO_INCREMENT,
  `subscriber_code` int NOT NULL,
  `reservation_datetime` datetime NOT NULL,
  `approval_code` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('pending','approved','cancelled') COLLATE utf8mb4_unicode_ci NOT NULL,
  `assigned_spot_id` int DEFAULT NULL,
  `duration_in_minutes` int NOT NULL,
  PRIMARY KEY (`reservation_id`),
  UNIQUE KEY `approval_code` (`approval_code`),
  KEY `subscriber_code` (`subscriber_code`),
  KEY `assigned_spot_id` (`assigned_spot_id`),
  CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`subscriber_code`) REFERENCES `subscribers` (`subscriber_code`),
  CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`assigned_spot_id`) REFERENCES `parking_spaces` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservations`
--

LOCK TABLES `reservations` WRITE;
/*!40000 ALTER TABLE `reservations` DISABLE KEYS */;
INSERT INTO `reservations` VALUES (2,1002,'2025-06-24 02:05:00','R10002','approved',2,240),(10,1009,'2025-06-25 11:15:00','R62692','approved',1,135),(11,1009,'2025-06-26 05:30:00','R12422','approved',1,135),(12,1009,'2025-06-27 02:15:00','R80902','approved',2,150),(13,1001,'2025-06-25 03:30:00','R76525','cancelled',NULL,135),(14,1001,'2025-06-25 05:30:00','R92082','approved',1,150),(15,1001,'2025-06-27 05:30:00','R28960','approved',3,75),(16,1008,'2025-06-27 12:30:00','R44237','approved',2,210),(18,1009,'2025-06-28 18:45:00','R56624','cancelled',NULL,135),(19,1001,'2025-06-29 06:30:00','R43737','cancelled',NULL,150),(20,1008,'2025-06-29 02:30:00','R22158','approved',NULL,195),(21,1002,'2025-06-30 03:45:00','R42327','approved',4,180),(22,1009,'2025-06-30 03:15:00','R72847','approved',2,15),(23,1007,'2025-06-29 07:30:00','R7879','cancelled',NULL,240),(24,1011,'2025-06-28 06:15:00','R78631','approved',6,210),(25,1009,'2025-06-28 01:15:00','R99628','cancelled',NULL,75),(26,1012,'2025-06-29 02:15:00','R40149','cancelled',NULL,150),(27,1012,'2025-06-29 22:10:00','R63588','cancelled',NULL,60),(28,1009,'2025-06-29 22:45:00','R58797','approved',1,210),(29,1004,'2025-06-29 22:30:00','R23788','cancelled',2,135),(30,1004,'2025-06-30 03:15:00','R38203','cancelled',2,135),(33,1006,'2025-06-30 23:15:00','R84687','pending',3,75),(34,1009,'2025-07-01 16:45:00','R41221','cancelled',NULL,75),(35,1012,'2025-07-01 16:45:00','R78434','cancelled',NULL,195),(36,1001,'2025-07-01 15:30:00','R56062','cancelled',NULL,135),(37,1004,'2025-07-01 14:30:00','R64377','cancelled',NULL,150),(38,1007,'2025-07-01 16:45:00','R56091','cancelled',NULL,225),(39,1002,'2025-07-01 17:15:00','R92769','cancelled',NULL,135),(40,1005,'2025-07-01 15:30:00','R79305','cancelled',NULL,240);
/*!40000 ALTER TABLE `reservations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subscribers`
--

DROP TABLE IF EXISTS `subscribers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subscribers` (
  `subscriber_code` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tagID` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`subscriber_code`)
) ENGINE=InnoDB AUTO_INCREMENT=1013 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subscribers`
--

LOCK TABLES `subscribers` WRITE;
/*!40000 ALTER TABLE `subscribers` DISABLE KEYS */;
INSERT INTO `subscribers` VALUES (1001,'ahmed99','ah123','0501234567','ahmed@gmail.com','A'),(1002,'sara_lee','sara123','0527654321','sara.lee@hotmail.com','I'),(1003,'moh_khalil','khalil123','0538888888','khalil.moh@outlook.com','D'),(1004,'dina.nasser','dina123','0544444555','dina.nasser@gmail.com','B'),(1005,'noor_hassan','noor22','0542223344','noor.hassan@gmail.com','F'),(1006,'khaled_s','ks111','0531112233','khaled.s@hotmail.com','C'),(1007,'lina_a','lina88','0523337788','lina.a@yahoo.com','E'),(1008,'tariq_b','tariq321','0508881122','tariq.b@outlook.com','J'),(1009,'safazid','safa123','0523214561','safa.zedan.2003@gmail.com','K'),(1010,'revhino','rev123','0521456358','revivohino@gmail.com','H'),(1011,'miriam_amoun','mr123','0545236987','miriamamoun@gmail.com','L'),(1012,'marwahzid','mrmr123','0516620075','marwahzid@example.com','M');
/*!40000 ALTER TABLE `subscribers` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-07-06 15:34:48
