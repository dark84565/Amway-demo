package com.amway.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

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

    @CreatedDate
    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;
}
