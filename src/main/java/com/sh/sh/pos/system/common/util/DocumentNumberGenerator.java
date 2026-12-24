package com.sh.sh.pos.system.common.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class DocumentNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.BASIC_ISO_DATE;

    public String generate(
            String prefix,
            Long storeId
    ) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException(
                    "Document prefix is required."
            );
        }

        if (storeId == null || storeId <= 0) {
            throw new IllegalArgumentException(
                    "Store ID must be positive."
            );
        }

        String date = LocalDate.now().format(DATE_FORMAT);

        String suffix = String.format(
                Locale.ROOT,
                "%08X",
                RANDOM.nextInt()
        );

        return String.format(
                Locale.ROOT,
                "%s-%d-%s-%s",
                prefix.trim().toUpperCase(Locale.ROOT),
                storeId,
                date,
                suffix
        );
    }
}