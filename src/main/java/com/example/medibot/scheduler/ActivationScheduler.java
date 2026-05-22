package com.example.medibot.scheduler;

import com.example.medibot.entity.Course;
import com.example.medibot.service.CourseService;
import com.example.medibot.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ActivationScheduler {

    private final CourseService courseService;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 5 0 * * *")
    public void activatePlannedCourses() {
        List<Course> plannedCourses = courseService.findPlannedCoursesToActivate();

        for (Course course : plannedCourses) {
            String medName = course.getMedication().getName();
            Long userId = course.getUser().getId();

            courseService.activateCourse(course);

            notificationService.sendNotification(userId,
                    "Начинается повторный курс препарата \"" + medName +
                    "\". Не забудьте!");

            log.info("Activated planned course {} for user {}", course.getId(), userId);
        }
    }
}
