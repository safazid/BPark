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
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-06-29 23:44:15
