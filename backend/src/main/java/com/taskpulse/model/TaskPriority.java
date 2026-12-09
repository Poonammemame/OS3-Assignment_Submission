package com.taskpulse.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TaskPriority {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    private final String value;

    TaskPriority(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static TaskPriority fromValue(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase();
        for (TaskPriority priority : values()) {
            if (priority.value.equals(normalized) || priority.name().toLowerCase().equals(normalized)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Invalid priority '" + raw + "'. Allowed values: low, medium, high");
    }
}
