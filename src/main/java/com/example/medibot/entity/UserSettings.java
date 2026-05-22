package com.example.medibot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity
@Table(name = "user_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    private LocalTime morningTime = LocalTime.of(8, 0);
    private LocalTime afternoonTime = LocalTime.of(13, 0);
    private LocalTime eveningTime = LocalTime.of(19, 0);
}
