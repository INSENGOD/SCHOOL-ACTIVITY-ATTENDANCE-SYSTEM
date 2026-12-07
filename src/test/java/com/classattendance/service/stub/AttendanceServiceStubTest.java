package com.classattendance.service.stub;

import com.classattendance.model.AttendanceMethod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AttendanceServiceStubTest {

    private EventServiceStub events;
    private StudentServiceStub students;
    private AttendanceServiceStub service;

    @BeforeEach
    void setUp() {
        events = new EventServiceStub();
        students = new StudentServiceStub();
        service = new AttendanceServiceStub(events, students);
    }

    @Test
    void a_recorded_entry_appears_in_that_events_list_only() {
        var event = events.listEvents().get(0);
        var otherEvent = events.listEvents().get(1);
        var student = students.listStudents().get(0);

        var entry = service.record(event.getId(), student.getId(), AttendanceMethod.NFC);

        assertThat(entry.getId()).isNotNull();
        assertThat(entry.getRecordedAt()).isNotNull();
        assertThat(entry.getMethod()).isEqualTo(AttendanceMethod.NFC);
        assertThat(service.listForEvent(event.getId())).containsExactly(entry);
        assertThat(service.listForEvent(otherEvent.getId())).isEmpty();
    }

    @Test
    void recording_with_a_missing_value_is_rejected() {
        assertThatThrownBy(() -> service.record(null, 1L, AttendanceMethod.MANUAL))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record(1L, null, AttendanceMethod.MANUAL))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> service.record(1L, 1L, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void the_dashboard_summary_counts_are_real_and_the_percentage_is_a_placeholder() {
        var summary = service.getDashboardSummary();

        assertThat(summary.totalEventsCreated()).isEqualTo(events.listEvents().size());
        assertThat(summary.totalStudents()).isEqualTo(students.listStudents().size());
        assertThat(summary.overallAttendancePct()).isZero(); // PLACEHOLDER until OD-6
    }

    @Test
    void the_student_stats_are_a_placeholder_until_od_6_and_od_13() {
        var stats = service.getStudentStats(1L);

        assertThat(stats.studentId()).isEqualTo(1L);
        assertThat(stats.totalAttended()).isZero();
        assertThat(stats.totalMissed()).isZero();
        assertThat(stats.history()).isEmpty();
    }
}
