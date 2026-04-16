package com.collegeeventsystem.service;

import com.collegeeventsystem.dto.FeedbackForm;
import com.collegeeventsystem.exception.BusinessException;
import com.collegeeventsystem.model.Event;
import com.collegeeventsystem.model.Feedback;
import com.collegeeventsystem.repository.FeedbackRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final EventService eventService;

    public FeedbackService(FeedbackRepository feedbackRepository, EventService eventService) {
        this.feedbackRepository = feedbackRepository;
        this.eventService = eventService;
    }

    public Feedback submitFeedback(FeedbackForm form) {
        Event event = eventService.getEventById(form.getEventId());
        if (event.getDate().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Feedback can only be submitted after the event has taken place.");
        }

        Feedback feedback = new Feedback();
        feedback.setEvent(event);
        feedback.setRating(form.getRating());
        feedback.setComments(form.getComments().trim());
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getFeedbackForEvent(Long eventId) {
        return feedbackRepository.findByEventIdOrderBySubmittedAtDesc(eventId);
    }
}
