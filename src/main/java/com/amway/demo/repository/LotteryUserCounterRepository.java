package com.amway.demo.repository;

import com.amway.demo.entity.LotteryUserCounterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotteryUserCounterRepository extends
    JpaRepository<LotteryUserCounterEntity, Long> {

}
