package com.amway.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 抽獎活動獎品關聯表
 */
@Data
@Entity
@Table(name = "lottery_campaign_prize")
public class LotteryCampaignPrizeEntity {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lottery_campaign_id", nullable = false)
    private Long lotteryCampaignId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "segment_no", nullable = false)
    private Integer segmentNo;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "probability_bp", nullable = false)
    private Integer probabilityBp;

    @Column(name = "create_time", insertable = false, updatable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time", insertable = false, updatable = false)
    private LocalDateTime updateTime;
}
