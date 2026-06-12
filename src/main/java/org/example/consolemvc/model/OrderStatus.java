package org.example.consolemvc.model;

public enum OrderStatus {
    PENDING, IN_PROGRESS, COMPLETED, CANCELLED;

    public static OrderStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("상태값은 null이거나 공백일 수 없습니다.");
        }
        try {
            return OrderStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("알 수 없는 상태값: " + value);
        }
    }
}
