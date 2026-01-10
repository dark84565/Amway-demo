package com.amway.demo.controller.external.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LotteryDrawResponse {

    private List<String> prize;
}
