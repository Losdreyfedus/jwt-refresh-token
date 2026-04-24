package com.n11bootcamp.jwtrefreshtokenodev.enums;

public enum RoleType {
    ROLE_USER,
    ROLE_ADMIN;

    public static RoleType fromString(String roleStr) {
        if (roleStr == null) {
            return ROLE_USER;
        }

        return switch (roleStr.toLowerCase()) {
            case "admin" -> ROLE_ADMIN;
            default -> ROLE_USER;
        };
    }
}