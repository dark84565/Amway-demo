package com.amway.demo.controller.admin;

import com.amway.demo.controller.admin.request.LotteryCampaignUpsertRequest;
import com.amway.demo.controller.admin.response.LotteryCampaignResponse;
import com.amway.demo.service.admin.LotteryCampaignAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/lottery-campaign")
public class LotteryCampaignAdminController {

    private final LotteryCampaignAdminService lotteryCampaignService;

    @PostMapping
    public ResponseEntity<Long> createLotteryCampaign(
        @RequestBody LotteryCampaignUpsertRequest request) {

        return ResponseEntity.ok(lotteryCampaignService.createCampaign(request));
    }

    /**
     * 更新獎池
     *
     * @param request
     * @return 抽獎活ID
     */
    @PutMapping
    public ResponseEntity<Long> updateLotteryCampaignPrize(
        @RequestBody LotteryCampaignUpsertRequest request) {

        return ResponseEntity.ok(lotteryCampaignService.updateCampaignPrize(request));
    }

    @DeleteMapping("/{campaignId}")
    public ResponseEntity<Void> deleteLotteryCampaign(@PathVariable Long campaignId) {

        lotteryCampaignService.deleteCampaign(campaignId);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{campaignId}")
    public ResponseEntity<LotteryCampaignResponse> getLotteryCampaign(
        @PathVariable Long campaignId) {

        return ResponseEntity.ok(lotteryCampaignService.getCampaign(campaignId));
    }
}
