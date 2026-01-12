package com.amway.demo.controller.admin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LotteryCampaignPrizeUpdateRequest {

    @Schema(description = "獎品ID")
    @NotNull
    private Long id;

    @Schema(description = "獎品名稱")
    @NotBlank
    private String name;

    @Schema(description = "庫存量")
    @Min(1)
    private Integer quantity;

    @Schema(description = "中獎機率（萬分位），若值為 1000 則機率為 1/10", example = "1000")
    @Min(1)
    @Max(10000)
    @NotNull
    private Integer probabilityBp;
}
