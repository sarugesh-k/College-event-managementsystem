package com.collegeeventsystem.dto;

import com.collegeeventsystem.model.Event;

import java.util.Map;

public record EventDashboardView(
        Event event,
        long totalRegistrations,
        int remainingSeats,
        Map<String, Long> registrationsByDepartment
) {
}
