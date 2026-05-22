package com.example.medibot.service;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.entity.UserSettings;
import com.example.medibot.enums.CourseStatus;
import com.example.medibot.enums.MealRelation;
import com.example.medibot.enums.TimeOfDay;
import com.example.medibot.repository.CourseRepository;
import com.example.medibot.repository.MedicationRepository;
import com.example.medibot.repository.UserRepository;
import com.example.medibot.repository.UserSettingsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class MedicationCourseIntegrationTest {

    @Autowired
    private UserService userService;
    @Autowired
    private MedicationService medicationService;
    @Autowired
    private CourseService courseService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserSettingsRepository userSettingsRepository;
    @Autowired
    private MedicationRepository medicationRepository;
    @Autowired
    private CourseRepository courseRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = userService.registerUser("integration_user", "password");
    }

    @Test
    void fullCycle_AddMedicationAndCourse_ShouldPersistCorrectly() {
        Medication medication = medicationService.createMedication(
                user, "Тестовый препарат", 2, MealRelation.AFTER,
                Set.of(TimeOfDay.MORNING, TimeOfDay.EVENING));

        assertThat(medication.getId()).isNotNull();
        assertThat(medication.getName()).isEqualTo("Тестовый препарат");
        assertThat(medication.getTabletsCount()).isEqualTo(2);
        assertThat(medication.getMealRelation()).isEqualTo(MealRelation.AFTER);
        assertThat(medication.getTimesOfDaySet()).containsExactlyInAnyOrder(TimeOfDay.MORNING, TimeOfDay.EVENING);

        Course course = courseService.createCourse(medication, user, 14);

        assertThat(course.getId()).isNotNull();
        assertThat(course.getStatus()).isEqualTo(CourseStatus.ACTIVE);
        assertThat(course.getDateStart()).isEqualTo(LocalDate.now());
        assertThat(course.getDateEnd()).isEqualTo(LocalDate.now().plusDays(14));
        assertThat(course.getDurationDays()).isEqualTo(14);

        List<Course> activeCourses = courseService.getActiveCoursesForToday(user.getId());
        assertThat(activeCourses).hasSize(1);
        assertThat(activeCourses.get(0).getId()).isEqualTo(course.getId());
    }

    @Test
    void plannedCourse_ShouldActivateOnStartDate() {
        Medication med = medicationService.createMedication(
                user, "Плановый препарат", 1, MealRelation.BEFORE,
                Set.of(TimeOfDay.MORNING));

        Course active = courseService.createCourse(med, user, 5);
        courseService.createRepeatedCourse(active, 7);

        List<Course> planned = courseService.getPlannedCourses(user.getId());
        assertThat(planned).hasSize(1);
        assertThat(planned.get(0).getStatus()).isEqualTo(CourseStatus.PLANNED);
        assertThat(planned.get(0).getNextCourseStartDate()).isEqualTo(active.getDateEnd().plusDays(7));

        courseService.activateCourse(planned.get(0));

        assertThat(planned.get(0).getStatus()).isEqualTo(CourseStatus.ACTIVE);
        assertThat(planned.get(0).getDateStart()).isEqualTo(LocalDate.now());
    }

    @Test
    void cancelPlannedCourse_ShouldRemoveIt() {
        Medication med = medicationService.createMedication(
                user, "Отменяемый препарат", 1, MealRelation.DURING,
                Set.of(TimeOfDay.AFTERNOON));

        Course active = courseService.createCourse(med, user, 3);
        Course planned = courseService.createRepeatedCourse(active, 5);

        assertThat(courseRepository.findById(planned.getId())).isPresent();

        courseService.cancelPlannedCourse(planned.getId());

        assertThat(courseRepository.findById(planned.getId())).isNotPresent();
    }

    @Test
    void autoCompleteExpiredCourse_ShouldWorkCorrectly() {
        Medication med = medicationService.createMedication(
                user, "Завершаемый препарат", 2, MealRelation.AFTER,
                Set.of(TimeOfDay.MORNING));

        Course course = courseService.createCourse(med, user, 5);
        course.setDateEnd(LocalDate.now().minusDays(1));
        courseRepository.save(course);
        courseService.markPendingRepeat(course);

        List<Course> expired = courseService.findExpiredPendingRepeatCourses();
        assertThat(expired).isNotEmpty();

        for (Course c : expired) {
            courseService.autoCompleteExpired(c);
            assertThat(c.getStatus()).isEqualTo(CourseStatus.COMPLETED);
            assertThat(c.getPendingRepeat()).isFalse();
        }
    }

    @Test
    void timeSettings_ShouldUpdateCorrectly() {
        UserSettings settings = user.getSettings();
        assertThat(settings.getMorningTime()).isEqualTo(LocalTime.of(8, 0));

        settings.setMorningTime(LocalTime.of(7, 30));
        userService.updateSettings(settings);

        UserSettings updated = userSettingsRepository.findByUserId(user.getId()).orElseThrow();
        assertThat(updated.getMorningTime()).isEqualTo(LocalTime.of(7, 30));
    }
}
