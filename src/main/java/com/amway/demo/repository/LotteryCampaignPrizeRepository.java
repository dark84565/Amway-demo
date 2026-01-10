package com.amway.demo.repository;

import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotteryCampaignPrizeRepository extends
    JpaRepository<LotteryCampaignPrizeEntity, Long> {

    List<LotteryCampaignPrizeEntity> findAllByLotteryCampaignId(Long lotteryCampaignId);

    void deleteByCampaignId(Long campaignId);

    List<LotteryCampaignPrizeEntity> findAllByLotteryCampaignIdOrderBySegmentNoAsc(Long lotteryCampaignId);
}
