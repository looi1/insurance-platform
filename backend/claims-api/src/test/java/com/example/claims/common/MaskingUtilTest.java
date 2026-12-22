package com.example.claims.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MaskingUtilTest {

    @ParameterizedTest
    @CsvSource({
            "SGX1234A, ***34A",
            "POL-123, ***123",
            "ABC123, ***",
            "A1, ***"
    })
    void showsOnlyTheEndOfLongValues(String value, String expected) {
        assertThat(MaskingUtil.maskAllButEnd(value)).isEqualTo(expected);
    }

    @Test
    void hidesTheWholeValue() {
        assertThat(MaskingUtil.hide("1 Main Street")).isEqualTo("***");
    }

    @Test
    void leavesMissingValuesEmpty() {
        assertThat(MaskingUtil.maskAllButEnd(null)).isNull();
        assertThat(MaskingUtil.hide(null)).isNull();
    }
}
