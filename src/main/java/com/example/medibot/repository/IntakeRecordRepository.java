package com.example.medibot.repository;

import com.example.medibot.entity.IntakeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface IntakeRecordRepository extends JpaRepository<IntakeRecord, Long> {
    List<IntakeRecord> findByUserIdAndDateOrderByTimeOfDay(Long userId, LocalDate date);
    List<IntakeRecord> findByUserIdOrderByDateDescTimeOfDay(Long userId);
    long countByUserId(Long userId);
    long countByUserIdAndTaken(Long userId, boolean taken);
    List<IntakeRecord> findByCourseIdAndTaken(Long courseId, boolean taken);
}
