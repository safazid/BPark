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
INSERT INTO `parking_events` VALUES (17,'P25772',1002,2,'retrieval','2025-06-24 03:21:25','2025-06-24 03:21:25','2025-06-24 02:10:34','retrieved on time'),(19,'P2477',1009,2,'retrieval','2025-06-24 03:39:38','2025-06-24 03:39:38','2025-06-24 03:30:02','retrieved on time'),(20,'P34120',1003,7,'retrieval','2025-06-24 03:59:50','2025-06-24 03:59:50','2025-06-24 02:43:54','retrieved on time'),(21,'P45701',1004,9,'retrieval','2025-06-24 04:02:55','2025-06-24 04:02:55','2025-06-24 02:50:46','retrieved on time'),(24,'P74711',1009,1,'retrieval','2025-06-24 05:00:32','2025-06-24 05:00:32','2025-06-24 04:53:18','retrieved on time'),(27,'P50232',1009,1,'retrieval','2025-06-24 05:31:59','2025-06-24 05:31:59','2025-06-24 05:17:45','retrieved on time'),(28,'P19540',1009,2,'retrieval','2025-06-24 07:57:35','2025-06-24 07:57:35','2025-06-24 05:20:10','retrieval late'),(30,'P30157',1007,1,'retrieval','2025-06-24 17:22:42','2025-06-24 17:22:42','2025-06-24 17:20:30','retrieved on time'),(31,'P32933',1001,2,'retrieval','2025-06-24 18:50:33','2025-06-25 00:13:42','2025-06-24 18:50:33','retrieval late'),(32,'P55293',1001,1,'retrieval','2025-06-25 00:14:18','2025-06-25 18:21:13','2025-06-25 00:14:18','retrieval late'),(33,'P84693',1006,4,'retrieval','2025-06-25 04:23:05','2025-06-25 18:21:56','2025-06-25 04:23:05','retrieval late'),(34,'P82009',1008,2,'retrieval','2025-06-25 04:25:59','2025-06-25 18:22:44','2025-06-25 04:25:58','retrieval late'),(35,'P29876',1001,3,'retrieval','2025-06-25 18:47:46','2025-06-25 18:51:55','2025-06-25 18:47:45','retrieval late'),(36,'P80519',1005,3,'retrieval','2025-06-25 19:24:41','2025-06-25 19:25:54','2025-06-25 19:24:41','retrieved on time'),(37,'P76541',1005,3,'retrieval','2025-06-25 19:36:17','2025-06-25 19:41:15','2025-06-25 19:36:17','retrieved on time'),(38,'P96291',1005,3,'retrieval','2025-06-25 19:41:36','2025-06-25 20:06:51','2025-06-25 19:41:36','retrieved on time'),(39,'P50034',1005,3,'retrieval','2025-06-25 20:07:30','2025-06-25 20:20:25','2025-06-25 20:07:30','retrieved on time'),(40,'P58008',1005,3,'retrieval','2025-06-25 20:20:58','2025-06-26 00:24:13','2025-06-25 20:20:58','retrieved on time'),(41,'P5954',1002,4,'retrieval','2025-06-26 02:51:03','2025-06-27 03:25:18','2025-06-26 02:51:02','retrieval late'),(42,'P32260',1001,3,'retrieval','2025-06-26 16:57:12','2025-06-28 01:42:44','2025-06-26 16:57:12','retrieval late'),(44,'P65657',1009,2,'retrieval','2025-06-27 02:40:18','2025-06-27 02:57:37','2025-06-27 02:40:17','retrieval late'),(45,'P33113',1005,5,'retrieval','2025-06-27 02:45:16','2025-06-29 22:41:30','2025-06-27 02:45:15','retrieval late'),(46,'P99792',1011,6,'retrieval','2025-06-28 03:25:40','2025-06-29 22:42:23','2025-06-28 03:25:39','retrieval late'),(47,'P63435',1009,1,'delivery','2025-06-29 22:55:03','2025-06-30 04:05:03','2025-06-29 22:55:02','Auto delivery via code');
/*!40000 ALTER TABLE `parking_events` ENABLE KEYS */;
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
