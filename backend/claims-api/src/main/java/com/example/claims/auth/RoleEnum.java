package com.example.claims.auth;

public enum RoleEnum {
    CLAIMANT,
    OFFICER,
    MANAGER;

    public boolean isStaff() {
        return this == OFFICER || this == MANAGER;
    }
}
