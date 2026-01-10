package com.amway.demo.controller.admin.response;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class LotteryCampaignResponse {

    private Long id;

    private String name;

    private Integer remainingDrawQuota;

    private Integer maxDrawPerUser;

    private List<LotteryCampaignPrizeResponse> prizes;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
