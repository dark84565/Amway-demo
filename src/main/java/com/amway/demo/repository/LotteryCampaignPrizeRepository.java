package com.amway.demo.repository;

import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotteryCampaignPrizeRepository extends
    JpaRepository<LotteryCampaignPrizeEntity, Long> {

}
