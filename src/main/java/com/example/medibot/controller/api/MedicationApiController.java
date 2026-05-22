package com.example.medibot.controller.api;

import com.example.medibot.dto.AddMedicationRequest;
import com.example.medibot.dto.CourseResponse;
import com.example.medibot.dto.MedicationResponse;
import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.enums.TimeOfDay;
import com.example.medibot.service.CourseService;
import com.example.medibot.service.MedicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/medications")
@RequiredArgsConstructor
public class MedicationApiController {

    private final MedicationService medicationService;
    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<List<MedicationResponse>> getMedications(
            @AuthenticationPrincipal User user) {
        List<MedicationResponse> list = medicationService.findByUserId(user.getId()).stream()
                .map(MedicationResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicationResponse> getMedication(@PathVariable Long id) {
        return medicationService.findById(id)
                .map(m -> ResponseEntity.ok(MedicationResponse.from(m)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> addMedication(@AuthenticationPrincipal User user,
                                           @RequestBody AddMedicationRequest request) {
        if (request.getTimesOfDay() == null || request.getTimesOfDay().isEmpty()) {
            return ResponseEntity.badRequest().body("Выберите хотя бы одно время приёма");
        }

        Set<TimeOfDay> times = request.getTimesOfDay().stream()
                .map(TimeOfDay::valueOf)
                .collect(Collectors.toSet());

        Medication medication = medicationService.createMedication(
                user, request.getName(), request.getTabletsCount(),
                request.getMealRelation(), times);

        courseService.createCourse(medication, user, request.getDurationDays());

        return ResponseEntity.ok(MedicationResponse.from(medication));
    }
}
