package com.example.claims.common;

import org.springframework.util.StringUtils;

/** Hides personal details before they are sent to the frontend. The database keeps the full value. */
public final class MaskingUtil {

    private static final String MASK = "***";
    private static final int VISIBLE_CHARACTERS = 3;
    private static final int LONGEST_FULLY_HIDDEN = 6;

    private MaskingUtil() {
    }

    /** Keeps the last three characters, so the owner can recognise the value. Short values are hidden completely. */
    public static String maskAllButEnd(String value) {
        if (!StringUtils.hasText(value) || value.length() <= LONGEST_FULLY_HIDDEN) {
            return hide(value);
        }
        return MASK + value.substring(value.length() - VISIBLE_CHARACTERS);
    }

    /** Hides the whole value. An empty value stays empty, to show that nothing was entered. */
    public static String hide(String value) {
        return StringUtils.hasText(value) ? MASK : value;
    }
}
