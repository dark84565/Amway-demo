package com.amway.demo.controller.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LotteryCampaignUpdateRequest {

    @Schema(description = "抽獎活動ID")
    @NotNull
    private Long campaignId;

    @Schema(description = "獎品一")
    @Valid
    @NotNull
    private LotteryCampaignPrizeUpdateRequest firstPrize;

    @Schema(description = "獎品二")
    @Valid
    @NotNull
    private LotteryCampaignPrizeUpdateRequest secondPrize;

    @Schema(description = "獎品三")
    @Valid
    @NotNull
    private LotteryCampaignPrizeUpdateRequest thirdPrize;
}
