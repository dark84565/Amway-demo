package com.amway.demo.service.admin;

import static java.util.Objects.isNull;
import static org.apache.commons.lang3.ObjectUtils.notEqual;

import com.amway.demo.controller.admin.request.LotteryCampaignUpsertRequest;
import com.amway.demo.controller.admin.response.LotteryCampaignResponse;
import com.amway.demo.service.admin.converter.LotteryConverter;
import com.amway.demo.entity.LotteryCampaignEntity;
import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import com.amway.demo.repository.LotteryCampaignPrizeRepository;
import com.amway.demo.repository.LotteryCampaignRepository;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LotteryCampaignAdminService {

    private final LotteryCampaignRepository campaignRepository;

    private final LotteryCampaignPrizeRepository campaignPrizeRepository;

    private final LotteryConverter lotteryConverter;

    @Transactional
    public Long upsertCampaign(LotteryCampaignUpsertRequest request) {

        validateProbabilityBp(request);

        if (isNull(request.getCampaignId())) {
            var campaign = lotteryConverter.toCampaignEntity(request);
            campaignRepository.save(campaign);

            var prizes = lotteryConverter.toCampaignPrizeEntity(request,
                campaign.getId());
            campaignPrizeRepository.saveAll(prizes);

            return campaign.getId();
        } else {
            Optional<LotteryCampaignEntity> dbCampaign = campaignRepository.findById(
                request.getCampaignId());
            if (dbCampaign.isEmpty()) {
                throw new RuntimeException();
            }

            var dbPrizes = campaignPrizeRepository.findAllByLotteryCampaignId(
                request.getCampaignId());
            var dbPrizeIds = dbPrizes.stream().map(LotteryCampaignPrizeEntity::getId)
                .collect(Collectors.toSet());
            var updatePrizes = lotteryConverter.toCampaignPrizeEntity(request);
            var updatePrizeIds = updatePrizes.stream().map(LotteryCampaignPrizeEntity::getId)
                .collect(Collectors.toSet());

            var updateCampaign = lotteryConverter.toCampaignEntity(request);

            if (notEqual(dbPrizeIds, updatePrizeIds)) {
                throw new RuntimeException();
            }

            campaignRepository.save(updateCampaign);
            campaignPrizeRepository.saveAll(updatePrizes);

            return updateCampaign.getId();
        }
    }

    @Transactional
    public void deleteCampaign(Long campaignId) {

        campaignRepository.deleteById(campaignId);
        campaignPrizeRepository.deleteByCampaignId(campaignId);
    }

    public LotteryCampaignResponse getCampaign(Long campaignId) {

        Optional<LotteryCampaignEntity> optCampaign = campaignRepository.findById(campaignId);
        if (optCampaign.isEmpty()) {
            throw new RuntimeException();
        }

        var campaign = optCampaign.get();
        var prizes = campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(campaign.getId());

        return lotteryConverter.toCampaignResponse(campaign, prizes);
    }

    private void validateProbabilityBp(LotteryCampaignUpsertRequest request) {

        int sum = request.getFirstPrize().getProbabilityBp() +
            request.getSecondPrize().getProbabilityBp() +
            request.getThirdPrize().getProbabilityBp();

        if (sum > 10000) {
            throw new RuntimeException();
        }
    }
}
