package br.com.leofe.runninginsightsapi.controller;

import br.com.leofe.runninginsightsapi.dto.MetricsProgressResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsRecordsResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsSummaryResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsTimelineResponse;
import br.com.leofe.runninginsightsapi.service.MetricsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/metrics")
@CrossOrigin(
        origins = "${app.cors.allowed-origin:http://localhost:5173}"
)
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/summary")
    public ResponseEntity<MetricsSummaryResponse> getSummary() {
        return ResponseEntity.ok(metricsService.getSummary());
    }

    @GetMapping("/progress")
    public ResponseEntity<MetricsProgressResponse> getProgress(
            @RequestParam String period
    ) {
        return ResponseEntity.ok(metricsService.getProgress(period));
    }

    @GetMapping("/timeline")
    public ResponseEntity<MetricsTimelineResponse> getTimeline(
            @RequestParam String period,
            @RequestParam String groupBy
    ) {
        return ResponseEntity.ok(metricsService.getTimeline(period, groupBy));
    }

    @GetMapping("/records")
    public ResponseEntity<MetricsRecordsResponse> getRecords() {
        return ResponseEntity.ok(metricsService.getRecords());
    }
}
