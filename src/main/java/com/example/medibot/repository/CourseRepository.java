package com.example.medibot.repository;

import com.example.medibot.entity.Course;
import com.example.medibot.enums.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByUserIdAndStatus(Long userId, CourseStatus status);

    List<Course> findByStatus(CourseStatus status);

    @Query("SELECT c FROM Course c WHERE c.user.id = :userId AND c.status = 'ACTIVE' " +
           "AND c.dateStart <= :today AND c.dateEnd >= :today")
    List<Course> findActiveCoursesByUserAndDate(@Param("userId") Long userId,
                                                 @Param("today") LocalDate today);

    @Query("SELECT c FROM Course c WHERE c.status = 'PLANNED' AND c.nextCourseStartDate = :date")
    List<Course> findPlannedCoursesByStartDate(@Param("date") LocalDate date);

    @Query("SELECT c FROM Course c WHERE c.status = 'ACTIVE' AND c.dateEnd < :today AND c.pendingRepeat = true")
    List<Course> findExpiredPendingRepeatCourses(@Param("today") LocalDate today);

    void deleteByMedicationId(Long medicationId);
}
