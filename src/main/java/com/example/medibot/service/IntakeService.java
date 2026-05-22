package com.example.medibot.service;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.IntakeRecord;
import com.example.medibot.entity.User;
import com.example.medibot.enums.TimeOfDay;
import com.example.medibot.repository.IntakeRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class IntakeService {

    private final IntakeRecordRepository repository;

    @Transactional
    public IntakeRecord createIntakeRecord(Course course, User user, LocalDate date, TimeOfDay timeOfDay) {
        IntakeRecord record = new IntakeRecord();
        record.setCourse(course);
        record.setUser(user);
        record.setDate(date);
        record.setTimeOfDay(timeOfDay);
        record.setTaken(false);
        record = repository.save(record);
        return record;
    }

    @Transactional
    public void markAsTaken(Long recordId) {
        repository.findById(recordId).ifPresent(record -> {
            record.setTaken(true);
            record.setTakenAt(LocalDateTime.now());
            repository.save(record);
        });
    }

    @Transactional(readOnly = true)
    public List<IntakeRecord> getTodayRecords(Long userId) {
        return repository.findByUserIdAndDateOrderByTimeOfDay(userId, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<IntakeRecord> getRecordsByDate(Long userId, LocalDate date) {
        return repository.findByUserIdAndDateOrderByTimeOfDay(userId, date);
    }

    @Transactional(readOnly = true)
    public List<IntakeRecord> getAllRecords(Long userId) {
        return repository.findByUserIdOrderByDateDescTimeOfDay(userId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStatistics(Long userId) {
        long total = repository.countByUserId(userId);
        long taken = repository.countByUserIdAndTaken(userId, true);
        long missed = total - taken;

        double percentage = total > 0 ? (double) taken / total * 100 : 0;

        return Map.of(
                "total", total,
                "taken", taken,
                "missed", missed,
                "percentage", Math.round(percentage * 10.0) / 10.0
        );
    }
}
