package br.com.leofe.runninginsightsapi.service;

import br.com.leofe.runninginsightsapi.dto.MetricsSummaryResponse;
import br.com.leofe.runninginsightsapi.entity.Workout;
import br.com.leofe.runninginsightsapi.repository.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MetricsService {

    private final WorkoutRepository workoutRepository;

    public MetricsService(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @Transactional(readOnly = true)
    public MetricsSummaryResponse getSummary() {
        List<Workout> workouts = workoutRepository.findAll();

        long totalWorkouts = workouts.size();
        BigDecimal totalDistanceKm = BigDecimal.ZERO;
        long totalDurationSeconds = 0L;
        BigDecimal longestWorkoutKm = BigDecimal.ZERO;

        long heartRateSum = 0L;
        long workoutsWithHeartRate = 0L;

        for (Workout workout : workouts) {
            totalDistanceKm = totalDistanceKm.add(workout.getDistanceKm());
            totalDurationSeconds += workout.getDurationSeconds();

            if (workout.getDistanceKm().compareTo(longestWorkoutKm) > 0) {
                longestWorkoutKm = workout.getDistanceKm();
            }

            if (workout.getAverageHeartRate() != null) {
                heartRateSum += workout.getAverageHeartRate();
                workoutsWithHeartRate++;
            }
        }

        Integer averagePaceSecondsPerKm =
                calculateAveragePace(totalDurationSeconds, totalDistanceKm);

        Integer averageHeartRate =
                calculateAverageHeartRate(heartRateSum, workoutsWithHeartRate);

        return new MetricsSummaryResponse(
                totalWorkouts,
                totalDistanceKm,
                totalDurationSeconds,
                averagePaceSecondsPerKm,
                longestWorkoutKm,
                averageHeartRate
        );
    }

    private Integer calculateAveragePace(
            long totalDurationSeconds,
            BigDecimal totalDistanceKm
    ) {
        if (totalDistanceKm.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        return BigDecimal.valueOf(totalDurationSeconds)
                .divide(totalDistanceKm, 0, RoundingMode.HALF_UP)
                .intValueExact();
    }

    private Integer calculateAverageHeartRate(
            long heartRateSum,
            long workoutsWithHeartRate
    ) {
        if (workoutsWithHeartRate == 0) {
            return null;
        }

        return Math.toIntExact(
                Math.round((double) heartRateSum / workoutsWithHeartRate)
        );
    }
}