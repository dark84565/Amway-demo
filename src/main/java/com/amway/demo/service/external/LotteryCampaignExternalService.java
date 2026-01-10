package com.amway.demo.service.external;

import com.amway.demo.controller.external.response.LotteryCampaignResponse;
import com.amway.demo.repository.LotteryCampaignPrizeRepository;
import com.amway.demo.repository.LotteryCampaignRepository;
import com.amway.demo.service.external.converter.LotteryConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LotteryCampaignExternalService {

    private final LotteryCampaignRepository campaignRepository;

    private final LotteryCampaignPrizeRepository campaignPrizeRepository;

    private final LotteryConverter lotteryConverter;

    public LotteryCampaignResponse getLotteryCampaign(Long campaignId) {

        var optCampaign = campaignRepository.findById(campaignId);
        if (optCampaign.isEmpty()) {
            throw new RuntimeException();
        }

        var campaign = optCampaign.get();

        var prizes = campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(
            campaign.getId());

        return lotteryConverter.toCampaignResponse(campaign, prizes);
    }
}
