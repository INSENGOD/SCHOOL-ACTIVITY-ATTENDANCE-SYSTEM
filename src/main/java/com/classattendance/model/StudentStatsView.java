package com.classattendance.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * DRAFT view model assembled by the service layer, not a stored table (Section 4 of SPINE_PRD.md).
 * Exact fields and the definition of "missed": OD-6 and OD-13. Export format: OD-15.
 *
 * @param history one row per event
 */
public record StudentStatsView(Long studentId, int totalAttended, int totalMissed, List<HistoryRow> history) {

    /** One history row. {@code recordedAt} and {@code method} are null when the status is MISSED. */
    public record HistoryRow(String eventName, LocalDate eventDate, LocalTime eventTime,
                             AttendanceStatus status, Instant recordedAt, AttendanceMethod method) {
    }
}
