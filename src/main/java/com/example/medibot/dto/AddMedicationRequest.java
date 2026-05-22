package com.example.medibot.dto;

import com.example.medibot.enums.MealRelation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddMedicationRequest {
    private String name;
    private Integer tabletsCount;
    private MealRelation mealRelation;
    private Set<String> timesOfDay;
    private Integer durationDays;
}
