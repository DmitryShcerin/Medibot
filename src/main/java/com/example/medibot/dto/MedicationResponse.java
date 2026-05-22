package com.example.medibot.dto;

import com.example.medibot.entity.Medication;
import com.example.medibot.enums.MealRelation;
import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Getter
@Setter
public class MedicationResponse {
    private Long id;
    private String name;
    private Integer tabletsCount;
    private MealRelation mealRelation;
    private String mealRelationLabel;
    private Set<String> timesOfDay;
    private String timesOfDayLabels;

    public static MedicationResponse from(Medication m) {
        MedicationResponse r = new MedicationResponse();
        r.setId(m.getId());
        r.setName(m.getName());
        r.setTabletsCount(m.getTabletsCount());
        r.setMealRelation(m.getMealRelation());
        r.setMealRelationLabel(m.getMealRelation().getLabel());
        r.setTimesOfDay(m.getTimesOfDaySet().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet()));
        r.setTimesOfDayLabels(m.getTimesOfDayLabels());
        return r;
    }
}
