package com.example.medibot.scheduler;

import com.example.medibot.entity.UserSettings;
import com.example.medibot.enums.TimeOfDay;
import com.example.medibot.repository.UserSettingsRepository;
import com.example.medibot.service.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class GroupedReminderScheduler {

    private final UserSettingsRepository userSettingsRepository;
    private final ReminderService reminderService;

    @Scheduled(cron = "0 * * * * *")
    public void sendGroupedReminders() {
        LocalTime now = LocalTime.now().withSecond(0).withNano(0);

        List<UserSettings> matchingUsers = userSettingsRepository.findByNotificationTime(now);

        if (matchingUsers.isEmpty()) {
            return;
        }

        for (UserSettings settings : matchingUsers) {
            TimeOfDay timeOfDay = null;
            if (now.equals(settings.getMorningTime())) {
                timeOfDay = TimeOfDay.MORNING;
            } else if (now.equals(settings.getAfternoonTime())) {
                timeOfDay = TimeOfDay.AFTERNOON;
            } else if (now.equals(settings.getEveningTime())) {
                timeOfDay = TimeOfDay.EVENING;
            }

            if (timeOfDay != null) {
                log.debug("Sending reminder for user {} at {}", settings.getUser().getId(), timeOfDay);
                reminderService.sendGroupedReminders(settings.getUser(), timeOfDay);
            }
        }
    }
}
