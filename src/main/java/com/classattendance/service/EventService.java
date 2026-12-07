package com.classattendance.service;

import com.classattendance.model.EventInfo;

import java.util.List;
import java.util.Optional;

/** Events. Used by Limbs 2, 3 and 4. */
public interface EventService {

    /** All events, in id order. */
    List<EventInfo> listEvents();

    Optional<EventInfo> findEvent(Long eventId);

    /**
     * Creates the event when {@code event.getId()} is null, otherwise updates it.
     * The caller supplies {@code status}; lifecycle rules are still open (OD-9).
     *
     * @throws IllegalArgumentException when updating an id that does not exist
     */
    EventInfo saveEvent(EventInfo event);
}
