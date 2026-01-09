package com.amway.demo.repository;

import com.amway.demo.entity.LotteryCampaignEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotteryCampaignRepository extends JpaRepository<LotteryCampaignEntity, String> {

}
