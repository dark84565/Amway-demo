package com.amway.demo.repository;

import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LotteryCampaignPrizeRepository extends
    JpaRepository<LotteryCampaignPrizeEntity, Long> {

    List<LotteryCampaignPrizeEntity> findAllByLotteryCampaignId(Long lotteryCampaignId);

    void deleteByLotteryCampaignId(Long campaignId);

    List<LotteryCampaignPrizeEntity> findAllByLotteryCampaignIdOrderBySegmentNoAsc(
        Long lotteryCampaignId);

    @Modifying
    @Query(value = """
        UPDATE lottery_campaign_prize
        SET quantity = quantity - :delta
        WHERE id = :id
            AND quantity - :delta >= 0
        """,
        nativeQuery = true)
    int decreaseQuantity(Long id, Integer delta);
}
