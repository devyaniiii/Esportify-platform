package com.esportify.backend.enums;

public enum TournamentStatus {
    UPCOMING("Upcoming"), LIVE("Live"), COMPLETED("Completed");

    private final String label;

    TournamentStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Accepts "upcoming", "Upcoming", "UPCOMING", "live" ... */
    public static TournamentStatus parse(String value) {
        if (value == null || value.isBlank() || value.equalsIgnoreCase("all")) return null;
        for (TournamentStatus s : values()) {
            if (s.name().equalsIgnoreCase(value.trim()) || s.label.equalsIgnoreCase(value.trim())) return s;
        }
        throw new com.esportify.backend.exception.EventBadRequestException(
                "Invalid status '" + value + "'. Use Upcoming, Live or Completed");
    }
}
