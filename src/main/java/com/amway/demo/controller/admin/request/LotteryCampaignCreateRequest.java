package com.amway.demo.controller.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LotteryCampaignCreateRequest {

    @Schema(description = "抽獎活動名稱")
    @NotBlank
    private String name;

    @Schema(description = "抽獎次數")
    @Min(1)
    @NotNull
    private Integer remainingDrawQuota;

    @Schema(description = "個人最高抽獎次數")
    @Min(1)
    @NotNull
    private Integer maxDrawPerUser;

    @Schema(description = "獎品一")
    @Valid
    @NotNull
    private LotteryCampaignPrizeCreateRequest firstPrize;

    @Schema(description = "獎品二")
    @Valid
    @NotNull
    private LotteryCampaignPrizeCreateRequest secondPrize;

    @Schema(description = "獎品三")
    @Valid
    @NotNull
    private LotteryCampaignPrizeCreateRequest thirdPrize;
}
