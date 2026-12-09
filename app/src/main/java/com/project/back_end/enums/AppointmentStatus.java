package com.project.back_end.enums;

public enum AppointmentStatus {
    SCHEDULED(0),
    COMPLETED(1),
    CANCELLED(2);

    private final int code;

    AppointmentStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static AppointmentStatus fromCode(int code) {
        for (AppointmentStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid status code: " + code);
    }
}