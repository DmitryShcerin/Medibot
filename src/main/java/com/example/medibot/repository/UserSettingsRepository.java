package com.example.medibot.repository;

import com.example.medibot.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {

    Optional<UserSettings> findByUserId(Long userId);

    @Query("SELECT us FROM UserSettings us WHERE us.morningTime = :time OR us.afternoonTime = :time OR us.eveningTime = :time")
    List<UserSettings> findByNotificationTime(@Param("time") LocalTime time);
}
