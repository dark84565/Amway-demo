package com.amway.demo.controller.admin.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class LotteryCampaignResponse {

    @Schema(description = "抽獎活動ID")
    private Long id;

    @Schema(description = "抽獎活動名稱")
    private String name;

    @Schema(description = "剩餘抽獎次數")
    private Integer remainingDrawQuota;

    @Schema(description = "個人最高抽獎次數")
    private Integer maxDrawPerUser;

    @Schema(description = "所有獎品列表")
    private List<LotteryCampaignPrizeResponse> prizes;

    @Schema(description = "創建時間")
    private LocalDateTime createTime;

    @Schema(description = "更新時間")
    private LocalDateTime updateTime;
}
