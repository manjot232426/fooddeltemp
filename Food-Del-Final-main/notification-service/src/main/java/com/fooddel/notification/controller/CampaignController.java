package com.fooddel.notification.controller;

import com.fooddel.notification.dto.CampaignAnalyticsResponse;
import com.fooddel.notification.dto.CampaignResponse;
import com.fooddel.notification.dto.CreateCampaignRequest;
import com.fooddel.notification.dto.SegmentPreviewResponse;
import com.fooddel.notification.service.CampaignService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/campaigns")
@RequiredArgsConstructor
@Slf4j
public class CampaignController {

    private final CampaignService campaignService;

    @PostMapping
    public ResponseEntity<CampaignResponse> createCampaign(
            @Valid @RequestBody CreateCampaignRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        log.info("Creating campaign: {}", request.getName());
        CampaignResponse response = campaignService.createCampaign(request, userId != null ? userId : 1L);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CampaignResponse>> getAllCampaigns() {
        log.info("Getting all campaigns");
        List<CampaignResponse> campaigns = campaignService.getAllCampaigns();
        return ResponseEntity.ok(campaigns);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignResponse> getCampaignById(@PathVariable Long id) {
        log.info("Getting campaign: {}", id);
        CampaignResponse response = campaignService.getCampaignById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CampaignResponse> updateCampaign(
            @PathVariable Long id,
            @Valid @RequestBody CreateCampaignRequest request) {
        log.info("Updating campaign: {}", id);
        CampaignResponse response = campaignService.updateCampaign(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCampaign(@PathVariable Long id) {
        log.info("Deleting campaign: {}", id);
        campaignService.deleteCampaign(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/schedule")
    public ResponseEntity<CampaignResponse> scheduleCampaign(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime scheduledAt) {
        log.info("Scheduling campaign {} for {}", id, scheduledAt);
        CampaignResponse response = campaignService.scheduleCampaign(id, scheduledAt);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/send")
    public ResponseEntity<CampaignResponse> sendCampaignNow(@PathVariable Long id) {
        log.info("Sending campaign immediately: {}", id);
        CampaignResponse response = campaignService.sendCampaignNow(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<CampaignResponse> cancelCampaign(@PathVariable Long id) {
        log.info("Cancelling campaign: {}", id);
        CampaignResponse response = campaignService.cancelCampaign(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/analytics")
    public ResponseEntity<CampaignAnalyticsResponse> getCampaignAnalytics(@PathVariable Long id) {
        log.info("Getting analytics for campaign: {}", id);
        CampaignAnalyticsResponse response = campaignService.getCampaignAnalytics(id);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/preview-segment")
    public ResponseEntity<SegmentPreviewResponse> previewSegment(@Valid @RequestBody CreateCampaignRequest request) {
        log.info("Previewing segment: {}", request.getSegmentType());
        SegmentPreviewResponse response = campaignService.previewSegment(request);
        return ResponseEntity.ok(response);
    }
}
