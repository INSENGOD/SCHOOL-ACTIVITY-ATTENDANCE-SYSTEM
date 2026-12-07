package com.classattendance.model;

/**
 * Core contract (Section 4 of SPINE_PRD.md). DRAFT fields: what is written on the NFC tag and how it
 * relates to {@code studentCode} and {@code nfcSerial} (OD-14); whether the three stats fields are
 * stored or computed, and their formulas (OD-6); how students are entered and removed (OD-5).
 */
public class StudentRecord {

    private Long id;
    private String studentCode;
    private String fullName;
    private String nfcSerial;
    private int eventsAttended;
    private int eventsMissed;
    private double attendanceRatePct;

    public StudentRecord() {
    }

    public StudentRecord(Long id, String studentCode, String fullName, String nfcSerial,
                         int eventsAttended, int eventsMissed, double attendanceRatePct) {
        this.id = id;
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.nfcSerial = nfcSerial;
        this.eventsAttended = eventsAttended;
        this.eventsMissed = eventsMissed;
        this.attendanceRatePct = attendanceRatePct;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getNfcSerial() { return nfcSerial; }
    public void setNfcSerial(String nfcSerial) { this.nfcSerial = nfcSerial; }
    public int getEventsAttended() { return eventsAttended; }
    public void setEventsAttended(int eventsAttended) { this.eventsAttended = eventsAttended; }
    public int getEventsMissed() { return eventsMissed; }
    public void setEventsMissed(int eventsMissed) { this.eventsMissed = eventsMissed; }
    public double getAttendanceRatePct() { return attendanceRatePct; }
    public void setAttendanceRatePct(double attendanceRatePct) { this.attendanceRatePct = attendanceRatePct; }
}
