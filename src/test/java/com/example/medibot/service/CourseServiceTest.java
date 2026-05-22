package com.example.medibot.service;

import com.example.medibot.entity.Course;
import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.enums.CourseStatus;
import com.example.medibot.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    private CourseService courseService;

    @Captor
    private ArgumentCaptor<Course> courseCaptor;

    private User user;
    private Medication medication;

    @BeforeEach
    void setUp() {
        courseService = new CourseService(courseRepository);

        user = new User();
        user.setId(1L);
        user.setChatId(12345L);

        medication = new Medication();
        medication.setId(1L);
        medication.setUser(user);
        medication.setName("TestMed");
        medication.setTabletsCount(1);
    }

    @Test
    void createCourse_ShouldSetCorrectDates() {
        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        Course result = courseService.createCourse(medication, user, 7);

        assertThat(result.getStatus()).isEqualTo(CourseStatus.ACTIVE);
        assertThat(result.getDateStart()).isEqualTo(LocalDate.now());
        assertThat(result.getDateEnd()).isEqualTo(LocalDate.now().plusDays(7));
        assertThat(result.getDurationDays()).isEqualTo(7);
        assertThat(result.getIsRepeated()).isFalse();
        assertThat(result.getPendingRepeat()).isFalse();
    }

    @Test
    void completeCourse_ShouldChangeStatus() {
        Course course = new Course();
        course.setId(1L);
        course.setStatus(CourseStatus.ACTIVE);
        course.setPendingRepeat(true);

        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        courseService.completeCourse(course);

        verify(courseRepository).save(courseCaptor.capture());
        Course saved = courseCaptor.getValue();
        assertThat(saved.getStatus()).isEqualTo(CourseStatus.COMPLETED);
        assertThat(saved.getPendingRepeat()).isFalse();
    }

    @Test
    void cancelPlannedCourse_ShouldDeleteCourse() {
        courseService.cancelPlannedCourse(1L);

        verify(courseRepository).deleteById(1L);
    }

    @Test
    void createRepeatedCourse_ShouldCreatePlannedCourse() {
        Course currentCourse = new Course();
        currentCourse.setId(1L);
        currentCourse.setMedication(medication);
        currentCourse.setUser(user);
        currentCourse.setStatus(CourseStatus.ACTIVE);
        currentCourse.setDateStart(LocalDate.now().minusDays(5));
        currentCourse.setDateEnd(LocalDate.now());
        currentCourse.setDurationDays(5);

        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        courseService.createRepeatedCourse(currentCourse, 10);

        verify(courseRepository, times(2)).save(courseCaptor.capture());
        Course planned = courseCaptor.getAllValues().get(0);
        Course completed = courseCaptor.getAllValues().get(1);

        assertThat(planned.getStatus()).isEqualTo(CourseStatus.PLANNED);
        assertThat(planned.getNextCourseStartDate()).isEqualTo(LocalDate.now().plusDays(10));

        assertThat(completed.getStatus()).isEqualTo(CourseStatus.COMPLETED);
        assertThat(completed.getPendingRepeat()).isFalse();
    }

    @Test
    void activateCourse_ShouldSetActiveAndDates() {
        Course planned = new Course();
        planned.setId(1L);
        planned.setStatus(CourseStatus.PLANNED);
        planned.setDurationDays(7);

        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        courseService.activateCourse(planned);

        assertThat(planned.getStatus()).isEqualTo(CourseStatus.ACTIVE);
        assertThat(planned.getDateStart()).isEqualTo(LocalDate.now());
        assertThat(planned.getDateEnd()).isEqualTo(LocalDate.now().plusDays(7));
    }

    @Test
    void autoCompleteExpired_ShouldCompleteAndResetFlags() {
        Course expired = new Course();
        expired.setId(1L);
        expired.setStatus(CourseStatus.ACTIVE);
        expired.setPendingRepeat(true);
        expired.setIsRepeated(true);

        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        courseService.autoCompleteExpired(expired);

        assertThat(expired.getStatus()).isEqualTo(CourseStatus.COMPLETED);
        assertThat(expired.getPendingRepeat()).isFalse();
        assertThat(expired.getIsRepeated()).isFalse();
    }

    @Test
    void markPendingRepeat_ShouldSetFlag() {
        Course course = new Course();
        course.setId(1L);
        course.setPendingRepeat(false);

        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        courseService.markPendingRepeat(course);

        assertThat(course.getPendingRepeat()).isTrue();
    }
}
