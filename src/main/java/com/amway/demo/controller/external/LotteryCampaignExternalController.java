package com.amway.demo.controller.external;

import static com.amway.demo.constant.RedisKeyConst.LOTTERY_DRAW_LOCK;
import static java.lang.String.format;

import com.amway.demo.annotation.Authentication;
import com.amway.demo.context.UserContext;
import com.amway.demo.controller.external.request.LotteryDrawRequest;
import com.amway.demo.controller.external.response.LotteryCampaignResponse;
import com.amway.demo.controller.external.response.LotteryDrawResponse;
import com.amway.demo.enums.UserRole;
import com.amway.demo.service.common.RedisService;
import com.amway.demo.service.external.LotteryCampaignExternalService;
import jakarta.validation.Valid;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Validated
@RestController
@RequestMapping("/api/v1/lottery-campaign")
@RequiredArgsConstructor
public class LotteryCampaignExternalController {

    private final LotteryCampaignExternalService lotteryCampaignService;

    private final RedisService redisService;

    @Authentication(requiredRole = UserRole.GUEST)
    @GetMapping("/{campaignId}")
    public ResponseEntity<LotteryCampaignResponse> getLotteryCampaign(
        @PathVariable Long campaignId) {

        return ResponseEntity.ok(lotteryCampaignService.getLotteryCampaign(campaignId));
    }

    @Authentication
    @PostMapping("/draw")
    public ResponseEntity<LotteryDrawResponse> draw(
        @RequestBody @Valid LotteryDrawRequest request) {

        String key = format("%s:%d:%s", LOTTERY_DRAW_LOCK, request.getCampaignId(),
            UserContext.getInfo().getUid());
        try {
            boolean lock = redisService.tryLock(key, 10, TimeUnit.SECONDS);
            if (!lock) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "資料已更新，請重新整理後再操作");
            }
            return ResponseEntity.ok(lotteryCampaignService.drawLottery(request));
        } finally {
            redisService.unlock(key);
        }
    }
}
