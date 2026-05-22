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
public class CompletionScheduler {

    private final CourseService courseService;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 3 * * *")
    public void autoCompleteExpiredCourses() {
        List<Course> expiredCourses = courseService.findExpiredPendingRepeatCourses();

        for (Course course : expiredCourses) {
            String medName = course.getMedication().getName();
            Long userId = course.getUser().getId();

            courseService.autoCompleteExpired(course);

            notificationService.sendNotification(userId,
                    "Курс препарата \"" + medName +
                    "\" автоматически завершён, так как вы не указали, повторять ли его.");

            log.info("Auto-completed course {} for user {} (no repeat response)",
                    course.getId(), userId);
        }
    }
}
