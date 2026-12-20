package com.zhurakv.gym_crm.controllers.openapi;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;

import java.math.BigDecimal;
import java.util.Map;

final class OpenApiExamples {

    private static final Map<String, Object> BY_NAME = Map.ofEntries(
            Map.entry("id", 1L),
            Map.entry("trainerId", 1L),
            Map.entry("traineeId", 2L),
            Map.entry("username", "John.Smith"),
            Map.entry("traineeUsername", "John.Smith"),
            Map.entry("trainerUsername", "Jane.Doe"),
            Map.entry("password", "Pa55w0rd12"),
            Map.entry("oldPassword", "Pa55w0rd12"),
            Map.entry("newPassword", "N3wPa55w0r"),
            Map.entry("firstName", "John"),
            Map.entry("lastName", "Smith"),
            Map.entry("dateOfBirth", "1995-04-12"),
            Map.entry("address", "12 Main Street, Kyiv"),
            Map.entry("name", "Morning cardio"),
            Map.entry("date", "2026-12-20"),
            Map.entry("startedAt", "2026-12-20T10:00:00Z"),
            Map.entry("finishedAt", "2026-12-20T11:00:00Z"),
            Map.entry("durationMinutes", 60),
            Map.entry("duration", 60),
            Map.entry("accessToken", "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.signature"),
            Map.entry("trainerName", "Jane.Doe"),
            Map.entry("traineeName", "John.Smith"),
            Map.entry("counterpartName", "Jane.Doe")
    );

    private static final Map<String, Object> PARAMETERS = Map.ofEntries(
            Map.entry("id", 1L),
            Map.entry("trainerId", 1L),
            Map.entry("traineeId", 2L),
            Map.entry("username", "John.Smith"),
            Map.entry("periodFrom", "2026-01-01"),
            Map.entry("periodTo", "2026-12-31"),
            Map.entry("fromDate", "2026-01-01"),
            Map.entry("toDate", "2026-12-31"),
            Map.entry("trainerName", "Jane.Doe"),
            Map.entry("traineeName", "John.Smith"),
            Map.entry("trainingType", "YOGA"),
            Map.entry("type", "YOGA"),
            Map.entry("audience", "WOMEN"),
            Map.entry("startedAt", "2026-12-20T10:00:00Z"),
            Map.entry("finishedAt", "2026-12-20T11:00:00Z")
    );

    private OpenApiExamples() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void apply(final OpenAPI api) {
        if (api.getComponents() == null || api.getComponents().getSchemas() == null) {
            return;
        }

        for (final Schema<?> schema : api.getComponents().getSchemas().values()) {
            final Map<String, Schema> properties = schema.getProperties();

            if (properties != null) {
                properties.forEach(OpenApiExamples::property);
            }
        }
    }

    static void parameter(final Parameter parameter) {
        final Object example = PARAMETERS.get(parameter.getName());

        if (example != null && parameter.getExample() == null) {
            parameter.setExample(example);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void property(final String name, final Schema schema) {
        if (schema.getExample() != null || schema.get$ref() != null) {
            return;
        }

        if (schema.getEnum() != null && !schema.getEnum().isEmpty()) {
            schema.setExample(schema.getEnum().get(0));
            return;
        }

        final Object named = BY_NAME.get(name);

        if (named != null) {
            schema.setExample(named);
            return;
        }

        final String type = schema.getType();
        final String format = schema.getFormat();

        if ("boolean".equals(type)) {
            schema.setExample(true);
        } else if ("integer".equals(type)) {
            schema.setExample(1);
        } else if ("number".equals(type)) {
            schema.setExample(BigDecimal.ONE);
        } else if ("string".equals(type)) {
            schema.setExample(switch (String.valueOf(format)) {
                case "date" -> "2026-12-20";
                case "date-time" -> "2026-12-20T10:00:00Z";
                default -> "string";
            });
        }
    }

}
