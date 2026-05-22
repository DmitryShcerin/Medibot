package com.example.medibot.controller.api;

import com.example.medibot.dto.CourseResponse;
import com.example.medibot.entity.Course;
import com.example.medibot.entity.User;
import com.example.medibot.enums.CourseStatus;
import com.example.medibot.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseApiController {

    private final CourseService courseService;

    @GetMapping
    public ResponseEntity<Map<String, List<CourseResponse>>> getCourses(
            @AuthenticationPrincipal User user) {
        List<CourseResponse> active = courseService.getActiveCourses(user.getId()).stream()
                .map(CourseResponse::from).collect(Collectors.toList());
        List<CourseResponse> completed = courseService.getCompletedCourses(user.getId()).stream()
                .map(CourseResponse::from).collect(Collectors.toList());
        List<CourseResponse> planned = courseService.getPlannedCourses(user.getId()).stream()
                .map(CourseResponse::from).collect(Collectors.toList());
        List<CourseResponse> today = courseService.getActiveCoursesForToday(user.getId()).stream()
                .map(CourseResponse::from).collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "active", active,
                "completed", completed,
                "planned", planned,
                "today", today
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourse(@PathVariable Long id) {
        return courseService.findById(id)
                .map(c -> ResponseEntity.ok(CourseResponse.from(c)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> complete(@PathVariable Long id) {
        return courseService.findById(id)
                .map(c -> { courseService.completeCourse(c); return ResponseEntity.ok().<Void>build(); })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/repeat")
    public ResponseEntity<?> repeat(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer days = body.get("repeatAfterDays");
        if (days == null || days <= 0) {
            return ResponseEntity.badRequest().build();
        }
        return courseService.findById(id)
                .map(c -> {
                    courseService.createRepeatedCourse(c, days);
                    return ResponseEntity.ok().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/cancel-planned")
    public ResponseEntity<Void> cancelPlanned(@PathVariable Long id) {
        courseService.cancelPlannedCourse(id);
        return ResponseEntity.ok().build();
    }
}
