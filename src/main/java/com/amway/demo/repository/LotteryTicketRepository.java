package com.amway.demo.repository;

import com.amway.demo.entity.LotteryTicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotteryTicketRepository extends JpaRepository<LotteryTicketEntity, Long> {

}
