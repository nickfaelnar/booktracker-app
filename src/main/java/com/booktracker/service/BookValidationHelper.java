package com.booktracker.service;

public final class BookValidationHelper {
    private BookValidationHelper() {}

    public static String sanitizeSearchInput(String raw) {
        return raw == null ? "" : raw.trim().toLowerCase();
    }
}
