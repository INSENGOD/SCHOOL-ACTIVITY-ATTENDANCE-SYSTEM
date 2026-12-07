package com.classattendance.service.stub;

import com.classattendance.model.EventInfo;
import com.classattendance.model.EventStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventServiceStubTest {

    private final EventServiceStub service = new EventServiceStub();

    private EventInfo newEvent() {
        return new EventInfo(null, "New event", LocalDate.of(2030, 1, 1), LocalTime.NOON, "Test", EventStatus.UPCOMING);
    }

    @Test
    void starts_with_a_few_fake_events_in_id_order() {
        var events = service.listEvents();

        assertThat(events).hasSizeGreaterThanOrEqualTo(3);
        assertThat(events).extracting(EventInfo::getId).isSorted();
    }

    @Test
    void saving_an_event_without_an_id_creates_it() {
        var before = service.listEvents().size();

        var saved = service.saveEvent(newEvent());

        assertThat(saved.getId()).isNotNull();
        assertThat(service.listEvents()).hasSize(before + 1);
        assertThat(service.findEvent(saved.getId())).contains(saved);
    }

    @Test
    void saving_an_event_with_an_id_updates_it() {
        var saved = service.saveEvent(newEvent());
        var before = service.listEvents().size();

        saved.setName("Renamed");
        service.saveEvent(saved);

        assertThat(service.listEvents()).hasSize(before);
        assertThat(service.findEvent(saved.getId()).orElseThrow().getName()).isEqualTo("Renamed");
    }

    @Test
    void updating_an_unknown_id_is_rejected() {
        var event = newEvent();
        event.setId(9999L);

        assertThatThrownBy(() -> service.saveEvent(event)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void an_unknown_or_null_id_finds_nothing() {
        assertThat(service.findEvent(9999L)).isEmpty();
        assertThat(service.findEvent(null)).isEmpty();
    }
}
