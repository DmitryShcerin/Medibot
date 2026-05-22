package com.example.medibot.entity;

import com.example.medibot.enums.CourseStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medication_id", nullable = false)
    private Medication medication;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CourseStatus status;

    private LocalDate dateStart;
    private LocalDate dateEnd;
    private Integer durationDays;
    private Boolean isRepeated = false;
    private Integer repeatAfterDays;
    private LocalDate nextCourseStartDate;
    private Boolean pendingRepeat = false;
}
