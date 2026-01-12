package com.amway.demo.controller.admin;

import com.amway.demo.controller.admin.request.LotteryCampaignCreateRequest;
import com.amway.demo.controller.admin.request.LotteryCampaignUpdateRequest;
import com.amway.demo.controller.admin.response.LotteryCampaignResponse;
import com.amway.demo.service.admin.LotteryCampaignAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "後台抽獎活動 API")
public class LotteryCampaignAdminController {

    private final LotteryCampaignAdminService lotteryCampaignService;

    /**
     * 創建抽獎活動
     *
     * @param request 抽獎請求參數
     * @return 抽獎活動ID
     */
    @Operation(summary = "創建抽獎活動")
    @PostMapping
    public ResponseEntity<Long> createLotteryCampaign(
        @RequestBody LotteryCampaignCreateRequest request) {

        return ResponseEntity.ok(lotteryCampaignService.createCampaign(request));
    }

    /**
     * 更新獎池
     *
     * @param request 抽獎請求參數
     * @return 抽獎活動ID
     */
    @Operation(summary = "更新獎池")
    @PutMapping
    public ResponseEntity<Long> updateLotteryCampaignPrize(
        @RequestBody LotteryCampaignUpdateRequest request) {

        return ResponseEntity.ok(lotteryCampaignService.updateCampaignPrize(request));
    }

    /**
     * 刪除抽獎活動
     *
     * @param campaignId 抽獎活動ID
     */
    @Operation(summary = "刪除抽獎活動")
    @DeleteMapping("/{campaignId}")
    public ResponseEntity<Void> deleteLotteryCampaign(@PathVariable Long campaignId) {

        lotteryCampaignService.deleteCampaign(campaignId);

        return ResponseEntity.ok().build();
    }

    /**
     * 查詢抽獎活動
     *
     * @param campaignId 抽獎活動ID
     * @return 抽獎活動
     */
    @Operation(summary = "查詢抽獎活動")
    @GetMapping("/{campaignId}")
    public ResponseEntity<LotteryCampaignResponse> getLotteryCampaign(
        @PathVariable Long campaignId) {

        return ResponseEntity.ok(lotteryCampaignService.getCampaign(campaignId));
    }
}
