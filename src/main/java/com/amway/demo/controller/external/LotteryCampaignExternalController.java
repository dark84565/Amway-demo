package com.amway.demo.controller.external;

import com.amway.demo.annotation.Authentication;
import com.amway.demo.controller.external.request.LotteryDrawRequest;
import com.amway.demo.controller.external.response.LotteryCampaignResponse;
import com.amway.demo.controller.external.response.LotteryDrawRecordResponse;
import com.amway.demo.controller.external.response.LotteryDrawResponse;
import com.amway.demo.enums.UserRole;
import com.amway.demo.service.external.LotteryCampaignExternalService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/lottery-campaign")
@RequiredArgsConstructor
public class LotteryCampaignExternalController {

    private final LotteryCampaignExternalService lotteryCampaignService;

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

        return ResponseEntity.ok(null);
    }

    @Authentication
    @GetMapping("/draw-record")
    public ResponseEntity<List<LotteryDrawRecordResponse>> getDrawRecord() {

        return ResponseEntity.ok(null);
    }
}
