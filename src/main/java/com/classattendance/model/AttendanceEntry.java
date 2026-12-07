package com.classattendance.model;

import java.time.Instant;

/**
 * Core contract (Section 4 of SPINE_PRD.md). {@code recordedAt} is an {@link Instant} (UTC), so a server in
 * another time zone cannot shift times. DRAFT: duplicate-entry rule (OD-8).
 */
public class AttendanceEntry {

    private Long id;
    private Long eventId;
    private Long studentId;
    private Instant recordedAt;
    private AttendanceMethod method;

    public AttendanceEntry() {
    }

    public AttendanceEntry(Long id, Long eventId, Long studentId, Instant recordedAt, AttendanceMethod method) {
        this.id = id;
        this.eventId = eventId;
        this.studentId = studentId;
        this.recordedAt = recordedAt;
        this.method = method;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    public AttendanceMethod getMethod() { return method; }
    public void setMethod(AttendanceMethod method) { this.method = method; }
}
