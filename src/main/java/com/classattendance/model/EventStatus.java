package com.classattendance.model;

/**
 * Allowed values for {@code EventInfo.status} (OD-3, reference set).
 * Lifecycle rules (stored or derived, what each state allows) are still open: OD-9.
 */
public enum EventStatus {
    UPCOMING, ONGOING, COMPLETED
}
