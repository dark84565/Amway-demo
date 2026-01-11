package com.amway.demo.entity;


import com.amway.demo.enums.LotteryTicketStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 抽獎券表
 */
@Data
@Entity
@Table(name = "lottery_ticket")
public class LotteryTicketEntity {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "lottery_campaign_id", nullable = false)
    private Long lotteryCampaignId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LotteryTicketStatus status;

    @Column(name = "create_time", insertable = false, updatable = false)
    private LocalDateTime createTime;

    @Column(name = "update_time", insertable = false, updatable = false)
    private LocalDateTime updateTime;
}
