package dev.cerez.titan.infrastructure.model.out;

public record LogRecord(String message, String thread, String level, long time) {
}
