package com.amway.demo.controller.admin.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LotteryCampaignPrizeUpsertRequest {

    private Long prizeId;

    @NotBlank
    private String name;

    @Min(1)
    private Integer quantity;

    @Min(1)
    @Max(10000)
    @NotNull
    private Integer probabilityBp;
}
