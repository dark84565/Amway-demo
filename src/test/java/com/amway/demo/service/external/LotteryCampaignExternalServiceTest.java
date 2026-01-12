package com.amway.demo.service.external;

import static com.amway.demo.enums.LotteryTicketStatus.UNUSED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.amway.demo.context.UserContext;
import com.amway.demo.controller.external.request.LotteryDrawRequest;
import com.amway.demo.entity.LotteryCampaignEntity;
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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
public class LotteryCampaignExternalServiceTest {

    private static final long CAMPAIGN_ID = 10L;
    private static final long USER_ID = 99L;

    @Mock
    private LotteryCampaignRepository campaignRepository;

    @Mock
    private LotteryCampaignPrizeRepository campaignPrizeRepository;

    @Mock
    private LotteryTicketRepository ticketRepository;

    @Mock
    private LotteryDrawRecordRepository drawRecordRepository;

    @Mock
    private LotteryUserCounterRepository userCounterRepository;

    @Mock
    private LotteryExternalConverter lotteryExternalConverter;

    @Mock
    private TransactionTemplate transactionTemplate;

    @InjectMocks
    private LotteryCampaignExternalService service;

    @BeforeEach
    void setUp() {
        UserContext.setInfo(new UserContext.User(USER_ID));
        lenient().doAnswer(invocation -> {
            var callback = invocation.<java.util.function.Consumer<TransactionStatus>>getArgument(0);
            callback.accept(org.mockito.Mockito.mock(TransactionStatus.class));
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void drawLottery_noUser_throwsAuthenticationFailed() {
        UserContext.setInfo(new UserContext.User(null));
        var request = drawRequest(1);

        assertThrows(AuthenticationFailedException.class, () -> service.drawLottery(request));
    }

    @Test
    void drawLottery_campaignQuotaInsufficient_throwsConflict() {
        var request = drawRequest(1);
        var campaign = campaign(0, 5);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));

        var ex = assertThrows(ResponseStatusException.class, () -> service.drawLottery(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("獎品已全數抽完", ex.getReason());
    }

    @Test
    void drawLottery_userQuotaExceeded_throwsConflict() {
        var request = drawRequest(1);
        var campaign = campaign(5, 1);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
        when(userCounterRepository.findByUserIdAndLotteryCampaignId(USER_ID, CAMPAIGN_ID))
            .thenReturn(Optional.of(userCounter(0)));

        var ex = assertThrows(ResponseStatusException.class, () -> service.drawLottery(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("超過抽獎次數", ex.getReason());
    }

    @Test
    void drawLottery_ticketsInsufficient_throwsConflict() {
        var request = drawRequest(2);
        var campaign = campaign(5, 5);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
        when(userCounterRepository.findByUserIdAndLotteryCampaignId(USER_ID, CAMPAIGN_ID))
            .thenReturn(Optional.empty());
        when(ticketRepository.findAllByUserIdAndLotteryCampaignIdAndStatus(USER_ID, CAMPAIGN_ID,
            UNUSED)).thenReturn(List.of(ticket(1L)));

        var ex = assertThrows(ResponseStatusException.class, () -> service.drawLottery(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("抽獎券不足", ex.getReason());
    }

    @Test
    void drawLottery_probabilityAlwaysWin_returnsPrize() {
        var request = drawRequest(1);
        var campaign = campaign(5, 5);
        var prize = prize(1L, "A", 10, 10000);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
        when(userCounterRepository.findByUserIdAndLotteryCampaignId(USER_ID, CAMPAIGN_ID))
            .thenReturn(Optional.empty());
        when(ticketRepository.findAllByUserIdAndLotteryCampaignIdAndStatus(USER_ID, CAMPAIGN_ID,
            UNUSED)).thenReturn(List.of(ticket(1L)));
        when(campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(CAMPAIGN_ID))
            .thenReturn(List.of(prize));
        when(ticketRepository.markAsUsed(List.of(1L))).thenReturn(1);
        when(campaignRepository.decreaseRemainingDrawQuota(CAMPAIGN_ID, 1)).thenReturn(1);
        when(campaignPrizeRepository.decreaseQuantity(prize.getId(), 1)).thenReturn(1);

        var response = service.drawLottery(request);

        assertThat(response.getPrize()).containsExactly("A");
        verify(userCounterRepository).save(any(LotteryUserCounterEntity.class));
    }

    @Test
    void drawLottery_probabilityZero_returnsNoPrizeAndRecordMinusOne() {
        var request = drawRequest(1);
        var campaign = campaign(5, 5);
        var prize = prize(1L, "A", 10, 0);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
        when(userCounterRepository.findByUserIdAndLotteryCampaignId(USER_ID, CAMPAIGN_ID))
            .thenReturn(Optional.empty());
        when(ticketRepository.findAllByUserIdAndLotteryCampaignIdAndStatus(USER_ID, CAMPAIGN_ID,
            UNUSED)).thenReturn(List.of(ticket(1L)));
        when(campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(CAMPAIGN_ID))
            .thenReturn(List.of(prize));
        when(ticketRepository.markAsUsed(List.of(1L))).thenReturn(1);
        when(campaignRepository.decreaseRemainingDrawQuota(CAMPAIGN_ID, 1)).thenReturn(1);

        var response = service.drawLottery(request);

        assertThat(response.getPrize()).containsExactly(LotteryCampaignExternalService.NO_PRIZE);
        verify(campaignPrizeRepository, never()).decreaseQuantity(any(), any());
        var recordsCaptor = ArgumentCaptor.forClass(List.class);
        verify(drawRecordRepository).saveAll(recordsCaptor.capture());
        List<LotteryDrawRecordEntity> records = recordsCaptor.getValue();
        assertThat(records).hasSize(1);
        assertThat(records.getFirst().getLotteryCampaignPrizeId()).isEqualTo(-1L);
    }

    @Test
    void drawLottery_markAsUsedMismatch_throwsConflict() {
        var request = drawRequest(1);
        var campaign = campaign(5, 5);
        var prize = prize(1L, "A", 10, 10000);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
        when(userCounterRepository.findByUserIdAndLotteryCampaignId(USER_ID, CAMPAIGN_ID))
            .thenReturn(Optional.empty());
        when(ticketRepository.findAllByUserIdAndLotteryCampaignIdAndStatus(USER_ID, CAMPAIGN_ID,
            UNUSED)).thenReturn(List.of(ticket(1L)));
        when(campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(CAMPAIGN_ID))
            .thenReturn(List.of(prize));
        when(ticketRepository.markAsUsed(List.of(1L))).thenReturn(0);

        var ex = assertThrows(ResponseStatusException.class, () -> service.drawLottery(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("資料已更新，請重新整理後再操作", ex.getReason());
    }

    @Test
    void drawLottery_prizeDepleted_returnsNoPrize() {
        var request = drawRequest(1);
        var campaign = campaign(5, 5);
        var prize = prize(1L, "A", 10, 10000);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
        when(userCounterRepository.findByUserIdAndLotteryCampaignId(USER_ID, CAMPAIGN_ID))
            .thenReturn(Optional.empty());
        when(ticketRepository.findAllByUserIdAndLotteryCampaignIdAndStatus(USER_ID, CAMPAIGN_ID,
            UNUSED)).thenReturn(List.of(ticket(1L)));
        when(campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(CAMPAIGN_ID))
            .thenReturn(List.of(prize));
        when(ticketRepository.markAsUsed(List.of(1L))).thenReturn(1);
        when(campaignRepository.decreaseRemainingDrawQuota(CAMPAIGN_ID, 1)).thenReturn(1);
        when(campaignPrizeRepository.decreaseQuantity(prize.getId(), 1)).thenReturn(0);

        var response = service.drawLottery(request);

        assertThat(response.getPrize()).containsExactly(LotteryCampaignExternalService.NO_PRIZE);
    }

    @Test
    void drawLottery_campaignDecreaseMismatch_throwsConflict() {
        var request = drawRequest(1);
        var campaign = campaign(5, 5);
        var prize = prize(1L, "A", 10, 10000);
        when(campaignRepository.findById(CAMPAIGN_ID)).thenReturn(Optional.of(campaign));
        when(userCounterRepository.findByUserIdAndLotteryCampaignId(USER_ID, CAMPAIGN_ID))
            .thenReturn(Optional.empty());
        when(ticketRepository.findAllByUserIdAndLotteryCampaignIdAndStatus(USER_ID, CAMPAIGN_ID,
            UNUSED)).thenReturn(List.of(ticket(1L)));
        when(campaignPrizeRepository.findAllByLotteryCampaignIdOrderBySegmentNoAsc(CAMPAIGN_ID))
            .thenReturn(List.of(prize));
        when(ticketRepository.markAsUsed(List.of(1L))).thenReturn(1);
        when(campaignRepository.decreaseRemainingDrawQuota(CAMPAIGN_ID, 1)).thenReturn(0);

        var ex = assertThrows(ResponseStatusException.class, () -> service.drawLottery(request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("獎品已全數抽完", ex.getReason());
    }

    private LotteryDrawRequest drawRequest(int count) {
        var request = new LotteryDrawRequest();
        request.setCampaignId(CAMPAIGN_ID);
        request.setCount(count);
        return request;
    }

    private LotteryCampaignEntity campaign(int remainingDrawQuota, int maxDrawPerUser) {
        var campaign = new LotteryCampaignEntity();
        campaign.setId(CAMPAIGN_ID);
        campaign.setName("Test Campaign");
        campaign.setRemainingDrawQuota(remainingDrawQuota);
        campaign.setMaxDrawPerUser(maxDrawPerUser);
        return campaign;
    }

    private LotteryUserCounterEntity userCounter(int remainingDrawQuota) {
        return LotteryUserCounterEntity.builder()
            .userId(USER_ID)
            .lotteryCampaignId(CAMPAIGN_ID)
            .remainingDrawQuota(remainingDrawQuota)
            .build();
    }

    private LotteryTicketEntity ticket(Long id) {
        var ticket = new LotteryTicketEntity();
        ticket.setId(id);
        ticket.setUserId(USER_ID);
        ticket.setLotteryCampaignId(CAMPAIGN_ID);
        ticket.setStatus(UNUSED);
        return ticket;
    }

    private LotteryCampaignPrizeEntity prize(Long id, String name, int quantity,
        int probabilityBp) {
        var prize = new LotteryCampaignPrizeEntity();
        prize.setId(id);
        prize.setLotteryCampaignId(CAMPAIGN_ID);
        prize.setName(name);
        prize.setSegmentNo(1);
        prize.setQuantity(quantity);
        prize.setProbabilityBp(probabilityBp);
        return prize;
    }
}
