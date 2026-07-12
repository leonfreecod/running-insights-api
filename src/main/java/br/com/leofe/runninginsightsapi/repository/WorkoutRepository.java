package br.com.leofe.runninginsightsapi.repository;

import br.com.leofe.runninginsightsapi.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {
}