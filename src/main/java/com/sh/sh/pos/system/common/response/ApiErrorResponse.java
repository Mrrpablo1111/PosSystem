package com.sh.sh.pos.system.common.response;

import java.time.Instant;
import java.util.Map;

public record ApiErrorResponse(
        boolean success,
        String message,
        Map<String, String> errors,
        Instant timestamp
) {
    public static ApiErrorResponse of(String message) {
        return new ApiErrorResponse(
                false,
                message,
                Map.of(),
                Instant.now()
        );
    }

    public static ApiErrorResponse validation(
            String message,
            Map<String, String> errors) {

        return new ApiErrorResponse(
                false,
                message,
                errors,
                Instant.now()
        );
    }
}



