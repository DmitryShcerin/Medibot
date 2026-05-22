package com.example.medibot.service;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.enums.MealRelation;
import com.example.medibot.enums.TimeOfDay;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    private final CourseService courseService;
    private final NotificationService notificationService;
    private final IntakeService intakeService;

    public void sendGroupedReminders(User user, TimeOfDay timeOfDay) {
        Long userId = user.getId();
        LocalDate today = LocalDate.now();

        List<Course> courses = courseService.getCoursesForTimePeriod(userId, today, timeOfDay);

        if (courses.isEmpty()) {
            return;
        }

        if (timeOfDay == TimeOfDay.MORNING) {
            List<Course> lastDayCourses = courses.stream()
                    .filter(c -> today.equals(c.getDateEnd()))
                    .collect(Collectors.toList());

            List<Course> regularCourses = courses.stream()
                    .filter(c -> !today.equals(c.getDateEnd()))
                    .collect(Collectors.toList());

            for (Course course : lastDayCourses) {
                courseService.markPendingRepeat(course);
                intakeService.createIntakeRecord(course, user, today, timeOfDay);

                String text = String.format(
                        "\u2757 Сегодня последний день приёма препарата %s. Примите %d таб.",
                        course.getMedication().getName(),
                        course.getMedication().getTabletsCount());

                notificationService.sendNotification(userId, text);
            }

            if (!regularCourses.isEmpty()) {
                sendGroupedMessage(userId, timeOfDay, regularCourses);
            }
        } else {
            sendGroupedMessage(userId, timeOfDay, courses);
        }
    }

    private void sendGroupedMessage(Long userId, TimeOfDay timeOfDay, List<Course> courses) {
        User user = courses.get(0).getUser();
        LocalDate today = LocalDate.now();
        String timeLabel = getTimeLabel(timeOfDay);
        StringBuilder sb = new StringBuilder();
        sb.append(timeLabel).append(" — пора принять:\n");

        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            Medication med = course.getMedication();
            intakeService.createIntakeRecord(course, user, today, timeOfDay);
            String mealLabel = getMealLabel(med.getMealRelation());
            sb.append("- ").append(med.getName())
              .append(" (").append(med.getTabletsCount()).append(" таб., ")
              .append(mealLabel).append(")");
            if (i < courses.size() - 1) {
                sb.append("\n");
            }
        }

        notificationService.sendNotification(userId, sb.toString());
    }

    private String getTimeLabel(TimeOfDay timeOfDay) {
        switch (timeOfDay) {
            case MORNING: return "Утро";
            case AFTERNOON: return "День";
            case EVENING: return "Вечер";
            default: return "";
        }
    }

    private String getMealLabel(MealRelation mealRelation) {
        switch (mealRelation) {
            case BEFORE: return "до еды";
            case DURING: return "во время еды";
            case AFTER: return "после еды";
            default: return "";
        }
    }
}
