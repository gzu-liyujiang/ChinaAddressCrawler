DROP TABLE IF EXISTS `china_region_mca`;
CREATE TABLE IF NOT EXISTS `china_region_mca`
(
    `code`        varchar(6) COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '区划代码',
    `parent_code` varchar(6) COLLATE utf8mb4_unicode_ci           DEFAULT NULL COMMENT '父级区代码',
    `name`        varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '区划名称',
    `level`       tinyint(1)                             NOT NULL DEFAULT '0' COMMENT '区划级别',
    `version`     varchar(4) COLLATE utf8mb4_unicode_ci           DEFAULT '' COMMENT '数据版本',
    `enabled`     bit(1)                                 NOT NULL DEFAULT b'1' COMMENT '开关',
    PRIMARY KEY (`code`),
    UNIQUE KEY `china_region_mca_code` (`code`) USING BTREE,
    KEY `china_region_mca_parent_code` (`parent_code`) USING BTREE,
    KEY `china_region_mca_enabled` (`enabled`) USING BTREE,
    KEY `china_region_mca_version` (`version`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='行政区划表';
