package com.amway.demo.controller.external.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LotteryDrawRequest {

    @NotNull
    private Long campaignId;

    @Min(1)
    @Max(5)
    @NotNull
    private Integer count;
}
