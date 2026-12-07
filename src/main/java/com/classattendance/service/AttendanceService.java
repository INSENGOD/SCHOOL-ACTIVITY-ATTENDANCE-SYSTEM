package com.classattendance.service;

import com.classattendance.model.AttendanceEntry;
import com.classattendance.model.AttendanceMethod;
import com.classattendance.model.DashboardSummary;
import com.classattendance.model.StudentStatsView;

import java.util.List;

/**
 * Attendance and the figures built from it. Used by Limbs 2, 3, 4 and 6.
 *
 * <p>Three methods touch open decisions, so their stub behavior is a PLACEHOLDER (see the stubs):
 * {@link #record} (duplicate and closed-event rules: OD-8, OD-9), {@link #getDashboardSummary} and
 * {@link #getStudentStats} (formulas and the meaning of "missed": OD-6, OD-13).
 */
public interface AttendanceService {

    /** Entries for one event, in the order they were recorded. */
    List<AttendanceEntry> listForEvent(Long eventId);

    /** Records one attendance entry. PLACEHOLDER (OD-8, OD-9): the stub applies no duplicate or closed-event rule. */
    AttendanceEntry record(Long eventId, Long studentId, AttendanceMethod method);

    /** PLACEHOLDER (OD-6): the percentage is not calculated yet. */
    DashboardSummary getDashboardSummary();

    /** PLACEHOLDER (OD-6, OD-13): totals and history are not calculated yet. */
    StudentStatsView getStudentStats(Long studentId);
}
