package com.example.medibot.service;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.enums.CourseStatus;
import com.example.medibot.enums.TimeOfDay;
import com.example.medibot.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {

    private final CourseRepository courseRepository;

    @Transactional
    public Course createCourse(Medication medication, User user, Integer durationDays) {
        Course course = new Course();
        course.setMedication(medication);
        course.setUser(user);
        course.setStatus(CourseStatus.ACTIVE);
        course.setDateStart(LocalDate.now());
        course.setDateEnd(LocalDate.now().plusDays(durationDays));
        course.setDurationDays(durationDays);
        course.setIsRepeated(false);
        course.setPendingRepeat(false);
        course = courseRepository.save(course);
        log.info("Created course id={} for medication {} ({} days)", course.getId(), medication.getName(), durationDays);
        return course;
    }

    public List<Course> getActiveCourses(Long userId) {
        return courseRepository.findByUserIdAndStatus(userId, CourseStatus.ACTIVE);
    }

    public List<Course> getCompletedCourses(Long userId) {
        return courseRepository.findByUserIdAndStatus(userId, CourseStatus.COMPLETED);
    }

    public List<Course> getPlannedCourses(Long userId) {
        return courseRepository.findByUserIdAndStatus(userId, CourseStatus.PLANNED);
    }

    public List<Course> getActiveCoursesForToday(Long userId) {
        return courseRepository.findActiveCoursesByUserAndDate(userId, LocalDate.now());
    }

    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    @Transactional
    public void completeCourse(Course course) {
        course.setStatus(CourseStatus.COMPLETED);
        course.setPendingRepeat(false);
        courseRepository.save(course);
        log.info("Course {} completed", course.getId());
    }

    @Transactional
    public void cancelPlannedCourse(Long courseId) {
        courseRepository.deleteById(courseId);
        log.info("Planned course {} cancelled", courseId);
    }

    @Transactional
    public Course createRepeatedCourse(Course currentCourse, Integer repeatAfterDays) {
        Medication medication = currentCourse.getMedication();
        User user = currentCourse.getUser();
        Integer durationDays = currentCourse.getDurationDays();
        LocalDate courseEndDate = currentCourse.getDateEnd();

        Course plannedCourse = new Course();
        plannedCourse.setMedication(medication);
        plannedCourse.setUser(user);
        plannedCourse.setStatus(CourseStatus.PLANNED);
        plannedCourse.setDurationDays(durationDays);
        plannedCourse.setIsRepeated(true);
        plannedCourse.setRepeatAfterDays(repeatAfterDays);
        plannedCourse.setNextCourseStartDate(courseEndDate.plusDays(repeatAfterDays));
        plannedCourse.setPendingRepeat(false);
        plannedCourse = courseRepository.save(plannedCourse);

        currentCourse.setStatus(CourseStatus.COMPLETED);
        currentCourse.setPendingRepeat(false);
        courseRepository.save(currentCourse);

        log.info("Created repeated planned course {} for medication {}",
                plannedCourse.getId(), medication.getName());
        return plannedCourse;
    }

    @Transactional
    public void activateCourse(Course course) {
        course.setStatus(CourseStatus.ACTIVE);
        course.setDateStart(LocalDate.now());
        course.setDateEnd(LocalDate.now().plusDays(course.getDurationDays()));
        courseRepository.save(course);
        log.info("Activated planned course {}", course.getId());
    }

    public List<Course> getCoursesForTimePeriod(Long userId, LocalDate today, TimeOfDay timeOfDay) {
        return getActiveCoursesForToday(userId).stream()
                .filter(c -> c.getMedication().getTimesOfDaySet().contains(timeOfDay))
                .collect(Collectors.toList());
    }

    public List<Course> findExpiredPendingRepeatCourses() {
        return courseRepository.findExpiredPendingRepeatCourses(LocalDate.now());
    }

    public List<Course> findPlannedCoursesToActivate() {
        return courseRepository.findPlannedCoursesByStartDate(LocalDate.now());
    }

    @Transactional
    public void autoCompleteExpired(Course course) {
        course.setStatus(CourseStatus.COMPLETED);
        course.setPendingRepeat(false);
        course.setIsRepeated(false);
        courseRepository.save(course);
        log.info("Auto-completed expired course {} (no repeat response)", course.getId());
    }

    @Transactional
    public void markPendingRepeat(Course course) {
        course.setPendingRepeat(true);
        courseRepository.save(course);
    }
}
