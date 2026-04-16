package com.collegeeventsystem.service;

import com.collegeeventsystem.dto.EventDashboardView;
import com.collegeeventsystem.dto.EventFilterForm;
import com.collegeeventsystem.dto.EventForm;
import com.collegeeventsystem.exception.ResourceNotFoundException;
import com.collegeeventsystem.model.Event;
import com.collegeeventsystem.repository.DepartmentRegistrationCount;
import com.collegeeventsystem.repository.EventRepository;
import com.collegeeventsystem.repository.RegistrationRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class EventService {

    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public EventService(EventRepository eventRepository, RegistrationRepository registrationRepository) {
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    public List<Event> getUpcomingEvents() {
        return eventRepository.findAllByDateGreaterThanEqualOrderByDateAsc(LocalDateTime.now());
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll(Sort.by("date").ascending());
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event with id " + id + " was not found."));
    }

    public Event createEvent(EventForm form) {
        Event event = new Event();
        applyForm(event, form);
        return eventRepository.save(event);
    }

    public Event updateEvent(Long id, EventForm form) {
        Event event = getEventById(id);
        applyForm(event, form);
        return eventRepository.save(event);
    }

    public void deleteEvent(Long id) {
        Event event = getEventById(id);
        eventRepository.delete(event);
    }

    public List<Event> filterEvents(EventFilterForm filter) {
        Specification<Event> specification = Specification.where(null);

        if (filter.getDate() != null) {
            LocalDateTime start = filter.getDate().atStartOfDay();
            LocalDateTime end = filter.getDate().atTime(LocalTime.MAX);
            specification = specification.and((root, query, cb) -> cb.between(root.get("date"), start, end));
        }

        if (StringUtils.hasText(filter.getDepartment())) {
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("department")), "%" + filter.getDepartment().trim().toLowerCase() + "%"));
        }

        if (StringUtils.hasText(filter.getType())) {
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("type")), "%" + filter.getType().trim().toLowerCase() + "%"));
        }

        return eventRepository.findAll(specification, Sort.by("date").ascending());
    }

    public List<EventDashboardView> getDashboardViews(EventFilterForm filter) {
        return filterEvents(filter).stream()
                .map(event -> {
                    long totalRegistrations = registrationRepository.countByEventId(event.getId());
                    return new EventDashboardView(
                            event,
                            totalRegistrations,
                            Math.max(event.getCapacity() - (int) totalRegistrations, 0),
                            getDepartmentCounts(event.getId())
                    );
                })
                .toList();
    }

    public EventForm toForm(Event event) {
        EventForm form = new EventForm();
        form.setTitle(event.getTitle());
        form.setDescription(event.getDescription());
        form.setDate(event.getDate());
        form.setDepartment(event.getDepartment());
        form.setType(event.getType());
        form.setCapacity(event.getCapacity());
        return form;
    }

    private void applyForm(Event event, EventForm form) {
        event.setTitle(form.getTitle().trim());
        event.setDescription(form.getDescription().trim());
        event.setDate(form.getDate());
        event.setDepartment(form.getDepartment().trim());
        event.setType(form.getType().trim());
        event.setCapacity(form.getCapacity());
    }

    private Map<String, Long> getDepartmentCounts(Long eventId) {
        List<DepartmentRegistrationCount> counts = registrationRepository.countRegistrationsByDepartment(eventId);
        Map<String, Long> registrationsByDepartment = new LinkedHashMap<>();
        counts.forEach(entry -> registrationsByDepartment.put(entry.getDepartment(), entry.getTotal()));
        return registrationsByDepartment;
    }
}
