package com.amway.demo.service.admin;

import static org.apache.commons.lang3.ObjectUtils.notEqual;

import com.amway.demo.controller.admin.request.LotteryCampaignUpsertRequest;
import com.amway.demo.controller.admin.response.LotteryCampaignResponse;
import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import com.amway.demo.repository.LotteryCampaignPrizeRepository;
import com.amway.demo.repository.LotteryCampaignRepository;
import com.amway.demo.service.admin.converter.LotteryAdminConverter;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LotteryCampaignAdminService {

    private final LotteryCampaignRepository campaignRepository;

    private final LotteryCampaignPrizeRepository campaignPrizeRepository;

    private final LotteryAdminConverter lotteryAdminConverter;

    @Transactional
    public Long createCampaign(LotteryCampaignUpsertRequest request) {

        validateProbabilityBp(request);

        var campaign = lotteryAdminConverter.toCampaignEntity(request);
        var dbCampaign = campaignRepository.save(campaign);

        var prizes = lotteryAdminConverter.toCampaignPrizeEntity(request, dbCampaign.getId());
        campaignPrizeRepository.saveAll(prizes);

        return campaign.getId();
    }

    @Transactional
    public Long updateCampaignPrize(LotteryCampaignUpsertRequest request) {

        validateProbabilityBp(request);

        var dbCampaign = campaignRepository.findById(request.getCampaignId()).orElseThrow();

        var dbPrizes = campaignPrizeRepository.findAllByLotteryCampaignId(dbCampaign.getId());
        var dbPrizeIds = dbPrizes.stream().map(LotteryCampaignPrizeEntity::getId)
            .collect(Collectors.toSet());
        var updatePrizes = lotteryAdminConverter.toCampaignPrizeEntity(request);
        var updatePrizeIds = updatePrizes.stream().map(LotteryCampaignPrizeEntity::getId)
            .collect(Collectors.toSet());

        if (notEqual(dbPrizeIds, updatePrizeIds)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid parameter");
        }

        campaignPrizeRepository.saveAll(updatePrizes);

        return dbCampaign.getId();
    }

    @Transactional
    public void deleteCampaign(Long campaignId) {

        campaignRepository.deleteById(campaignId);
        campaignPrizeRepository.deleteByLotteryCampaignId(campaignId);
    }

    public LotteryCampaignResponse getCampaign(Long campaignId) {

        var campaign = campaignRepository.findById(campaignId).orElseThrow();

        var prizes = campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(
            campaign.getId());

        return lotteryAdminConverter.toCampaignResponse(campaign, prizes);
    }

    private void validateProbabilityBp(LotteryCampaignUpsertRequest request) {

        int sum = request.getFirstPrize().getProbabilityBp() +
            request.getSecondPrize().getProbabilityBp() +
            request.getThirdPrize().getProbabilityBp();

        if (sum > 10000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid parameter");
        }
    }
}
