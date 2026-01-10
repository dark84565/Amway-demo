package com.amway.demo.controller.external.response;

import java.util.List;
import lombok.Data;

@Data
public class LotteryCampaignResponse {

    private String name;

    private List<String> prizes;
}
