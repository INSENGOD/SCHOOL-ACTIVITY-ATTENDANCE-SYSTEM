package com.classattendance.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Core contract (Section 4 of SPINE_PRD.md). {@code status} values are in {@link EventStatus} (OD-3).
 * DRAFT: lifecycle rules (OD-9).
 */
public class EventInfo {

    private Long id;
    private String name;
    private LocalDate eventDate;
    private LocalTime eventTime;
    private String description;
    private EventStatus status;

    public EventInfo() {
    }

    public EventInfo(Long id, String name, LocalDate eventDate, LocalTime eventTime,
                     String description, EventStatus status) {
        this.id = id;
        this.name = name;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.description = description;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public LocalTime getEventTime() { return eventTime; }
    public void setEventTime(LocalTime eventTime) { this.eventTime = eventTime; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
}
