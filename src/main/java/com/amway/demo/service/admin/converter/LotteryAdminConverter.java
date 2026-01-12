package com.amway.demo.service.admin.converter;

import com.amway.demo.controller.admin.request.LotteryCampaignCreateRequest;
import com.amway.demo.controller.admin.request.LotteryCampaignPrizeCreateRequest;
import com.amway.demo.controller.admin.request.LotteryCampaignPrizeUpdateRequest;
import com.amway.demo.controller.admin.request.LotteryCampaignUpdateRequest;
import com.amway.demo.controller.admin.response.LotteryCampaignPrizeResponse;
import com.amway.demo.controller.admin.response.LotteryCampaignResponse;
import com.amway.demo.entity.LotteryCampaignEntity;
import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LotteryAdminConverter {

    LotteryCampaignEntity toCampaignEntity(LotteryCampaignCreateRequest source);

    default List<LotteryCampaignPrizeEntity> toCampaignPrizeEntity(
        LotteryCampaignCreateRequest request, Long campaignId) {

        var first = toCampaignPrizeEntity(request.getFirstPrize(), campaignId, 1);
        var second = toCampaignPrizeEntity(request.getSecondPrize(), campaignId, 2);
        var third = toCampaignPrizeEntity(request.getThirdPrize(), campaignId, 3);

        return List.of(first, second, third);
    }

    default List<LotteryCampaignPrizeEntity> toCampaignPrizeEntity(
        LotteryCampaignUpdateRequest request) {

        Long campaignId = request.getCampaignId();

        var first = toCampaignPrizeEntity(request.getFirstPrize(), campaignId, 1);
        var second = toCampaignPrizeEntity(request.getSecondPrize(), campaignId, 2);
        var third = toCampaignPrizeEntity(request.getThirdPrize(), campaignId, 3);

        return List.of(first, second, third);
    }

    LotteryCampaignPrizeEntity toCampaignPrizeEntity(LotteryCampaignPrizeCreateRequest prize,
        Long lotteryCampaignId, Integer segmentNo);

    LotteryCampaignPrizeEntity toCampaignPrizeEntity(LotteryCampaignPrizeUpdateRequest prize,
        Long lotteryCampaignId, Integer segmentNo);

    LotteryCampaignResponse toCampaignResponse(LotteryCampaignEntity campaign,
        List<LotteryCampaignPrizeEntity> prizes);

    LotteryCampaignPrizeResponse toPrizeResponse(LotteryCampaignPrizeEntity source);
}
