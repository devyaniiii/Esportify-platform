package com.esportify.backend.service;

import com.esportify.backend.exception.EventBadRequestException;
import com.esportify.backend.util.ListText;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

final class EventText {
    private EventText() {}
    static LocalDateTime now() { return LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
    static String capitalize(String s) {
        String t = s.trim().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }
    static void checkList(List<String> values, int limit, String field, boolean required) {
        if (values == null || values.isEmpty()) {
            if (required) throw new EventBadRequestException(field + " is required");
            return;
        }
        if (values.stream().anyMatch(v -> v == null || v.isBlank() || v.contains("||")))
            throw new EventBadRequestException(field + " cannot contain blank values or ||");
        String joined = ListText.join(values);
        if (joined.getBytes(StandardCharsets.UTF_8).length > limit)
            throw new EventBadRequestException(field + " exceeds " + limit + " bytes");
    }
}
