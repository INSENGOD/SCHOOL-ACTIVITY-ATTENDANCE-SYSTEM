package com.classattendance.service.stub;

import com.classattendance.model.AttendanceEntry;
import com.classattendance.model.AttendanceMethod;
import com.classattendance.model.DashboardSummary;
import com.classattendance.model.StudentStatsView;
import com.classattendance.service.AttendanceService;
import com.classattendance.service.EventService;
import com.classattendance.service.StudentService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory {@link AttendanceService}. Active unless the {@code db} profile is on.
 *
 * <p>Three behaviors are PLACEHOLDERS because they depend on open decisions. Do not "fix" them to make a limb
 * work: propose the change (Rule 4 of SPINE_PRD.md).
 * <ul>
 *   <li>{@code record}: no duplicate or closed-event rule (OD-8, OD-9).</li>
 *   <li>{@code getDashboardSummary}: the two counts are real, the percentage is a fixed 0.0 (OD-6).</li>
 *   <li>{@code getStudentStats}: fixed zeros and an empty history (OD-6, OD-13).</li>
 * </ul>
 */
@Service
@Profile("!db")
public class AttendanceServiceStub implements AttendanceService {

    private final EventService eventService;
    private final StudentService studentService;
    private final List<AttendanceEntry> entries = new CopyOnWriteArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public AttendanceServiceStub(EventService eventService, StudentService studentService) {
        this.eventService = eventService;
        this.studentService = studentService;
    }

    @Override
    public List<AttendanceEntry> listForEvent(Long eventId) {
        return entries.stream().filter(e -> Objects.equals(e.getEventId(), eventId)).toList();
    }

    @Override
    public AttendanceEntry record(Long eventId, Long studentId, AttendanceMethod method) {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(method, "method");
        // PLACEHOLDER (OD-8, OD-9): no duplicate or closed-event check on purpose.
        AttendanceEntry entry = new AttendanceEntry(nextId.getAndIncrement(), eventId, studentId, Instant.now(), method);
        entries.add(entry);
        return entry;
    }

    @Override
    public DashboardSummary getDashboardSummary() {
        // PLACEHOLDER (OD-6): the percentage formula is not decided yet.
        return new DashboardSummary(eventService.listEvents().size(), studentService.listStudents().size(), 0.0);
    }

    @Override
    public StudentStatsView getStudentStats(Long studentId) {
        // PLACEHOLDER (OD-6, OD-13): totals and history are not calculated yet.
        return new StudentStatsView(studentId, 0, 0, List.of());
    }
}
