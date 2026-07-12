package br.com.leofe.runninginsightsapi.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WorkoutRequest(

        @NotNull
        LocalDate workoutDate,

        @NotBlank
        @Size(max = 120)
        String title,

        @NotNull
        @Positive
        BigDecimal distanceKm,

        @NotNull
        @Positive
        Integer durationSeconds,

        @Positive
        Integer averageHeartRate,

        @Positive
        Integer cadence,

        @PositiveOrZero
        Integer elevationGain,

        @DecimalMin("0.0")
        @DecimalMax("5.0")
        BigDecimal trainingEffect,

        @Min(1)
        @Max(10)
        Integer perceivedEffort
) {
}