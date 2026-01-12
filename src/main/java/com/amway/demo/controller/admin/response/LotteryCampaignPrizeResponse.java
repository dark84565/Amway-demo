package com.amway.demo.controller.admin.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class LotteryCampaignPrizeResponse {

    @Schema(description = "獎品ID")
    private Long id;

    @Schema(description = "獎品名稱")
    private String name;

    @Schema(description = "獎品序號")
    private Integer segmentNo;

    @Schema(description = "庫存量")
    private Integer quantity;

    @Schema(description = "中獎機率（萬分位），若值為 1000 則機率為 1/10", example = "1000")
    private Integer probabilityBp;

    @Schema(description = "創建時間")
    private LocalDateTime createTime;

    @Schema(description = "更新時間")
    private LocalDateTime updateTime;
}
