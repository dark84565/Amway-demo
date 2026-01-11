package com.amway.demo.service.external;

import static com.amway.demo.enums.LotteryTicketStatus.UNUSED;
import static java.util.Objects.isNull;

import com.amway.demo.context.UserContext;
import com.amway.demo.controller.external.request.LotteryDrawRequest;
import com.amway.demo.controller.external.response.LotteryCampaignResponse;
import com.amway.demo.controller.external.response.LotteryDrawResponse;
import com.amway.demo.entity.LotteryCampaignPrizeEntity;
import com.amway.demo.entity.LotteryDrawRecordEntity;
import com.amway.demo.entity.LotteryTicketEntity;
import com.amway.demo.entity.LotteryUserCounterEntity;
import com.amway.demo.exception.AuthenticationFailedException;
import com.amway.demo.repository.LotteryCampaignPrizeRepository;
import com.amway.demo.repository.LotteryCampaignRepository;
import com.amway.demo.repository.LotteryDrawRecordRepository;
import com.amway.demo.repository.LotteryTicketRepository;
import com.amway.demo.repository.LotteryUserCounterRepository;
import com.amway.demo.service.external.converter.LotteryExternalConverter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LotteryCampaignExternalService {

    private final LotteryCampaignRepository campaignRepository;

    private final LotteryCampaignPrizeRepository campaignPrizeRepository;

    private final LotteryTicketRepository ticketRepository;

    private final LotteryDrawRecordRepository drawRecordRepository;

    private final LotteryUserCounterRepository userCounterRepository;

    private final LotteryExternalConverter lotteryExternalConverter;

    private final TransactionTemplate transactionTemplate;

    public static final String NO_PRIZE = "銘謝惠顧";

    public LotteryCampaignResponse getLotteryCampaign(Long campaignId) {

        var campaign = campaignRepository.findById(campaignId).orElseThrow();

        var prizes = campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(
            campaign.getId());

        return lotteryExternalConverter.toCampaignResponse(campaign, prizes);
    }

    public LotteryDrawResponse drawLottery(LotteryDrawRequest request) {

        Long uid = UserContext.getInfo().getUid();
        if (isNull(uid)) {
            throw new AuthenticationFailedException();
        }

        var campaign = campaignRepository.findById(request.getCampaignId()).orElseThrow();
        // 校驗抽獎活動抽獎次數
        Integer drawCount = request.getCount();
        if (campaign.getRemainingDrawQuota() < drawCount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "獎品已全數抽完");
        }
        Long campaignId = campaign.getId();

        var dbUserCounter = userCounterRepository.findByUserIdAndLotteryCampaignId(uid,
            campaignId);
        int userRemainingDrawQuota = dbUserCounter.isPresent()
            ? dbUserCounter.get().getRemainingDrawQuota()
            : campaign.getRemainingDrawQuota();
        // 校驗使用者抽獎次數
        if (userRemainingDrawQuota <= 0 || drawCount > userRemainingDrawQuota) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "超過抽獎次數");
        }

        var tickets = ticketRepository.findAllByUserIdAndLotteryCampaignIdAndStatus(
            uid, request.getCampaignId(), UNUSED);
        // 校驗抽獎券數量
        if (tickets.size() < drawCount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "抽獎券不足");
        }

        var prizes = campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(
            request.getCampaignId());

        var usedTicketIds = new ArrayList<Long>();
        var ticketPrizeMap = new HashMap<LotteryTicketEntity, LotteryCampaignPrizeEntity>();
        for (int i = 0; i < drawCount; i++) {
            var ticket = tickets.get(i);
            var prize = pick(prizes);
            usedTicketIds.add(ticket.getId());
            ticketPrizeMap.put(ticket, prize);
        }

        var rewards = new ArrayList<String>();
        // 更新 DB
        transactionTemplate.executeWithoutResult(status -> {
            int markUsedCount = ticketRepository.markAsUsed(usedTicketIds);
            if (markUsedCount != usedTicketIds.size()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "資料已更新，請重新整理後再操作");
            }

            if (dbUserCounter.isPresent()) {
                if (userCounterRepository.decreaseRemainingDrawQuota(uid, campaignId, drawCount)
                    == 0) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "資料已更新，請重新整理後再操作");
                }
            } else {
                var createUserCounter = LotteryUserCounterEntity.builder()
                    .userId(uid)
                    .lotteryCampaignId(campaignId)
                    .remainingDrawQuota(userRemainingDrawQuota - drawCount)
                    .build();
                userCounterRepository.save(createUserCounter);
            }

            if (campaignRepository.decreaseRemainingDrawQuota(campaignId, drawCount) == 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "獎品已全數抽完");
            }

            var drawRecords = new ArrayList<LotteryDrawRecordEntity>();
            for (var entry : ticketPrizeMap.entrySet()) {
                var ticket = entry.getKey();
                var prize = entry.getValue();

                var recordBuilder = LotteryDrawRecordEntity.builder()
                    .userId(uid)
                    .lotteryCampaignId(campaignId)
                    .lotteryTicketId(ticket.getId());

                if (isNull(prize)) {
                    rewards.add(NO_PRIZE);

                    drawRecords.add(recordBuilder.lotteryCampaignPrizeId(-1L).build());
                } else if (campaignPrizeRepository.decreaseQuantity(prize.getId(), 1) == 0) {
                    rewards.add(NO_PRIZE);

                    drawRecords.add(recordBuilder.lotteryCampaignPrizeId(-1L).build());
                } else {
                    rewards.add(prize.getName());

                    drawRecords.add(recordBuilder.lotteryCampaignPrizeId(prize.getId()).build());
                }
            }

            drawRecordRepository.saveAll(drawRecords);
        });

        return new LotteryDrawResponse(rewards);
    }

    private LotteryCampaignPrizeEntity pick(List<LotteryCampaignPrizeEntity> prizes) {

        int r = ThreadLocalRandom.current().nextInt(1, 10001);

        int acc = 0;
        for (var p : prizes) {
            if (p.getQuantity() <= 0) {
                continue;
            }
            acc += p.getProbabilityBp();
            if (r <= acc) {
                return p;
            }
        }

        return null;
    }
}
