CREATE TABLE `lottery_campaign` (
`id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主鍵',
`name` VARCHAR(64) NOT NULL COMMENT '抽獎活動名稱',
`remaining_draw_quota` INT NOT NULL COMMENT '剩餘抽獎次數',
`max_draw_per_user` INT NOT NULL COMMENT '用戶抽獎次數上限',
`created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
`updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4COLLATE=utf8mb4_0900_ai_ci COMMENT='抽獎活動表';

CREATE TABLE `lottery_campaign_prize` (
`id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主鍵',
`lottery_campaign_id` BIGINT NOT NULL COMMENT '抽獎活動ID',
`name` VARCHAR(64) NOT NULL COMMENT '獎品名稱',
`segment_no` INT NOT NULL COMMENT '獎品編號',
`quantity` INT NOT NULL COMMENT '庫存量',
`probability_bp` INT NOT NULL COMMENT '中獎機率（萬分比）',
`created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
`updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
UNIQUE KEY `uk_lottery_campaign_id_segment_no` (`lottery_campaign_id`, `segment_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4COLLATE=utf8mb4_0900_ai_ci COMMENT='抽獎活動獎品表';

CREATE TABLE `lottery_ticket` (
`id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主鍵',
`user_id` BIGINT NOT NULL COMMENT '用戶ID',
`lottery_campaign_id` BIGINT NOT NULL COMMENT '抽獎活動ID',
`status` varchar(16) NOT NULL COMMENT '抽獎券狀態: UNUSED, USED',
`created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
`updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
INDEX `idx_user_id_lottery_campaign_id_status` (`user_id`, `lottery_campaign_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4COLLATE=utf8mb4_0900_ai_ci COMMENT='抽獎券表';

CREATE TABLE `lottery_draw_record` (
`id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主鍵',
`user_id` BIGINT NOT NULL COMMENT '用戶ID',
`lottery_campaign_id` BIGINT NOT NULL COMMENT '抽獎活動ID',
`lottery_campaign_prize_id` BIGINT NOT NULL COMMENT '獎品ID',
`lottery_ticket_id` BIGINT NOT NULL COMMENT '抽獎券ID',
`created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
`updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
UNIQUE KEY `uk_lottery_ticket_id` (`lottery_ticket_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4COLLATE=utf8mb4_0900_ai_ci COMMENT='抽獎記錄表';

CREATE TABLE `lottery_user_counter` (
`id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主鍵',
`user_id` BIGINT NOT NULL COMMENT '用戶ID',
`lottery_campaign_id` BIGINT NOT NULL COMMENT '抽獎活動ID',
`remaining_draw_quota` INT NOT NULL COMMENT '剩餘抽獎次數',
`created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '創建時間',
`updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
UNIQUE `uk_user_id_lottery_campaign_id` (`user_id`, `lottery_campaign_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4COLLATE=utf8mb4_0900_ai_ci COMMENT='使用者抽獎計數表';