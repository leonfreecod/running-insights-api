package br.com.leofe.runninginsightsapi.service;

import br.com.leofe.runninginsightsapi.analytics.AnalyticsPeriod;
import br.com.leofe.runninginsightsapi.analytics.TimelineGroupBy;
import br.com.leofe.runninginsightsapi.dto.MetricRecordResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsProgressResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsRecordsResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsSummaryResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsTimelinePointResponse;
import br.com.leofe.runninginsightsapi.dto.MetricsTimelineResponse;
import br.com.leofe.runninginsightsapi.entity.Workout;
import br.com.leofe.runninginsightsapi.repository.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Service
public class MetricsService {

    private final WorkoutRepository workoutRepository;
    private final Clock clock;

    public MetricsService(WorkoutRepository workoutRepository, Clock clock) {
        this.workoutRepository = workoutRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public MetricsSummaryResponse getSummary() {
        AggregatedMetrics metrics = aggregate(workoutRepository.findAll());

        return new MetricsSummaryResponse(
                metrics.totalWorkouts(),
                metrics.totalDistanceKm(),
                metrics.totalDurationSeconds(),
                metrics.weightedAveragePaceSecondsPerKm(),
                metrics.longestWorkoutKm(),
                metrics.averageHeartRate()
        );
    }

    @Transactional(readOnly = true)
    public MetricsProgressResponse getProgress(String periodValue) {
        AnalyticsPeriod period = AnalyticsPeriod.from(periodValue);
        LocalDate endDate = LocalDate.now(clock);
        PeriodWorkouts periodWorkouts = loadPeriodWorkouts(period, endDate);
        AggregatedMetrics metrics = aggregate(periodWorkouts.workouts());

        return new MetricsProgressResponse(
                period.value(),
                periodWorkouts.startDate(),
                endDate,
                metrics.totalWorkouts(),
                metrics.totalDistanceKm(),
                metrics.totalDurationSeconds(),
                metrics.weightedAveragePaceSecondsPerKm(),
                metrics.averageHeartRate(),
                metrics.longestWorkoutKm()
        );
    }

    @Transactional(readOnly = true)
    public MetricsTimelineResponse getTimeline(
            String periodValue,
            String groupByValue
    ) {
        AnalyticsPeriod period = AnalyticsPeriod.from(periodValue);
        TimelineGroupBy groupBy = TimelineGroupBy.from(groupByValue);
        LocalDate endDate = LocalDate.now(clock);
        PeriodWorkouts periodWorkouts = loadPeriodWorkouts(period, endDate);

        List<MetricsTimelinePointResponse> points = buildTimelinePoints(
                periodWorkouts.startDate(),
                endDate,
                periodWorkouts.workouts(),
                groupBy
        );

        return new MetricsTimelineResponse(
                period.value(),
                groupBy.value(),
                periodWorkouts.startDate(),
                endDate,
                points
        );
    }

    @Transactional(readOnly = true)
    public MetricsRecordsResponse getRecords() {
        LocalDate today = LocalDate.now(clock);
        List<Workout> workouts = workoutRepository
                .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(today);

        return new MetricsRecordsResponse(
                findRecord(workouts, Workout::getDistanceKm, false),
                findRecord(
                        workouts,
                        workout -> toBigDecimal(
                                workout.getAveragePaceSecondsPerKm()
                        ),
                        true
                ),
                findRecord(
                        workouts,
                        workout -> toBigDecimal(workout.getDurationSeconds()),
                        false
                ),
                findRecord(
                        workouts,
                        workout -> toBigDecimal(workout.getElevationGain()),
                        false
                ),
                findRecord(
                        workouts,
                        workout -> toBigDecimal(workout.getCadence()),
                        false
                ),
                findRecord(workouts, Workout::getTrainingEffect, false)
        );
    }

    private PeriodWorkouts loadPeriodWorkouts(
            AnalyticsPeriod period,
            LocalDate endDate
    ) {
        if (period.isAll()) {
            List<Workout> workouts = workoutRepository
                    .findAllByWorkoutDateLessThanEqualOrderByWorkoutDateAscIdAsc(
                            endDate
                    );
            LocalDate startDate = workouts.isEmpty()
                    ? null
                    : workouts.getFirst().getWorkoutDate();
            return new PeriodWorkouts(startDate, workouts);
        }

        LocalDate startDate = period.startDate(endDate);
        List<Workout> workouts = workoutRepository
                .findAllByWorkoutDateBetweenOrderByWorkoutDateAscIdAsc(
                        startDate,
                        endDate
                );
        return new PeriodWorkouts(startDate, workouts);
    }

    private List<MetricsTimelinePointResponse> buildTimelinePoints(
            LocalDate startDate,
            LocalDate endDate,
            List<Workout> workouts,
            TimelineGroupBy groupBy
    ) {
        if (startDate == null) {
            return List.of();
        }

        List<MetricsTimelinePointResponse> points = new ArrayList<>();
        LocalDate bucketStart = groupBy.bucketStart(startDate);

        while (!bucketStart.isAfter(endDate)) {
            LocalDate currentBucketStart = bucketStart;
            LocalDate bucketEnd = groupBy.bucketEnd(currentBucketStart);
            LocalDate intervalStart = currentBucketStart.isBefore(startDate)
                    ? startDate
                    : currentBucketStart;
            LocalDate intervalEnd = bucketEnd.isAfter(endDate)
                    ? endDate
                    : bucketEnd;

            List<Workout> bucketWorkouts = workouts.stream()
                    .filter(workout -> groupBy
                            .bucketStart(workout.getWorkoutDate())
                            .equals(currentBucketStart))
                    .toList();
            AggregatedMetrics metrics = aggregate(bucketWorkouts);

            points.add(new MetricsTimelinePointResponse(
                    groupBy.label(intervalStart, intervalEnd),
                    intervalStart,
                    intervalEnd,
                    metrics.totalWorkouts(),
                    metrics.totalDistanceKm(),
                    metrics.totalDurationSeconds(),
                    metrics.weightedAveragePaceSecondsPerKm(),
                    metrics.averageHeartRate()
            ));

            bucketStart = groupBy.nextBucket(bucketStart);
        }

        return List.copyOf(points);
    }

    private AggregatedMetrics aggregate(List<Workout> workouts) {
        BigDecimal totalDistanceKm = BigDecimal.ZERO;
        long totalDurationSeconds = 0L;
        BigDecimal longestWorkoutKm = BigDecimal.ZERO;
        long heartRateSum = 0L;
        long workoutsWithValidHeartRate = 0L;

        for (Workout workout : workouts) {
            BigDecimal distanceKm = workout.getDistanceKm();
            Integer durationSeconds = workout.getDurationSeconds();

            if (distanceKm != null) {
                totalDistanceKm = totalDistanceKm.add(distanceKm);
                if (distanceKm.compareTo(longestWorkoutKm) > 0) {
                    longestWorkoutKm = distanceKm;
                }
            }

            if (durationSeconds != null) {
                totalDurationSeconds += durationSeconds;
            }

            Integer heartRate = workout.getAverageHeartRate();
            if (heartRate != null && heartRate > 0) {
                heartRateSum += heartRate;
                workoutsWithValidHeartRate++;
            }
        }

        BigDecimal normalizedDistance = normalizeDistance(totalDistanceKm);

        return new AggregatedMetrics(
                workouts.size(),
                normalizedDistance,
                totalDurationSeconds,
                calculateWeightedAveragePace(
                        totalDurationSeconds,
                        normalizedDistance
                ),
                calculateAverageHeartRate(
                        heartRateSum,
                        workoutsWithValidHeartRate
                ),
                normalizeDistance(longestWorkoutKm)
        );
    }

    private MetricRecordResponse findRecord(
            List<Workout> workouts,
            Function<Workout, BigDecimal> valueExtractor,
            boolean lowerIsBetter
    ) {
        Workout selectedWorkout = null;
        BigDecimal selectedValue = null;

        for (Workout workout : workouts) {
            BigDecimal value = valueExtractor.apply(workout);
            if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            if (selectedValue == null) {
                selectedWorkout = workout;
                selectedValue = value;
                continue;
            }

            int comparison = value.compareTo(selectedValue);
            boolean isBetter = lowerIsBetter
                    ? comparison < 0
                    : comparison > 0;

            if (isBetter || (comparison == 0
                    && isMoreRecent(workout, selectedWorkout))) {
                selectedWorkout = workout;
                selectedValue = value;
            }
        }

        if (selectedWorkout == null) {
            return null;
        }

        return new MetricRecordResponse(
                selectedValue,
                selectedWorkout.getId(),
                selectedWorkout.getTitle(),
                selectedWorkout.getWorkoutDate()
        );
    }

    private boolean isMoreRecent(Workout candidate, Workout selected) {
        int dateComparison = candidate.getWorkoutDate()
                .compareTo(selected.getWorkoutDate());
        if (dateComparison != 0) {
            return dateComparison > 0;
        }

        long candidateId = candidate.getId() == null
                ? Long.MIN_VALUE
                : candidate.getId();
        long selectedId = selected.getId() == null
                ? Long.MIN_VALUE
                : selected.getId();
        return candidateId > selectedId;
    }

    private BigDecimal normalizeDistance(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal toBigDecimal(Integer value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    private Integer calculateWeightedAveragePace(
            long totalDurationSeconds,
            BigDecimal totalDistanceKm
    ) {
        if (totalDistanceKm.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        return BigDecimal.valueOf(totalDurationSeconds)
                .divide(totalDistanceKm, 0, RoundingMode.HALF_UP)
                .intValueExact();
    }

    private Integer calculateAverageHeartRate(
            long heartRateSum,
            long workoutsWithValidHeartRate
    ) {
        if (workoutsWithValidHeartRate == 0) {
            return null;
        }

        return BigDecimal.valueOf(heartRateSum)
                .divide(
                        BigDecimal.valueOf(workoutsWithValidHeartRate),
                        0,
                        RoundingMode.HALF_UP
                )
                .intValueExact();
    }

    private record PeriodWorkouts(
            LocalDate startDate,
            List<Workout> workouts
    ) {
    }

    private record AggregatedMetrics(
            long totalWorkouts,
            BigDecimal totalDistanceKm,
            long totalDurationSeconds,
            Integer weightedAveragePaceSecondsPerKm,
            Integer averageHeartRate,
            BigDecimal longestWorkoutKm
    ) {
    }
}
