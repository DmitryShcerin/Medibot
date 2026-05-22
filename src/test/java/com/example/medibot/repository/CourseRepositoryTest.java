package com.example.medibot.repository;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.entity.UserSettings;
import com.example.medibot.enums.CourseStatus;
import com.example.medibot.enums.MealRelation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CourseRepositoryTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TestEntityManager em;

    private User user;
    private Medication medication;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUsername("testuser");
        user.setPassword("password");
        em.persist(user);

        UserSettings settings = new UserSettings();
        settings.setUser(user);
        em.persist(settings);

        medication = new Medication();
        medication.setUser(user);
        medication.setName("TestMed");
        medication.setTabletsCount(2);
        medication.setMealRelation(MealRelation.AFTER);
        medication.setTimesOfDay("MORNING,EVENING");
        em.persist(medication);
    }

    @Test
    void findActiveCoursesByUserAndDate_ShouldReturnActiveCourses() {
        Course course = new Course();
        course.setMedication(medication);
        course.setUser(user);
        course.setStatus(CourseStatus.ACTIVE);
        course.setDateStart(LocalDate.now().minusDays(1));
        course.setDateEnd(LocalDate.now().plusDays(5));
        course.setDurationDays(6);
        course.setIsRepeated(false);
        course.setPendingRepeat(false);
        em.persist(course);

        List<Course> result = courseRepository.findActiveCoursesByUserAndDate(user.getId(), LocalDate.now());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(course.getId());
    }

    @Test
    void findActiveCoursesByUserAndDate_ShouldNotReturnCompletedCourses() {
        Course completed = new Course();
        completed.setMedication(medication);
        completed.setUser(user);
        completed.setStatus(CourseStatus.COMPLETED);
        completed.setDateStart(LocalDate.now().minusDays(10));
        completed.setDateEnd(LocalDate.now().minusDays(5));
        completed.setDurationDays(5);
        completed.setIsRepeated(false);
        completed.setPendingRepeat(false);
        em.persist(completed);

        List<Course> result = courseRepository.findActiveCoursesByUserAndDate(user.getId(), LocalDate.now());

        assertThat(result).isEmpty();
    }

    @Test
    void findPlannedCoursesByStartDate_ShouldReturnMatchingPlanned() {
        Course planned = new Course();
        planned.setMedication(medication);
        planned.setUser(user);
        planned.setStatus(CourseStatus.PLANNED);
        planned.setNextCourseStartDate(LocalDate.now());
        planned.setDurationDays(5);
        planned.setIsRepeated(true);
        planned.setRepeatAfterDays(7);
        planned.setPendingRepeat(false);
        em.persist(planned);

        List<Course> result = courseRepository.findPlannedCoursesByStartDate(LocalDate.now());

        assertThat(result).hasSize(1);
    }

    @Test
    void findExpiredPendingRepeatCourses_ShouldReturnExpiredPending() {
        Course expired = new Course();
        expired.setMedication(medication);
        expired.setUser(user);
        expired.setStatus(CourseStatus.ACTIVE);
        expired.setDateStart(LocalDate.now().minusDays(10));
        expired.setDateEnd(LocalDate.now().minusDays(1));
        expired.setDurationDays(9);
        expired.setPendingRepeat(true);
        expired.setIsRepeated(false);
        em.persist(expired);

        List<Course> result = courseRepository.findExpiredPendingRepeatCourses(LocalDate.now());

        assertThat(result).hasSize(1);
    }

    @Test
    void findExpiredPendingRepeatCourses_ShouldNotReturnNonPending() {
        Course expiredNoPending = new Course();
        expiredNoPending.setMedication(medication);
        expiredNoPending.setUser(user);
        expiredNoPending.setStatus(CourseStatus.ACTIVE);
        expiredNoPending.setDateStart(LocalDate.now().minusDays(10));
        expiredNoPending.setDateEnd(LocalDate.now().minusDays(1));
        expiredNoPending.setDurationDays(9);
        expiredNoPending.setPendingRepeat(false);
        expiredNoPending.setIsRepeated(false);
        em.persist(expiredNoPending);

        List<Course> result = courseRepository.findExpiredPendingRepeatCourses(LocalDate.now());

        assertThat(result).isEmpty();
    }
}
