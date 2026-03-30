package com.souss.ambulanceopti.controller;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public final class JsonUtil {

    /**
     * Nécessite Jackson dans ton build.
     *
     * Maven:
     * - com.fasterxml.jackson.core:jackson-databind
     * - com.fasterxml.jackson.datatype:jackson-datatype-jsr310 (pour OffsetDateTime)
     *
     * Gradle: mêmes artifacts.
     */
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonUtil() {
    }
}
