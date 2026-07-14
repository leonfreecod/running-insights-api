package br.com.leofe.runninginsightsapi.controller;

import br.com.leofe.runninginsightsapi.dto.WorkoutRequest;
import br.com.leofe.runninginsightsapi.dto.WorkoutResponse;
import br.com.leofe.runninginsightsapi.service.WorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workouts")
@CrossOrigin(
        origins = "${app.cors.allowed-origin:http://localhost:5173}"
)
@RequiredArgsConstructor
public class WorkoutController {

    private final WorkoutService workoutService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutResponse create(@Valid @RequestBody WorkoutRequest request) {
        return workoutService.create(request);
    }

    @GetMapping
    public List<WorkoutResponse> findAll() {
        return workoutService.findAll();
    }

    @GetMapping("/{id}")
    public WorkoutResponse findById(@PathVariable Long id) {
        return workoutService.findById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        workoutService.deleteById(id);
    }

    @PutMapping("/{id}")
    public WorkoutResponse update(
            @PathVariable Long id,
            @Valid @RequestBody WorkoutRequest request
    ) {
        return workoutService.update(id, request);
    }

}