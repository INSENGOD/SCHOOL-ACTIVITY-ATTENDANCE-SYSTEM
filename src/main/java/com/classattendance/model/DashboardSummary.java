package com.classattendance.model;

/**
 * View model assembled by the service layer, not a stored table (Section 4 of SPINE_PRD.md).
 * The formula for {@code overallAttendancePct} is still open (OD-6).
 */
public record DashboardSummary(int totalEventsCreated, int totalStudents, double overallAttendancePct) {
}
