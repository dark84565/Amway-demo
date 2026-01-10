package com.amway.demo.repository;

import com.amway.demo.entity.LotteryCampaignEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LotteryCampaignRepository extends JpaRepository<LotteryCampaignEntity, Long> {

    @Modifying
    @Query(value = """
        UPDATE lottery_campaign
        SET remaining_draw_quota = remaining_draw_quota - :delta
        WHERE id = :id
            AND remaining_draw_quota >= :delta
        """,
        nativeQuery = true)
    int decreaseRemainingDrawQuota(Long id, Integer delta);
}
