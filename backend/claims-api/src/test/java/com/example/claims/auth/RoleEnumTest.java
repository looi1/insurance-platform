package com.example.claims.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RoleEnumTest {

    @Test
    void onlyOfficersAndManagersAreStaff() {
        assertThat(RoleEnum.OFFICER.isStaff()).isTrue();
        assertThat(RoleEnum.MANAGER.isStaff()).isTrue();
        assertThat(RoleEnum.CLAIMANT.isStaff()).isFalse();
    }
}
