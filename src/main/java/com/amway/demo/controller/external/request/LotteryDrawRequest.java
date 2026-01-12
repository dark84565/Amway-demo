package com.amway.demo.controller.external.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LotteryDrawRequest {

    @NotNull
    @Schema(description = "抽獎活動ID", example = "1")
    private Long campaignId;

    @Min(1)
    @Max(5)
    @NotNull
    @Schema(description = "抽獎次數", example = "1", minimum = "1", maximum = "5")
    private Integer count;
}
