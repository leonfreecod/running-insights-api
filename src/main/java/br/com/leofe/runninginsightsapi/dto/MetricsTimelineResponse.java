package br.com.leofe.runninginsightsapi.dto;

import java.time.LocalDate;
import java.util.List;

public record MetricsTimelineResponse(
        String period,
        String groupBy,
        LocalDate startDate,
        LocalDate endDate,
        List<MetricsTimelinePointResponse> points
) {
}
