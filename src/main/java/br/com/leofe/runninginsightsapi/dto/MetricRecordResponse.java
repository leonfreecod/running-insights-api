package br.com.leofe.runninginsightsapi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetricRecordResponse(
        BigDecimal value,
        Long workoutId,
        String title,
        LocalDate workoutDate
) {
}
