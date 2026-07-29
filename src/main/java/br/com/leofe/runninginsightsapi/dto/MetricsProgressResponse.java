package br.com.leofe.runninginsightsapi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetricsProgressResponse(
        String period,
        LocalDate startDate,
        LocalDate endDate,
        long totalWorkouts,
        BigDecimal totalDistanceKm,
        long totalDurationSeconds,
        Integer weightedAveragePaceSecondsPerKm,
        Integer averageHeartRate,
        BigDecimal longestWorkoutKm
) {
}
