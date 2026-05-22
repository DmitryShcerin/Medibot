package com.example.medibot.service;

import com.example.medibot.entity.Medication;
import com.example.medibot.entity.User;
import com.example.medibot.enums.MealRelation;
import com.example.medibot.enums.TimeOfDay;
import com.example.medibot.repository.CourseRepository;
import com.example.medibot.repository.MedicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public Medication createMedication(User user, String name, Integer tabletsCount,
                                       MealRelation mealRelation, Set<TimeOfDay> times) {
        Medication medication = new Medication();
        medication.setUser(user);
        medication.setName(name);
        medication.setTabletsCount(tabletsCount);
        medication.setMealRelation(mealRelation);
        medication.setTimesOfDaySet(times);
        medication = medicationRepository.save(medication);
        log.info("Created medication: {} for user {}", name, user.getUsername());
        return medication;
    }

    @Transactional
    public Medication updateMedication(Medication medication, String name, Integer tabletsCount,
                                       MealRelation mealRelation, Set<TimeOfDay> times) {
        medication.setName(name);
        medication.setTabletsCount(tabletsCount);
        medication.setMealRelation(mealRelation);
        medication.setTimesOfDaySet(times);
        medication = medicationRepository.save(medication);
        log.info("Updated medication: {}", medication.getId());
        return medication;
    }

    public Optional<Medication> findById(Long id) {
        return medicationRepository.findById(id);
    }

    public List<Medication> findByUserId(Long userId) {
        return medicationRepository.findByUserId(userId);
    }

    @Transactional
    public void deleteMedication(Long id) {
        courseRepository.deleteByMedicationId(id);
        medicationRepository.deleteById(id);
        log.info("Deleted medication {} with all courses", id);
    }
}
