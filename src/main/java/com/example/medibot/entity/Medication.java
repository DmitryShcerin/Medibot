package com.example.medibot.entity;

import com.example.medibot.enums.MealRelation;
import com.example.medibot.enums.TimeOfDay;
import jakarta.persistence.*;
import lombok.*;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "medications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Medication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer tabletsCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealRelation mealRelation;

    @Column(nullable = false)
    private String timesOfDay;

    public Set<TimeOfDay> getTimesOfDaySet() {
        return Arrays.stream(timesOfDay.split(","))
                .map(TimeOfDay::valueOf)
                .collect(Collectors.toSet());
    }

    public void setTimesOfDaySet(Set<TimeOfDay> times) {
        this.timesOfDay = times.stream()
                .map(TimeOfDay::name)
                .collect(Collectors.joining(","));
    }

    public String getTimesOfDayLabels() {
        return getTimesOfDaySet().stream()
                .map(TimeOfDay::getLabel)
                .collect(Collectors.joining(", "));
    }
}
