package com.example.medibot.dto;

import com.example.medibot.entity.UserSettings;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SettingsResponse {
    private String morningTime;
    private String afternoonTime;
    private String eveningTime;

    public static SettingsResponse from(UserSettings s) {
        SettingsResponse r = new SettingsResponse();
        r.setMorningTime(s.getMorningTime().toString());
        r.setAfternoonTime(s.getAfternoonTime().toString());
        r.setEveningTime(s.getEveningTime().toString());
        return r;
    }
}
