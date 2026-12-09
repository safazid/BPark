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
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservations`
--

LOCK TABLES `reservations` WRITE;
/*!40000 ALTER TABLE `reservations` DISABLE KEYS */;
INSERT INTO `reservations` VALUES (2,1002,'2025-06-24 02:05:00','R10002','approved',2,240),(10,1009,'2025-06-25 11:15:00','R62692','approved',1,135),(11,1009,'2025-06-26 05:30:00','R12422','approved',1,135),(12,1009,'2025-06-27 02:15:00','R80902','approved',2,150),(13,1001,'2025-06-25 03:30:00','R76525','cancelled',NULL,135),(14,1001,'2025-06-25 05:30:00','R92082','approved',1,150),(15,1001,'2025-06-27 05:30:00','R28960','approved',3,75),(16,1008,'2025-06-27 12:30:00','R44237','approved',2,210),(18,1009,'2025-06-28 18:45:00','R56624','cancelled',NULL,135),(19,1001,'2025-06-29 06:30:00','R43737','cancelled',NULL,150),(20,1008,'2025-06-29 02:30:00','R22158','approved',NULL,195),(21,1002,'2025-06-30 03:45:00','R42327','approved',4,180),(22,1009,'2025-06-30 03:15:00','R72847','approved',2,15),(23,1007,'2025-06-29 07:30:00','R7879','cancelled',NULL,240),(24,1011,'2025-06-28 06:15:00','R78631','approved',6,210),(25,1009,'2025-06-28 01:15:00','R99628','cancelled',NULL,75),(26,1012,'2025-06-29 02:15:00','R40149','cancelled',NULL,150),(27,1012,'2025-06-29 22:10:00','R63588','cancelled',NULL,60),(28,1009,'2025-06-29 22:45:00','R58797','approved',1,210),(29,1004,'2025-06-29 22:30:00','R23788','cancelled',2,135),(30,1004,'2025-06-30 03:15:00','R38203','pending',2,135),(33,1006,'2025-06-30 23:15:00','R84687','pending',3,75);
/*!40000 ALTER TABLE `reservations` ENABLE KEYS */;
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
