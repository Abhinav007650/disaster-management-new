CREATE DATABASE  IF NOT EXISTS `disaster_management` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `disaster_management`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: disaster_management
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `relief_camps`
--

DROP TABLE IF EXISTS `relief_camps`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `relief_camps` (
  `camp_id` int NOT NULL AUTO_INCREMENT,
  `camp_name` varchar(100) NOT NULL,
  `location` varchar(150) NOT NULL,
  `total_capacity` int NOT NULL,
  `current_occupancy` int DEFAULT '0',
  `contact_person` varchar(100) DEFAULT NULL,
  `contact_phone` varchar(20) DEFAULT NULL,
  `facilities` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`camp_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `relief_camps`
--

LOCK TABLES `relief_camps` WRITE;
/*!40000 ALTER TABLE `relief_camps` DISABLE KEYS */;
INSERT INTO `relief_camps` VALUES (1,'Central High School Camp','Zone 1 - North District',250,45,'Anil Kumar','9123456780','Drinking Water, Medical Aid, Food Supply, Electricity'),(2,'Community Center Shelter','Zone 3 - East District',150,110,'Sunita Devi','9123456781','Food Supply, Blankets, Sanitation');
/*!40000 ALTER TABLE `relief_camps` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rescue_requests`
--

DROP TABLE IF EXISTS `rescue_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rescue_requests` (
  `request_id` int NOT NULL AUTO_INCREMENT,
  `person_name` varchar(100) NOT NULL,
  `location` varchar(150) NOT NULL,
  `emergency_type` varchar(50) NOT NULL,
  `priority` int NOT NULL DEFAULT '3',
  `description` text,
  `status` varchar(30) NOT NULL DEFAULT 'Pending',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `team_id` int DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  PRIMARY KEY (`request_id`),
  KEY `fk_rescue_team` (`team_id`),
  CONSTRAINT `fk_rescue_team` FOREIGN KEY (`team_id`) REFERENCES `rescue_teams` (`team_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rescue_requests`
--

LOCK TABLES `rescue_requests` WRITE;
/*!40000 ALTER TABLE `rescue_requests` DISABLE KEYS */;
INSERT INTO `rescue_requests` VALUES (2,'adish','kasargod','Fire',1,'vegam vaada makkale,help me','Pending','2026-10-30 03:01:26',NULL,NULL,NULL),(3,'devanjana','srtdd','Building Collapse',1,'help me','In Progress','2026-10-30 05:39:02',NULL,NULL,NULL),(5,'abhi','varkala','Flood Trapped (Requires Boat)',1,'help me fast','Completed','2026-10-30 13:53:54',3,NULL,NULL),(6,'abhinav','karunagappally','Medical Emergency / Critical Injury',2,'help me immediately','In Progress','2026-10-30 15:46:54',2,4.3216,8.7658),(8,'bijina','kerala','Medical Emergency / Critical Injury',2,'emergency','Completed','2026-10-31 03:59:04',6,NULL,NULL),(9,'PONNU','GPS (9.3435, 5.7890)','Medical Emergency / Critical Injury',1,'HELP ME','In Progress','2026-10-31 15:11:25',3,9.3435,5.789);
/*!40000 ALTER TABLE `rescue_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rescue_teams`
--

DROP TABLE IF EXISTS `rescue_teams`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rescue_teams` (
  `team_id` int NOT NULL AUTO_INCREMENT,
  `team_name` varchar(100) NOT NULL,
  `team_leader` varchar(100) DEFAULT NULL,
  `contact_number` varchar(20) DEFAULT NULL,
  `availability` varchar(30) DEFAULT 'Available',
  `team_type` varchar(50) DEFAULT 'Ground Rescue',
  PRIMARY KEY (`team_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rescue_teams`
--

LOCK TABLES `rescue_teams` WRITE;
/*!40000 ALTER TABLE `rescue_teams` DISABLE KEYS */;
INSERT INTO `rescue_teams` VALUES (1,'Alpha Water Rescue','Capt. Rajesh Rao','9876543210','Available','Boat Rescue'),(2,'Rapid Medical Unit 1','Dr. Sneha Verma','9876543211','Busy','Medical Unit'),(3,'National Ground Force','Maj. Vikram Singh','9876543212','Busy','Ground Rescue'),(4,'alpha','ffewf','','Available','Medical Unit'),(5,'ftyaewr','123456789','','Available','Medical Unit'),(6,'beta','abu','1234567890','Available','Boat Rescue');
/*!40000 ALTER TABLE `rescue_teams` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `resources`
--

DROP TABLE IF EXISTS `resources`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `resources` (
  `resource_id` int NOT NULL AUTO_INCREMENT,
  `camp_id` int DEFAULT NULL,
  `item_name` varchar(100) NOT NULL,
  `category` varchar(50) NOT NULL,
  `quantity` int NOT NULL,
  `unit` varchar(20) NOT NULL,
  `min_threshold` int DEFAULT '10',
  `last_updated` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`resource_id`),
  KEY `camp_id` (`camp_id`),
  CONSTRAINT `resources_ibfk_1` FOREIGN KEY (`camp_id`) REFERENCES `relief_camps` (`camp_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `resources`
--

LOCK TABLES `resources` WRITE;
/*!40000 ALTER TABLE `resources` DISABLE KEYS */;
INSERT INTO `resources` VALUES (1,1,'Drinking Water Packets (1L)','Water',500,'Packets',100,'2026-10-30 13:47:51'),(2,1,'Dry Ration Food Kits','Food',200,'Kits',50,'2026-10-30 13:47:51'),(3,1,'First Aid Kits & Antibiotics','Medicine',40,'Kits',15,'2026-10-30 13:47:51'),(4,1,'Thermal Blankets','Shelter/Blankets',120,'Pieces',30,'2026-10-30 13:47:51'),(5,2,'Drinking Water Packets (1L)','Water',80,'Packets',100,'2026-10-30 13:47:51'),(6,2,'Dry Ration Food Kits','Food',25,'Kits',50,'2026-10-30 13:47:51'),(7,2,'Thermal Blankets','Shelter/Blankets',50,'Pieces',40,'2026-10-30 13:47:51'),(8,1,'rice','Food',40,'Packets',30,'2026-10-31 06:03:55');
/*!40000 ALTER TABLE `resources` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-15 19:11:31
