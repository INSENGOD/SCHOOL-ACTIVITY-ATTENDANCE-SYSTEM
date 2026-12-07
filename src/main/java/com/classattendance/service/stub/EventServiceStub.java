package com.classattendance.service.stub;

import com.classattendance.model.EventInfo;
import com.classattendance.model.EventStatus;
import com.classattendance.service.EventService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** In-memory {@link EventService} with a few FAKE events. Active unless the {@code db} profile is on. */
@Service
@Profile("!db")
public class EventServiceStub implements EventService {

    private final Map<Long, EventInfo> events = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public EventServiceStub() {
        LocalDate today = LocalDate.now();
        store(new EventInfo(null, "Sample event (past)", today.minusDays(7), LocalTime.of(9, 0),
                "Fake data for development.", EventStatus.COMPLETED));
        store(new EventInfo(null, "Sample event (today)", today, LocalTime.of(13, 0),
                "Fake data for development.", EventStatus.ONGOING));
        store(new EventInfo(null, "Sample event (next week)", today.plusDays(7), LocalTime.of(15, 30),
                "Fake data for development.", EventStatus.UPCOMING));
    }

    @Override
    public List<EventInfo> listEvents() {
        return events.values().stream().sorted(Comparator.comparing(EventInfo::getId)).toList();
    }

    @Override
    public Optional<EventInfo> findEvent(Long eventId) {
        return eventId == null ? Optional.empty() : Optional.ofNullable(events.get(eventId));
    }

    @Override
    public EventInfo saveEvent(EventInfo event) {
        Objects.requireNonNull(event, "event");
        if (event.getId() != null && !events.containsKey(event.getId())) {
            throw new IllegalArgumentException("No event with id " + event.getId());
        }
        return store(event);
    }

    private EventInfo store(EventInfo event) {
        if (event.getId() == null) {
            event.setId(nextId.getAndIncrement());
        }
        events.put(event.getId(), event);
        return event;
    }
}
