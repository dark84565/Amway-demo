package com.amway.demo.service.admin.converter;

import com.amway.demo.controller.admin.request.LotteryCampaignUpsertRequest;
import com.amway.demo.controller.admin.request.LotteryCampaignPrizeUpsertRequest;
import com.amway.demo.controller.admin.response.LotteryCampaignPrizeResponse;
import com.amway.demo.controller.admin.response.LotteryCampaignResponse;
import com.amway.demo.entity.LotteryCampaignEntity;
import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LotteryAdminConverter {

    @Mapping(target = "id", source = "campaignId")
    LotteryCampaignEntity toCampaignEntity(LotteryCampaignUpsertRequest source);

    default List<LotteryCampaignPrizeEntity> toCampaignPrizeEntity(
        LotteryCampaignUpsertRequest request, Long campaignId) {

        var first = toCampaignPrizeEntity(request.getFirstPrize(), campaignId, 1);
        var second = toCampaignPrizeEntity(request.getSecondPrize(), campaignId, 2);
        var third = toCampaignPrizeEntity(request.getThirdPrize(), campaignId, 3);

        return List.of(first, second, third);
    }

    default List<LotteryCampaignPrizeEntity> toCampaignPrizeEntity(
        LotteryCampaignUpsertRequest request) {

        Long campaignId = request.getCampaignId();

        var first = toCampaignPrizeEntity(request.getFirstPrize(), campaignId, 1);
        var second = toCampaignPrizeEntity(request.getSecondPrize(), campaignId, 2);
        var third = toCampaignPrizeEntity(request.getThirdPrize(), campaignId, 3);

        return List.of(first, second, third);
    }

    LotteryCampaignPrizeEntity toCampaignPrizeEntity(LotteryCampaignPrizeUpsertRequest prize,
        Long lotteryCampaignId, Integer segmentNo);

    LotteryCampaignResponse toCampaignResponse(LotteryCampaignEntity campaign,
        List<LotteryCampaignPrizeEntity> prizes);

    LotteryCampaignPrizeResponse toPrizeResponse(LotteryCampaignPrizeEntity source);
}
