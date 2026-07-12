package br.com.leofe.runninginsightsapi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record WorkoutResponse(
        Long id,
        LocalDate workoutDate,
        String title,
        BigDecimal distanceKm,
        Integer durationSeconds,
        Integer averagePaceSecondsPerKm,
        Integer averageHeartRate,
        Integer cadence,
        Integer elevationGain,
        BigDecimal trainingEffect,
        Integer perceivedEffort,
        LocalDateTime createdAt
) {
}