package com.example.medibot.dto;

import com.example.medibot.entity.Course;
import com.example.medibot.enums.CourseStatus;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class CourseResponse {
    private Long id;
    private MedicationResponse medication;
    private CourseStatus status;
    private LocalDate dateStart;
    private LocalDate dateEnd;
    private Integer durationDays;
    private Boolean isRepeated;
    private Integer repeatAfterDays;
    private LocalDate nextCourseStartDate;

    public static CourseResponse from(Course c) {
        CourseResponse r = new CourseResponse();
        r.setId(c.getId());
        r.setMedication(MedicationResponse.from(c.getMedication()));
        r.setStatus(c.getStatus());
        r.setDateStart(c.getDateStart());
        r.setDateEnd(c.getDateEnd());
        r.setDurationDays(c.getDurationDays());
        r.setIsRepeated(c.getIsRepeated());
        r.setRepeatAfterDays(c.getRepeatAfterDays());
        r.setNextCourseStartDate(c.getNextCourseStartDate());
        return r;
    }
}
