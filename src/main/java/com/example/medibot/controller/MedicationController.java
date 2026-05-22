package com.example.medibot.controller;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.enums.CourseStatus;
import com.example.medibot.enums.MealRelation;
import com.example.medibot.enums.TimeOfDay;
import com.example.medibot.service.CourseService;
import com.example.medibot.service.MedicationService;
import com.example.medibot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/medications")
@RequiredArgsConstructor
public class MedicationController {

    private final UserService userService;
    private final MedicationService medicationService;
    private final CourseService courseService;

    private User getUser(UserDetails userDetails) {
        return userService.findByUsername(userDetails.getUsername()).orElseThrow();
    }

    @GetMapping
    public String listMedications(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUser(userDetails);

        List<Course> activeCourses = courseService.getActiveCourses(user.getId());
        List<Course> completedCourses = courseService.getCompletedCourses(user.getId());
        List<Course> plannedCourses = courseService.getPlannedCourses(user.getId());

        model.addAttribute("activeCourses", activeCourses);
        model.addAttribute("completedCourses", completedCourses);
        model.addAttribute("plannedCourses", plannedCourses);
        model.addAttribute("activeTab", "medications");
        return "medications";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("mealRelations", MealRelation.values());
        model.addAttribute("timesOfDay", TimeOfDay.values());
        model.addAttribute("activeTab", "medications");
        return "medication-add";
    }

    @PostMapping("/add")
    public String addMedication(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam String name,
                                 @RequestParam Integer tabletsCount,
                                 @RequestParam MealRelation mealRelation,
                                 @RequestParam(required = false) List<String> timesOfDay,
                                 @RequestParam Integer durationDays,
                                 RedirectAttributes redirectAttributes) {
        if (timesOfDay == null || timesOfDay.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Выберите хотя бы одно время приёма");
            return "redirect:/medications/add";
        }

        User user = getUser(userDetails);
        Set<TimeOfDay> times = timesOfDay.stream()
                .map(TimeOfDay::valueOf)
                .collect(Collectors.toSet());

        Medication medication = medicationService.createMedication(user, name, tabletsCount, mealRelation, times);
        courseService.createCourse(medication, user, durationDays);

        redirectAttributes.addFlashAttribute("success", "Курс добавлен");
        return "redirect:/medications";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal UserDetails userDetails,
                           @PathVariable Long id, Model model) {
        Medication medication = medicationService.findById(id).orElseThrow();
        model.addAttribute("medication", medication);
        model.addAttribute("mealRelations", MealRelation.values());
        model.addAttribute("timesOfDay", TimeOfDay.values());
        model.addAttribute("activeTab", "medications");
        return "medication-edit";
    }

    @PostMapping("/{id}/edit")
    public String editMedication(@PathVariable Long id,
                                  @RequestParam String name,
                                  @RequestParam Integer tabletsCount,
                                  @RequestParam MealRelation mealRelation,
                                  @RequestParam(required = false) List<String> timesOfDay,
                                  RedirectAttributes redirectAttributes) {
        if (timesOfDay == null || timesOfDay.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Выберите хотя бы одно время приёма");
            return "redirect:/medications/" + id + "/edit";
        }

        Medication medication = medicationService.findById(id).orElseThrow();
        Set<TimeOfDay> times = timesOfDay.stream()
                .map(TimeOfDay::valueOf)
                .collect(Collectors.toSet());

        medicationService.updateMedication(medication, name, tabletsCount, mealRelation, times);
        redirectAttributes.addFlashAttribute("success", "Препарат обновлён");
        return "redirect:/medications";
    }

    @PostMapping("/{id}/complete")
    public String completeCourse(@PathVariable Long id,
                                  @RequestParam(required = false, defaultValue = "0") Integer repeatAfterDays,
                                  RedirectAttributes redirectAttributes) {
        Course course = courseService.findById(id).orElseThrow();
        if (repeatAfterDays > 0) {
            courseService.createRepeatedCourse(course, repeatAfterDays);
            redirectAttributes.addFlashAttribute("success", "Курс завершён, повтор через " + repeatAfterDays + " дн.");
        } else {
            courseService.completeCourse(course);
            redirectAttributes.addFlashAttribute("success", "Курс завершён");
        }
        return "redirect:/medications";
    }

    @PostMapping("/{id}/cancel-planned")
    public String cancelPlanned(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.cancelPlannedCourse(id);
        redirectAttributes.addFlashAttribute("success", "Запланированный курс отменён");
        return "redirect:/medications";
    }

    @PostMapping("/{id}/delete")
    public String deleteMedication(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        medicationService.deleteMedication(id);
        redirectAttributes.addFlashAttribute("success", "Препарат и все его курсы удалены");
        return "redirect:/medications";
    }
}
