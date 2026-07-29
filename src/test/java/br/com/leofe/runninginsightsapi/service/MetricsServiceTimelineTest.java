package br.com.leofe.runninginsightsapi.service;

import br.com.leofe.runninginsightsapi.dto.MetricsTimelinePointResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsTimelineResponse;
import br.com.leofe.runninginsightsapi.entity.Workout;
import br.com.leofe.runninginsightsapi.exception.InvalidMetricsParameterException;
import br.com.leofe.runninginsightsapi.repository.WorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetricsServiceTimelineTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate TODAY = LocalDate.of(2026, 7, 28);

    @Mock
    private WorkoutRepository workoutRepository;

    private MetricsService metricsService;

    @BeforeEach
    void setUp() {
        metricsService = serviceAt(TODAY);
    }

    @Test
    void groupsByDayAndFillsEmptyIntervals() {
        LocalDate startDate = LocalDate.of(2026, 7, 22);
        List<Workout> workouts = List.of(
                WorkoutTestFactory.workout(
                        1, startDate, "5.00", 1500, 140
                ),
                WorkoutTestFactory.workout(
                        2, startDate.plusDays(2), "10.00", 3100, 150
                )
        );
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        TODAY
                ))
                .thenReturn(workouts);

        MetricsTimelineResponse response = metricsService.getTimeline(
                "7",
                "day"
        );

        assertThat(response.points()).hasSize(7);
        assertThat(response.points())
                .extracting(MetricsTimelinePointResponse::startDate)
                .isSorted();
        assertThat(response.points().getFirst().totalWorkouts()).isOne();

        MetricsTimelinePointResponse emptyPoint = response.points().get(1);
        assertThat(emptyPoint.totalWorkouts()).isZero();
        assertThat(emptyPoint.totalDistanceKm()).isEqualByComparingTo("0.00");
        assertThat(emptyPoint.totalDurationSeconds()).isZero();
        assertThat(emptyPoint.weightedAveragePaceSecondsPerKm()).isNull();
        assertThat(emptyPoint.averageHeartRate()).isNull();
    }

    @Test
    void groupsWeeksFromMondayAndCalculatesWeightedMetrics() {
        LocalDate startDate = LocalDate.of(2026, 6, 29);
        List<Workout> workouts = List.of(
                WorkoutTestFactory.workout(
                        1, LocalDate.of(2026, 6, 30), "10.00", 3000, 140
                ),
                WorkoutTestFactory.workout(
                        2, LocalDate.of(2026, 7, 5), "5.00", 1800, null
                ),
                WorkoutTestFactory.workout(
                        3, LocalDate.of(2026, 7, 20), "8.00", 2400, 150
                )
        );
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        TODAY
                ))
                .thenReturn(workouts);

        MetricsTimelineResponse response = metricsService.getTimeline(
                "30",
                "week"
        );

        assertThat(response.points()).hasSize(5);
        MetricsTimelinePointResponse firstWeek = response.points().getFirst();
        assertThat(firstWeek.startDate()).isEqualTo(LocalDate.of(2026, 6, 29));
        assertThat(firstWeek.endDate()).isEqualTo(LocalDate.of(2026, 7, 5));
        assertThat(firstWeek.totalWorkouts()).isEqualTo(2);
        assertThat(firstWeek.totalDistanceKm()).isEqualByComparingTo("15.00");
        assertThat(firstWeek.weightedAveragePaceSecondsPerKm()).isEqualTo(320);
        assertThat(firstWeek.averageHeartRate()).isEqualTo(140);
        assertThat(response.points().getLast().endDate()).isEqualTo(TODAY);
    }

    @Test
    void groupsByMonthAndClipsBoundaryIntervals() {
        LocalDate startDate = LocalDate.of(2026, 4, 30);
        List<Workout> workouts = List.of(
                WorkoutTestFactory.workout(
                        1, startDate, "6.00", 1800, 142
                ),
                WorkoutTestFactory.workout(
                        2, LocalDate.of(2026, 6, 15), "12.00", 3600, 148
                )
        );
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        TODAY
                ))
                .thenReturn(workouts);

        MetricsTimelineResponse response = metricsService.getTimeline(
                "90",
                "month"
        );

        assertThat(response.points()).hasSize(4);
        assertThat(response.points().getFirst().startDate()).isEqualTo(startDate);
        assertThat(response.points().getFirst().endDate())
                .isEqualTo(LocalDate.of(2026, 4, 30));
        assertThat(response.points().getLast().startDate())
                .isEqualTo(LocalDate.of(2026, 7, 1));
        assertThat(response.points().getLast().endDate()).isEqualTo(TODAY);
    }

    @Test
    void handlesMonthAndYearTransition() {
        LocalDate currentDate = LocalDate.of(2027, 1, 10);
        LocalDate startDate = LocalDate.of(2026, 12, 12);
        MetricsService service = serviceAt(currentDate);
        when(workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        currentDate
                ))
                .thenReturn(List.of(
                        WorkoutTestFactory.workout(
                                1,
                                LocalDate.of(2026, 12, 31),
                                "5.00",
                                1500,
                                140
                        ),
                        WorkoutTestFactory.workout(
                                2,
                                LocalDate.of(2027, 1, 1),
                                "6.00",
                                1800,
                                145
                        )
                ));

        MetricsTimelineResponse response = service.getTimeline("30", "month");

        assertThat(response.points()).hasSize(2);
        assertThat(response.points().getFirst().startDate()).isEqualTo(startDate);
        assertThat(response.points().getFirst().endDate())
                .isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(response.points().getLast().startDate())
                .isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(response.points().getLast().endDate()).isEqualTo(currentDate);
    }

    @Test
    void usesEarliestWorkoutForAllAndFillsEveryMonth() {
        LocalDate earliestDate = LocalDate.of(2025, 11, 15);
        List<Workout> workouts = List.of(
                WorkoutTestFactory.workout(
                        1, earliestDate, "8.00", 2400, 142
                ),
                WorkoutTestFactory.workout(
                        2, LocalDate.of(2026, 7, 2), "10.00", 3000, 148
                )
        );
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(workouts);

        MetricsTimelineResponse response = metricsService.getTimeline(
                "all",
                "month"
        );

        assertThat(response.startDate()).isEqualTo(earliestDate);
        assertThat(response.points()).hasSize(9);
        assertThat(response.points().getFirst().startDate())
                .isEqualTo(earliestDate);
        assertThat(response.points().getLast().endDate()).isEqualTo(TODAY);
        assertThat(response.points().stream()
                .filter(point -> point.totalWorkouts() == 0))
                .hasSize(7);
    }

    @Test
    void returnsNoPointsForEmptyAllHistory() {
        when(workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                        TODAY
                ))
                .thenReturn(List.of());

        MetricsTimelineResponse response = metricsService.getTimeline(
                "all",
                "month"
        );

        assertThat(response.startDate()).isNull();
        assertThat(response.endDate()).isEqualTo(TODAY);
        assertThat(response.points()).isEmpty();
    }

    @Test
    void rejectsInvalidTimelineParametersBeforeQueryingTheRepository() {
        assertThatThrownBy(() -> metricsService.getTimeline("14", "week"))
                .isInstanceOf(InvalidMetricsParameterException.class);
        assertThatThrownBy(() -> metricsService.getTimeline("30", "quarter"))
                .isInstanceOf(InvalidMetricsParameterException.class);
        verifyNoInteractions(workoutRepository);
    }

    private MetricsService serviceAt(LocalDate date) {
        Clock clock = Clock.fixed(
                date.atTime(12, 0).atZone(ZONE).toInstant(),
                ZONE
        );
        return new MetricsService(workoutRepository, clock);
    }
}
