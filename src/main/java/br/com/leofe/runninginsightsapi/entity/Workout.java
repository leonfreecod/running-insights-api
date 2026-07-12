package br.com.leofe.runninginsightsapi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "workouts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workout_date", nullable = false)
    private LocalDate workoutDate;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(name = "distance_km", nullable = false, precision = 6, scale = 2)
    private BigDecimal distanceKm;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds;

    @Column(name = "average_pace_seconds_per_km", nullable = false)
    private Integer averagePaceSecondsPerKm;

    @Column(name = "average_heart_rate")
    private Integer averageHeartRate;

    private Integer cadence;

    @Column(name = "elevation_gain")
    private Integer elevationGain;

    @Column(name = "training_effect", precision = 3, scale = 1)
    private BigDecimal trainingEffect;

    @Column(name = "perceived_effort")
    private Integer perceivedEffort;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}