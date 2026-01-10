package com.amway.demo.controller.admin.response;

import java.util.List;
import lombok.Data;

@Data
public class LotteryCampaignResponse {

    private Long id;

    private String name;

    private List<LotteryCampaignPrizeResponse> prizes;
}
