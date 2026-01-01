-- 配对主表（保持不变）
DROP TABLE IF EXISTS `t_device_pairing_group`;
CREATE TABLE `t_device_pairing_group` (
  `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '配对流程ID',
  `master_device_id` VARCHAR(64)     NOT NULL               COMMENT '主设备序列号',
  `pairing_code`     CHAR(6)         NOT NULL               COMMENT '配对码，全局唯一',
  `status`           TINYINT(1)      NOT NULL DEFAULT 1     COMMENT '1=已绑定，0=已解绑',
  `bind_time`        TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
  `unbind_time`      TIMESTAMP        NULL                   COMMENT '解绑时间',
  `created_by`       VARCHAR(64)     NOT NULL DEFAULT ''    COMMENT '创建人',
  `updated_by`       VARCHAR(64)     NOT NULL DEFAULT ''    COMMENT '更新人',
  `create_time`      TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  `update_time`      TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP
      ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pairing_code` (`pairing_code`),
  KEY `idx_master_device` (`master_device_id`),
  KEY `idx_master_status` (`master_device_id`, `status`)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='配对主设备表';

-- 配对明细表
DROP TABLE IF EXISTS `t_device_pairing_detail`;
CREATE TABLE `t_device_pairing_detail` (
   `id`               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '明细ID',
   `group_id`         BIGINT UNSIGNED NOT NULL               COMMENT '关联配对流程ID（不设外键）',
   `slave_device_id`  VARCHAR(64)     NOT NULL               COMMENT '从设备序列号',
   `status`           TINYINT(1)      NOT NULL DEFAULT 1     COMMENT '1=已绑定，0=已解绑',
   `bind_time`        TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
   `unbind_time`      TIMESTAMP        NULL                   COMMENT '解绑时间',
   PRIMARY KEY (`id`),
-- 保证同一流程里同一从机不重复
   UNIQUE KEY `uk_group_slave` (`group_id`, `slave_device_id`),
-- 支持按流程+状态过滤
   KEY `idx_group_status` (`group_id`, `status`),
-- 支持快速查该流程所有明细
   KEY `idx_group_id` (`group_id`),
-- 支持按从机+状态查询是否已绑定
   KEY `idx_slave_status` (`slave_device_id`, `status`),
   KEY `idx_slave_device` (`slave_device_id`)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='配对明细表';