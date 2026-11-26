package com.csh.util;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;

/**
 * Factory class for creating configured Gson instances.
 * Registers custom type adapters for Java 8 time types (LocalTime, Duration, DayOfWeek).
 */
public class GsonFactory {
    private GsonFactory() {}

    /**
     * Creates a Gson instance configured for the application's needs.
     * Registers adapters for LocalTime, Duration, and DayOfWeek.
     *
     * @return a configured Gson instance
     */
    public static Gson create() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
                .registerTypeAdapter(Duration.class, new DurationAdapter())
                .registerTypeAdapter(DayOfWeek.class, new DayOfWeekAdapter())
                .serializeNulls()
                .create();
    }

    private static class LocalTimeAdapter implements JsonSerializer<LocalTime>, JsonDeserializer<LocalTime> {
        @Override
        public JsonElement serialize(LocalTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public LocalTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return LocalTime.parse(json.getAsString());
        }
    }

    private static class DurationAdapter implements JsonSerializer<Duration>, JsonDeserializer<Duration> {
        @Override
        public JsonElement serialize(Duration src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.toString());
        }

        @Override
        public Duration deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return Duration.parse(json.getAsString());
        }
    }

    private static class DayOfWeekAdapter implements JsonSerializer<DayOfWeek>, JsonDeserializer<DayOfWeek> {
        @Override
        public JsonElement serialize(DayOfWeek src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.name());
        }

        @Override
        public DayOfWeek deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            return DayOfWeek.valueOf(json.getAsString().toUpperCase());
        }
    }
}
