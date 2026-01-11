package com.amway.demo.service.external.converter;

import com.amway.demo.controller.external.response.LotteryCampaignResponse;
import com.amway.demo.entity.LotteryCampaignEntity;
import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LotteryExternalConverter {

    default LotteryCampaignResponse toCampaignResponse(LotteryCampaignEntity campaign,
        List<LotteryCampaignPrizeEntity> prizes) {

        return LotteryCampaignResponse.builder()
            .name(campaign.getName())
            .prizes(prizes.stream().map(LotteryCampaignPrizeEntity::getName).toList())
            .build();
    }
}
