package com.collegeeventsystem.controller.api;

import com.collegeeventsystem.dto.EventFilterForm;
import com.collegeeventsystem.dto.EventForm;
import com.collegeeventsystem.model.Event;
import com.collegeeventsystem.service.EventService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/events")
public class AdminEventRestController {

    private final EventService eventService;

    public AdminEventRestController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<Event> getEvents(@ModelAttribute EventFilterForm filter) {
        return eventService.filterEvents(filter);
    }

    @PostMapping
    public Event createEvent(@Valid @RequestBody EventForm form) {
        return eventService.createEvent(form);
    }

    @PutMapping("/{id}")
    public Event updateEvent(@PathVariable Long id, @Valid @RequestBody EventForm form) {
        return eventService.updateEvent(id, form);
    }

    @DeleteMapping("/{id}")
    public void deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
    }
}
