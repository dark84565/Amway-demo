INSERT INTO `lottery_campaign`(`name`, `remaining_draw_quota`, `max_draw_per_user`)
VALUES ('新年轉盤活動', 1000, 50);

SET @campaign_id = LAST_INSERT_ID();

INSERT INTO `lottery_campaign_prize` (`lottery_campaign_id`, `name`, `segment_no`, `quantity`, `probability_bp`)
VALUES
  (@campaign_id, 'IPHONE 17 PRO', 1, 5, 100),
  (@campaign_id, '平台點數 1000 點', 2, 50, 1000),
  (@campaign_id, '7-11 商品卡 100 元', 3, 100, 3000);

INSERT INTO `lottery_ticket` (`user_id`, `lottery_campaign_id`, `status`)
VALUES
  (12345678, 1, 'UNUSED'),
  (12345678, 1, 'UNUSED'),
  (12345678, 1, 'UNUSED'),
  (12345678, 1, 'UNUSED'),
  (12345678, 1, 'UNUSED');