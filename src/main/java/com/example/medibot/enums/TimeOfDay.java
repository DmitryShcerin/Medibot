package com.example.medibot.enums;

public enum TimeOfDay {
    MORNING("Утро"),
    AFTERNOON("День"),
    EVENING("Вечер");

    private final String label;

    TimeOfDay(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
