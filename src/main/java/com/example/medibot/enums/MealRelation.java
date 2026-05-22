package com.example.medibot.enums;

public enum MealRelation {
    BEFORE("до еды"),
    DURING("во время еды"),
    AFTER("после еды");

    private final String label;

    MealRelation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
