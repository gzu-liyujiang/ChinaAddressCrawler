-- --------------------------------------------------------
-- 主机:                           127.0.0.1
-- 服务器版本:                        5.7.26 - MySQL Community Server (GPL)
-- 服务器操作系统:                      Win64
-- HeidiSQL 版本:                  12.8.0.6908
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

-- 导出  表 region_mca 结构
DROP TABLE IF EXISTS `region_mca`;
CREATE TABLE IF NOT EXISTS `region_mca` (
  `code` varchar(6) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '区划代码',
  `parent_code` varchar(6) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '父级区代码',
  `name` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '区划名称',
  `level` tinyint(1) NOT NULL DEFAULT '0' COMMENT '区划级别',
  `longitude` decimal(10,6) NOT NULL DEFAULT '0.000000' COMMENT '经度',
  `latitude` decimal(10,6) NOT NULL DEFAULT '0.000000' COMMENT '纬度',
  `version` varchar(4) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '数据版本',
  `enabled` bit(1) NOT NULL DEFAULT b'1' COMMENT '开关',
  PRIMARY KEY (`code`),
  UNIQUE KEY `region_mca_code` (`code`) USING BTREE,
  KEY `region_mca_parent_code` (`parent_code`) USING BTREE,
  KEY `region_mca_location` (`longitude`,`latitude`) USING BTREE,
  KEY `region_mca_enabled` (`enabled`) USING BTREE,
  KEY `region_mca_version` (`version`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行政区划表';

-- 数据导出被取消选择。

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
