package com.amway.demo.controller.admin.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// TODO
@Data
public class LotteryCampaignUpsertRequest {

    private Long campaignId;

    @NotBlank
    private String name;

    @NotNull
    private Integer remainingDrawQuota;

    @NotNull
    private Integer maxDrawPerUser;

    @Valid
    @NotNull
    private LotteryCampaignPrizeUpsertRequest firstPrize;

    @Valid
    @NotNull
    private LotteryCampaignPrizeUpsertRequest secondPrize;

    @Valid
    @NotNull
    private LotteryCampaignPrizeUpsertRequest thirdPrize;
}
