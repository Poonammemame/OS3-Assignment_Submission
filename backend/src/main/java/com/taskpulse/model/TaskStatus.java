package com.taskpulse.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TaskStatus {
    TODO("todo"),
    IN_PROGRESS("in_progress"),
    DONE("done");

    private final String value;

    TaskStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static TaskStatus fromValue(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase();
        for (TaskStatus status : values()) {
            if (status.value.equals(normalized) || status.name().toLowerCase().equals(normalized)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status '" + raw + "'. Allowed values: todo, in_progress, done");
    }
}
