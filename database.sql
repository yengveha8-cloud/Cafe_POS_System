CREATE DATABASE  IF NOT EXISTS `cafe_pos` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `cafe_pos`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: cafe_pos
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
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `category_id` int NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) NOT NULL,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `category_name` (`category_name`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'Coffee'),(2,'Milk Tea'),(3,'Smoothie'),(4,'Soft Drink');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_details`
--

DROP TABLE IF EXISTS `order_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_details` (
  `detail_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `product_id` int DEFAULT NULL,
  `product_name` varchar(100) NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `quantity` int NOT NULL,
  PRIMARY KEY (`detail_id`),
  KEY `order_id` (`order_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `order_details_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `order_details_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE SET NULL,
  CONSTRAINT `order_details_chk_1` CHECK ((`quantity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_details`
--

LOCK TABLES `order_details` WRITE;
/*!40000 ALTER TABLE `order_details` DISABLE KEYS */;
INSERT INTO `order_details` VALUES (1,1,1,'Americano',2.00,1),(2,1,2,'Iced Latte',2.50,1),(3,2,4,'Matcha Milk Tea',2.75,1),(4,2,6,'Lemon Smoothie',2.50,1),(5,3,1,'Americano',2.00,2),(6,4,1,'Americano',2.00,2),(7,4,5,'Brown Sugar Milk Tea',2.75,1),(8,5,1,'Americano',2.00,2),(9,5,5,'Brown Sugar Milk Tea',2.75,1),(10,5,2,'Iced Latte',2.50,1),(11,6,2,'Iced Latte',2.50,1),(12,6,3,'Cappuccino',2.50,1),(13,7,1,'Americano',2.00,1),(14,8,4,'Matcha Milk Tea',2.75,1),(15,8,1,'Americano',2.00,1),(16,9,3,'Cappuccino',2.50,1),(17,9,7,'Passion Soda',3.00,1),(18,9,4,'Matcha Milk Tea',2.75,1),(19,10,6,'Lemon Smoothie',2.50,2),(20,10,4,'Matcha Milk Tea',2.75,2),(21,10,3,'Cappuccino',2.50,2),(22,11,5,'Brown Sugar Milk Tea',2.75,1),(23,11,6,'Lemon Smoothie',2.50,1),(24,11,4,'Matcha Milk Tea',2.75,1),(25,11,2,'Iced Latte',2.50,2),(26,12,1,'Americano',2.00,1),(27,12,6,'Lemon Smoothie',2.50,1),(28,12,4,'Matcha Milk Tea',2.75,1),(29,13,1,'Americano',2.00,1),(30,13,5,'Brown Sugar Milk Tea',2.75,1),(31,13,3,'Cappuccino',2.50,1),(32,13,4,'Matcha Milk Tea',2.75,1),(33,13,6,'Lemon Smoothie',2.50,4),(34,14,6,'Lemon Smoothie',2.50,1),(35,14,4,'Matcha Milk Tea',2.75,1),(36,15,7,'Passion Soda',3.00,1),(37,15,6,'Lemon Smoothie',2.50,1),(38,15,4,'Matcha Milk Tea',2.75,1),(39,16,1,'Americano',2.00,1),(40,16,5,'Brown Sugar Milk Tea',2.75,1),(41,16,3,'Cappuccino',2.50,1),(42,16,4,'Matcha Milk Tea',2.75,1),(43,17,1,'Americano',2.00,1),(44,17,5,'Brown Sugar Milk Tea',2.75,1);
/*!40000 ALTER TABLE `order_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `order_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `total_amount` decimal(10,2) NOT NULL,
  `cash_received` decimal(10,2) NOT NULL,
  `change_amount` decimal(10,2) NOT NULL,
  PRIMARY KEY (`order_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,2,'2026-11-12 09:27:01',4.50,5.00,0.50),(2,2,'2026-11-12 09:27:01',5.25,10.00,4.75),(3,2,'2026-11-13 13:00:24',4.00,5.00,1.00),(4,2,'2026-11-13 13:34:39',6.75,20.00,13.25),(5,2,'2026-11-14 04:03:51',9.25,10.00,0.75),(6,2,'2026-11-14 04:04:42',5.00,5.00,0.00),(7,2,'2026-11-14 04:09:56',2.00,5.00,3.00),(8,1,'2026-11-15 07:07:24',4.75,5.00,0.25),(9,1,'2026-11-15 07:38:34',8.25,10.00,1.75),(10,2,'2026-11-16 06:06:47',15.50,15.50,0.00),(11,1,'2026-11-16 06:08:57',13.00,20.00,7.00),(12,2,'2026-11-16 06:10:52',7.25,10.00,2.75),(13,1,'2026-11-16 10:37:36',20.00,20.00,0.00),(14,2,'2026-11-16 10:39:40',5.25,10.00,4.75),(15,1,'2026-11-17 03:04:28',8.25,10.00,1.75),(16,1,'2026-11-17 11:20:26',10.00,10.00,0.00),(17,2,'2026-11-17 11:21:37',4.75,5.00,0.25);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `product_id` int NOT NULL AUTO_INCREMENT,
  `product_name` varchar(100) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `category_id` int DEFAULT NULL,
  `image_path` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`product_id`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`) ON DELETE SET NULL,
  CONSTRAINT `products_chk_1` CHECK ((`price` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'Americano',2.00,1,'product_1794730069840.jpg'),(2,'Iced Latte',2.50,1,'product_1794730228293.jpg'),(3,'Cappuccino',2.50,1,'product_1794730203814.jpg'),(4,'Matcha Milk Tea',2.75,2,'product_1794730270390.jpg'),(5,'Brown Sugar Milk Tea',2.75,2,'product_1794730177120.jpg'),(6,'Lemon Smoothie',2.50,3,'product_1794730251208.jpg'),(7,'Passion Soda',3.00,4,'product_1794730294847.jpg');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `salt` varchar(32) NOT NULL,
  `password_hash` varchar(64) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `role` enum('ADMIN','CASHIER') NOT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','x7Kp2Qa9','9cf17d64b3736f3f870cda9442e916d72d363c18e79fc750bff60a024d75f803','Administrator','ADMIN'),(2,'cashier','m4Zt8Rb1','caeca604d0e6f45b0dce49fb32ffad3875f109cd64dcb5c7c92bb1506e3b738a','Cashier One','CASHIER');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-29 13:46:48
