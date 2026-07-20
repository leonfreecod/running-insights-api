package br.com.leofe.runninginsightsapi.dto;

import java.math.BigDecimal;

public record MetricsSummaryResponse(
        long totalWorkouts,
        BigDecimal totalDistanceKm,
        long totalDurationSeconds,
        Integer averagePaceSecondsPerKm,
        BigDecimal longestWorkoutKm,
        Integer averageHeartRate
) {
}