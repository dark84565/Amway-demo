package com.amway.demo.controller.external.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LotteryDrawResponse {

    @Schema(description = "抽中獎品列表")
    private List<String> prize;
}
