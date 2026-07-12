package br.com.leofe.runninginsightsapi.service;

import br.com.leofe.runninginsightsapi.dto.WorkoutRequest;
import br.com.leofe.runninginsightsapi.dto.WorkoutResponse;
import br.com.leofe.runninginsightsapi.entity.Workout;
import br.com.leofe.runninginsightsapi.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.leofe.runninginsightsapi.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository workoutRepository;

    @Transactional
    public WorkoutResponse create(WorkoutRequest request) {
        Integer averagePace = calculateAveragePace(
                request.durationSeconds(),
                request.distanceKm()
        );

        Workout workout = Workout.builder()
                .workoutDate(request.workoutDate())
                .title(request.title())
                .distanceKm(request.distanceKm())
                .durationSeconds(request.durationSeconds())
                .averagePaceSecondsPerKm(averagePace)
                .averageHeartRate(request.averageHeartRate())
                .cadence(request.cadence())
                .elevationGain(request.elevationGain())
                .trainingEffect(request.trainingEffect())
                .perceivedEffort(request.perceivedEffort())
                .createdAt(LocalDateTime.now())
                .build();

        Workout savedWorkout = workoutRepository.save(workout);

        return toResponse(savedWorkout);
    }

    @Transactional(readOnly = true)
    public List<WorkoutResponse> findAll() {
        return workoutRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkoutResponse findById(Long id) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workout not found with id: " + id));

        return toResponse(workout);
    }

    @Transactional
    public void deleteById(Long id) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found with id: " + id));

        workoutRepository.delete(workout);
    }

    @Transactional
    public WorkoutResponse update(Long id, WorkoutRequest request) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found with id: " + id));

        Integer averagePace = calculateAveragePace(
                request.durationSeconds(),
                request.distanceKm()
        );

        workout.setWorkoutDate(request.workoutDate());
        workout.setTitle(request.title());
        workout.setDistanceKm(request.distanceKm());
        workout.setDurationSeconds(request.durationSeconds());
        workout.setAveragePaceSecondsPerKm(averagePace);
        workout.setAverageHeartRate(request.averageHeartRate());
        workout.setCadence(request.cadence());
        workout.setElevationGain(request.elevationGain());
        workout.setTrainingEffect(request.trainingEffect());
        workout.setPerceivedEffort(request.perceivedEffort());

        Workout updatedWorkout = workoutRepository.save(workout);

        return toResponse(updatedWorkout);
    }

    private Integer calculateAveragePace(Integer durationSeconds, BigDecimal distanceKm) {
        return BigDecimal.valueOf(durationSeconds)
                .divide(distanceKm, 0, RoundingMode.HALF_UP)
                .intValue();
    }

    private WorkoutResponse toResponse(Workout workout) {
        return new WorkoutResponse(
                workout.getId(),
                workout.getWorkoutDate(),
                workout.getTitle(),
                workout.getDistanceKm(),
                workout.getDurationSeconds(),
                workout.getAveragePaceSecondsPerKm(),
                workout.getAverageHeartRate(),
                workout.getCadence(),
                workout.getElevationGain(),
                workout.getTrainingEffect(),
                workout.getPerceivedEffort(),
                workout.getCreatedAt()
        );
    }
}