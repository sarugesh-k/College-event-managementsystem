package com.collegeeventsystem.service;

import com.collegeeventsystem.dto.RegistrationForm;
import com.collegeeventsystem.exception.DuplicateRegistrationException;
import com.collegeeventsystem.exception.EventCapacityExceededException;
import com.collegeeventsystem.model.Event;
import com.collegeeventsystem.model.Registration;
import com.collegeeventsystem.repository.DepartmentRegistrationCount;
import com.collegeeventsystem.repository.RegistrationRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventService eventService;

    public RegistrationService(RegistrationRepository registrationRepository, EventService eventService) {
        this.registrationRepository = registrationRepository;
        this.eventService = eventService;
    }

    public Registration registerForEvent(RegistrationForm form) {
        Event event = eventService.getEventById(form.getEventId());
        long registrations = registrationRepository.countByEventId(event.getId());

        if (registrations >= event.getCapacity()) {
            throw new EventCapacityExceededException("This event is already full.");
        }

        if (registrationRepository.existsByEventIdAndEmailIgnoreCase(event.getId(), form.getEmail().trim())) {
            throw new DuplicateRegistrationException("This email is already registered for the selected event.");
        }

        Registration registration = new Registration();
        registration.setStudentName(form.getStudentName().trim());
        registration.setEmail(form.getEmail().trim());
        registration.setDepartment(form.getDepartment().trim());
        registration.setEvent(event);
        return registrationRepository.save(registration);
    }

    public List<Registration> getRegistrationsForStudent(String email) {
        if (!StringUtils.hasText(email)) {
            return List.of();
        }
        return registrationRepository.findByEmailIgnoreCaseOrderByEventDateAsc(email.trim());
    }

    public long getTotalRegistrations(Long eventId) {
        return registrationRepository.countByEventId(eventId);
    }

    public int getRemainingSeats(Event event) {
        return Math.max(event.getCapacity() - (int) registrationRepository.countByEventId(event.getId()), 0);
    }

    public Map<String, Long> getRegistrationsByDepartment(Long eventId) {
        Map<String, Long> counts = new LinkedHashMap<>();
        List<DepartmentRegistrationCount> departmentCounts = registrationRepository.countRegistrationsByDepartment(eventId);
        departmentCounts.forEach(entry -> counts.put(entry.getDepartment(), entry.getTotal()));
        return counts;
    }
}
