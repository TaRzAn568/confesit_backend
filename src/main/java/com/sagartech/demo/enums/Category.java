package com.sagartech.demo.enums;

public enum Category {
    RELATIONSHIPS("Relationships"),
    CAREER("Career"),
    FAMILY("Family"),
    MENTAL_HEALTH("Mental Health"),
    RANDOM("Random");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
