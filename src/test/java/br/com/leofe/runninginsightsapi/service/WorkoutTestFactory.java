package br.com.leofe.runninginsightsapi.service;

import br.com.leofe.runninginsightsapi.entity.Workout;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

final class WorkoutTestFactory {

    private WorkoutTestFactory() {
    }

    static Workout workout(
            long id,
            LocalDate date,
            String distanceKm,
            int durationSeconds,
            Integer pace,
            Integer heartRate,
            Integer cadence,
            Integer elevationGain,
            String trainingEffect
    ) {
        return Workout.builder()
                .id(id)
                .workoutDate(date)
                .title("Treino " + id)
                .distanceKm(new BigDecimal(distanceKm))
                .durationSeconds(durationSeconds)
                .averagePaceSecondsPerKm(pace)
                .averageHeartRate(heartRate)
                .cadence(cadence)
                .elevationGain(elevationGain)
                .trainingEffect(trainingEffect == null
                        ? null
                        : new BigDecimal(trainingEffect))
                .createdAt(date.atStartOfDay())
                .build();
    }

    static Workout workout(
            long id,
            LocalDate date,
            String distanceKm,
            int durationSeconds,
            Integer heartRate
    ) {
        BigDecimal distance = new BigDecimal(distanceKm);
        Integer pace = distance.compareTo(BigDecimal.ZERO) <= 0
                ? 0
                : BigDecimal.valueOf(durationSeconds)
                .divide(distance, 0, RoundingMode.HALF_UP)
                .intValueExact();

        return workout(
                id,
                date,
                distanceKm,
                durationSeconds,
                pace,
                heartRate,
                null,
                null,
                null
        );
    }
}
