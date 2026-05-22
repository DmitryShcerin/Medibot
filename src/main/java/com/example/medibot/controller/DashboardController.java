package com.example.medibot.controller;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.User;
import com.example.medibot.service.CourseService;
import com.example.medibot.service.IntakeService;
import com.example.medibot.service.MedicationService;
import com.example.medibot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final CourseService courseService;
    private final MedicationService medicationService;
    private final IntakeService intakeService;

    @GetMapping("/")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        List<Course> activeCourses = courseService.getActiveCourses(user.getId());
        List<Course> todayCourses = courseService.getActiveCoursesForToday(user.getId());
        int completedCount = courseService.getCompletedCourses(user.getId()).size();
        int plannedCount = courseService.getPlannedCourses(user.getId()).size();
        var stats = intakeService.getStatistics(user.getId());

        model.addAttribute("activeCourses", activeCourses);
        model.addAttribute("todayCourses", todayCourses);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("plannedCount", plannedCount);
        model.addAttribute("stats", stats);
        model.addAttribute("activeTab", "dashboard");
        return "index";
    }
}
