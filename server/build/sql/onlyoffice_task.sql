-- ----------------------------
-- OnlyOffice 文档转换任务表
-- ----------------------------
DROP TABLE IF EXISTS `infra_onlyoffice_task`;
CREATE TABLE `infra_onlyoffice_task` (
    `id` bigint NOT NULL COMMENT '任务 ID',
    `task_no` varchar(64) NOT NULL COMMENT '任务编号（用于外部查询，UUID 或雪花算法）',
    `source_url` varchar(512) NOT NULL COMMENT '源文件 URL',
    `source_file_name` varchar(256) DEFAULT NULL COMMENT '源文件名称',
    `source_file_size` bigint DEFAULT NULL COMMENT '源文件大小（字节）',
    `target_format` varchar(32) DEFAULT 'png' COMMENT '目标格式（png, jpg, pdf 等）',
    `status` tinyint NOT NULL DEFAULT '0' COMMENT '转换状态（0-待处理 1-处理中 2-成功 3-失败 4-已过期）',
    `only_office_key` varchar(64) DEFAULT NULL COMMENT 'OnlyOffice 转换 Key（用于查询转换状态）',
    `result_urls` text COMMENT '转换结果 URL（JSON 格式，多页时使用逗号分隔）',
    `total_pages` int DEFAULT '0' COMMENT '总页数',
    `error_msg` varchar(1024) DEFAULT NULL COMMENT '错误消息',
    `retry_count` int DEFAULT '0' COMMENT '重试次数',
    `last_check_time` datetime DEFAULT NULL COMMENT '最后检查时间',
    `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
    `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_no` (`task_no`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OnlyOffice 文档转换任务表';
