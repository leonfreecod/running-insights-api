CREATE TABLE workouts (
                          id BIGSERIAL PRIMARY KEY,
                          workout_date DATE NOT NULL,
                          title VARCHAR(120) NOT NULL,
                          distance_km NUMERIC(6,2) NOT NULL,
                          duration_seconds INTEGER NOT NULL,
                          average_pace_seconds_per_km INTEGER NOT NULL,
                          average_heart_rate INTEGER,
                          cadence INTEGER,
                          elevation_gain INTEGER,
                          training_effect NUMERIC(3,1),
                          perceived_effort INTEGER,
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);