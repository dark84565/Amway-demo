package com.amway.demo.repository;

import com.amway.demo.entity.LotteryTicketEntity;
import com.amway.demo.enums.LotteryTicketStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LotteryTicketRepository extends JpaRepository<LotteryTicketEntity, Long> {

    List<LotteryTicketEntity> findAllByUserIdAndLotteryCampaignIdAndStatus(Long userId,
        Long lotteryCampaignId, LotteryTicketStatus status);

    @Modifying
    @Query(value = """
        UPDATE lottery_ticket
        SET status = 'USED'
        WHERE id IN (:ids)
            AND status = 'UNUSED'
        """,
        nativeQuery = true)
    int markAsUsed(List<Long> ids);
}
