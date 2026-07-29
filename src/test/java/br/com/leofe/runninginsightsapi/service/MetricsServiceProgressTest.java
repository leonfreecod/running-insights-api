package br.com.leofe.runninginsightsapi.service;

import br.com.leofe.runninginsightsapi.dto.MetricsProgressResponse;
import br.com.leofe.runninginsightsapi.entity.Workout;
import br.com.leofe.runninginsightsapi.exception.InvalidMetricsParameterException;
import br.com.leofe.runninginsightsapi.repository.WorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetricsServiceProgressTest {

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

    @ParameterizedTest
    @CsvSource({
            "7, 2026-07-22",
            "30, 2026-06-29",
            "90, 2026-04-30"
    })
    void resolvesFixedPeriodBoundaries(String period, LocalDate expectedStart) {
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        expectedStart,
                        TODAY
                ))
                .thenReturn(List.of());

        MetricsProgressResponse response = metricsService.getProgress(period);

        assertThat(response.period()).isEqualTo(period);
        assertThat(response.startDate()).isEqualTo(expectedStart);
        assertThat(response.endDate()).isEqualTo(TODAY);
    }

    @Test
    void aggregatesMultipleWorkoutsWithWeightedPaceAndValidHeartRateOnly() {
        LocalDate startDate = LocalDate.of(2026, 6, 29);
        List<Workout> workouts = List.of(
                WorkoutTestFactory.workout(
                        1, LocalDate.of(2026, 7, 1), "10.00", 3000, 140
                ),
                WorkoutTestFactory.workout(
                        2, LocalDate.of(2026, 7, 10), "5.00", 1800, null
                ),
                WorkoutTestFactory.workout(
                        3, LocalDate.of(2026, 7, 20), "15.00", 4200, 150
                )
        );
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        TODAY
                ))
                .thenReturn(workouts);

        MetricsProgressResponse response = metricsService.getProgress("30");

        assertThat(response.totalWorkouts()).isEqualTo(3);
        assertThat(response.totalDistanceKm()).isEqualByComparingTo("30.00");
        assertThat(response.totalDurationSeconds()).isEqualTo(9000);
        assertThat(response.weightedAveragePaceSecondsPerKm()).isEqualTo(300);
        assertThat(response.averageHeartRate()).isEqualTo(145);
        assertThat(response.longestWorkoutKm()).isEqualByComparingTo("15.00");
    }

    @Test
    void returnsNeutralValuesForEmptyFixedPeriod() {
        LocalDate startDate = LocalDate.of(2026, 7, 22);
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        TODAY
                ))
                .thenReturn(List.of());

        MetricsProgressResponse response = metricsService.getProgress("7");

        assertThat(response.totalWorkouts()).isZero();
        assertThat(response.totalDistanceKm()).isEqualByComparingTo("0.00");
        assertThat(response.totalDurationSeconds()).isZero();
        assertThat(response.weightedAveragePaceSecondsPerKm()).isNull();
        assertThat(response.averageHeartRate()).isNull();
        assertThat(response.longestWorkoutKm()).isEqualByComparingTo("0.00");
    }

    @Test
    void returnsSingleWorkoutMetrics() {
        LocalDate startDate = LocalDate.of(2026, 7, 22);
        Workout workout = WorkoutTestFactory.workout(
                1, TODAY, "7.50", 2250, 152
        );
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        TODAY
                ))
                .thenReturn(List.of(workout));

        MetricsProgressResponse response = metricsService.getProgress("7");

        assertThat(response.totalWorkouts()).isOne();
        assertThat(response.totalDistanceKm()).isEqualByComparingTo("7.50");
        assertThat(response.weightedAveragePaceSecondsPerKm()).isEqualTo(300);
        assertThat(response.averageHeartRate()).isEqualTo(152);
        assertThat(response.longestWorkoutKm()).isEqualByComparingTo("7.50");
    }

    @Test
    void avoidsDivisionByZeroWhenTotalDistanceIsZero() {
        LocalDate startDate = LocalDate.of(2026, 7, 22);
        Workout workout = WorkoutTestFactory.workout(
                1, TODAY, "0.00", 600, null
        );
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        TODAY
                ))
                .thenReturn(List.of(workout));

        MetricsProgressResponse response = metricsService.getProgress("7");

        assertThat(response.totalWorkouts()).isOne();
        assertThat(response.totalDistanceKm()).isEqualByComparingTo("0.00");
        assertThat(response.totalDurationSeconds()).isEqualTo(600);
        assertThat(response.weightedAveragePaceSecondsPerKm()).isNull();
    }

    @Test
    void usesEarliestWorkoutAsAllPeriodStart() {
        List<Workout> workouts = List.of(
                WorkoutTestFactory.workout(
                        1, LocalDate.of(2025, 11, 15), "8.00", 2400, 145
                ),
                WorkoutTestFactory.workout(
                        2, LocalDate.of(2026, 7, 1), "10.00", 3000, 150
                )
        );
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(workouts);

        MetricsProgressResponse response = metricsService.getProgress("all");

        assertThat(response.period()).isEqualTo("all");
        assertThat(response.startDate()).isEqualTo(LocalDate.of(2025, 11, 15));
        assertThat(response.endDate()).isEqualTo(TODAY);
        assertThat(response.totalWorkouts()).isEqualTo(2);
        verify(workoutRepository)
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                );
    }

    @Test
    void returnsNullStartForEmptyAllPeriod() {
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(List.of());

        MetricsProgressResponse response = metricsService.getProgress("all");

        assertThat(response.startDate()).isNull();
        assertThat(response.totalWorkouts()).isZero();
    }

    @Test
    void rejectsInvalidPeriodBeforeQueryingTheRepository() {
        assertThatThrownBy(() -> metricsService.getProgress("14"))
                .isInstanceOf(InvalidMetricsParameterException.class)
                .hasMessageContaining("7, 30, 90, all");
        verifyNoInteractions(workoutRepository);
    }
}
