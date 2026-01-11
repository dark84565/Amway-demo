package com.amway.demo.repository;

import com.amway.demo.entity.LotteryUserCounterEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LotteryUserCounterRepository extends
    JpaRepository<LotteryUserCounterEntity, Long> {

    Optional<LotteryUserCounterEntity> findByUserIdAndLotteryCampaignId(Long userId,
        Long lotteryCampaignId);

    @Modifying
    @Query(value = """
        UPDATE lottery_user_counter
        SET remaining_draw_quota = remaining_draw_quota - :delta
        WHERE user_id = :userId
            AND lottery_campaign_id = :campaignId
            AND remaining_draw_quota >= :delta
        """,
        nativeQuery = true)
    int decreaseRemainingDrawQuota(Long userId, Long campaignId, Integer delta);
}
