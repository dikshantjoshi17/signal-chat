package dev.joshi.chat;

final class Rules {
    static String name(String raw) {
        String value = raw == null ? "" : raw.strip();
        if (!value.matches("[a-zA-Z0-9_ -]{2,24}")) throw new IllegalArgumentException("Invalid name");
        return value;
    }
    static String body(String raw) {
        String value = raw == null ? "" : raw.strip();
        if (value.isEmpty() || value.length()>1500) throw new IllegalArgumentException("Invalid message");
        return value;
    }
}
