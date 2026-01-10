package com.amway.demo.controller.admin.response;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class LotteryCampaignPrizeResponse {

    private Long id;

    private String name;

    private Integer segmentNo;

    private Integer quantity;

    private Integer probabilityBp;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
