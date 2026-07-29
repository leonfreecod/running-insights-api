package br.com.leofe.runninginsightsapi.service;

import br.com.leofe.runninginsightsapi.dto.MetricsRecordsResponse;
import br.com.leofe.runninginsightsapi.entity.Workout;
import br.com.leofe.runninginsightsapi.repository.WorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetricsServiceRecordsTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 7, 28);
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-07-28T15:00:00Z"),
            ZoneId.of("America/Sao_Paulo")
    );

    @Mock
    private WorkoutRepository workoutRepository;

    private MetricsService metricsService;

    @BeforeEach
    void setUp() {
        metricsService = new MetricsService(workoutRepository, CLOCK);
    }

    @Test
    void returnsAllSixRecordTypes() {
        Workout longestDistance = workout(
                1, "2026-05-01", "42.20", 10000, 300, 170, 100, "3.0"
        );
        Workout bestPace = workout(
                2, "2026-05-02", "5.00", 1200, 245, 175, 50, "3.5"
        );
        Workout longestDuration = workout(
                3, "2026-05-03", "30.00", 12043, 401, 168, 200, "3.8"
        );
        Workout highestElevation = workout(
                4, "2026-05-04", "18.00", 6000, 333, 165, 780, "4.0"
        );
        Workout highestCadence = workout(
                5, "2026-05-05", "10.00", 2900, 290, 188, 80, "4.2"
        );
        Workout highestTrainingEffect = workout(
                6, "2026-05-06", "12.00", 3600, 300, 178, 120, "4.8"
        );
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(List.of(
                        longestDistance,
                        bestPace,
                        longestDuration,
                        highestElevation,
                        highestCadence,
                        highestTrainingEffect
                ));

        MetricsRecordsResponse response = metricsService.getRecords();

        assertThat(response.longestDistance().workoutId()).isEqualTo(1);
        assertThat(response.longestDistance().value())
                .isEqualByComparingTo("42.20");
        assertThat(response.bestPace().workoutId()).isEqualTo(2);
        assertThat(response.bestPace().value()).isEqualByComparingTo("245");
        assertThat(response.longestDuration().workoutId()).isEqualTo(3);
        assertThat(response.highestElevationGain().workoutId()).isEqualTo(4);
        assertThat(response.highestCadence().workoutId()).isEqualTo(5);
        assertThat(response.highestTrainingEffect().workoutId()).isEqualTo(6);
        assertThat(response.highestTrainingEffect().value())
                .isEqualByComparingTo("4.8");
        verify(workoutRepository)
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                );
    }

    @Test
    void ignoresNullZeroAndNegativeRecordValues() {
        Workout invalid = WorkoutTestFactory.workout(
                1,
                LocalDate.of(2026, 5, 1),
                "0.00",
                0,
                0,
                null,
                -1,
                0,
                "0.0"
        );
        Workout valid = WorkoutTestFactory.workout(
                2,
                LocalDate.of(2026, 5, 2),
                "5.00",
                1500,
                300,
                null,
                176,
                40,
                "3.2"
        );
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(List.of(invalid, valid));

        MetricsRecordsResponse response = metricsService.getRecords();

        assertThat(response.longestDistance().workoutId()).isEqualTo(2);
        assertThat(response.bestPace().workoutId()).isEqualTo(2);
        assertThat(response.longestDuration().workoutId()).isEqualTo(2);
        assertThat(response.highestElevationGain().workoutId()).isEqualTo(2);
        assertThat(response.highestCadence().workoutId()).isEqualTo(2);
        assertThat(response.highestTrainingEffect().workoutId()).isEqualTo(2);
    }

    @Test
    void resolvesTiesWithMostRecentWorkoutThenHighestId() {
        Workout older = workout(
                1, "2026-05-01", "20.00", 6000, 300, 175, 100, "4.0"
        );
        Workout recentLowerId = workout(
                2, "2026-05-10", "20.00", 6000, 300, 175, 100, "4.0"
        );
        Workout recentHigherId = workout(
                3, "2026-05-10", "20.00", 6000, 300, 175, 100, "4.0"
        );
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(List.of(older, recentLowerId, recentHigherId));

        MetricsRecordsResponse response = metricsService.getRecords();

        assertThat(response.longestDistance().workoutId()).isEqualTo(3);
        assertThat(response.bestPace().workoutId()).isEqualTo(3);
        assertThat(response.longestDuration().workoutId()).isEqualTo(3);
        assertThat(response.highestElevationGain().workoutId()).isEqualTo(3);
        assertThat(response.highestCadence().workoutId()).isEqualTo(3);
        assertThat(response.highestTrainingEffect().workoutId()).isEqualTo(3);
    }

    @Test
    void returnsNullForEveryRecordWhenHistoryIsEmpty() {
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(List.of());

        MetricsRecordsResponse response = metricsService.getRecords();

        assertThat(response.longestDistance()).isNull();
        assertThat(response.bestPace()).isNull();
        assertThat(response.longestDuration()).isNull();
        assertThat(response.highestElevationGain()).isNull();
        assertThat(response.highestCadence()).isNull();
        assertThat(response.highestTrainingEffect()).isNull();
    }

    private Workout workout(
            long id,
            String date,
            String distance,
            int duration,
            Integer pace,
            Integer cadence,
            Integer elevation,
            String trainingEffect
    ) {
        return WorkoutTestFactory.workout(
                id,
                LocalDate.parse(date),
                distance,
                duration,
                pace,
                145,
                cadence,
                elevation,
                trainingEffect
        );
    }
}
