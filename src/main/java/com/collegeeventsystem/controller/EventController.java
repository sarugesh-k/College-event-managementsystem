package com.collegeeventsystem.controller;

import com.collegeeventsystem.dto.FeedbackForm;
import com.collegeeventsystem.dto.RegistrationForm;
import com.collegeeventsystem.model.Event;
import com.collegeeventsystem.service.EventService;
import com.collegeeventsystem.service.FeedbackService;
import com.collegeeventsystem.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping
public class EventController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final FeedbackService feedbackService;

    public EventController(EventService eventService,
                           RegistrationService registrationService,
                           FeedbackService feedbackService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.feedbackService = feedbackService;
    }

    @GetMapping({"/", "/events"})
    public String viewEvents(Model model) {
        model.addAttribute("events", eventService.getUpcomingEvents());
        model.addAttribute("now", LocalDateTime.now());
        return "index";
    }

    @GetMapping("/events/{id}")
    public String viewEventDetails(@PathVariable Long id, Model model) {
        Event event = eventService.getEventById(id);
        model.addAttribute("event", event);
        model.addAttribute("remainingSeats", registrationService.getRemainingSeats(event));
        model.addAttribute("feedbackList", feedbackService.getFeedbackForEvent(id));
        model.addAttribute("now", LocalDateTime.now());
        return "event-details";
    }

    @GetMapping("/events/{id}/register")
    public String showRegistrationForm(@PathVariable Long id, Model model) {
        Event event = eventService.getEventById(id);
        RegistrationForm registrationForm = new RegistrationForm();
        registrationForm.setEventId(event.getId());
        model.addAttribute("event", event);
        model.addAttribute("registrationForm", registrationForm);
        return "register";
    }

    @PostMapping("/register")
    public String registerForEvent(@Valid @ModelAttribute("registrationForm") RegistrationForm registrationForm,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        Event event = eventService.getEventById(registrationForm.getEventId());
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", event);
            return "register";
        }

        registrationService.registerForEvent(registrationForm);
        redirectAttributes.addFlashAttribute("successMessage", "Registration completed successfully.");
        redirectAttributes.addAttribute("email", registrationForm.getEmail());
        return "redirect:/my-registrations";
    }

    @GetMapping("/my-registrations")
    public String viewMyRegistrations(@RequestParam(required = false) String email, Model model) {
        model.addAttribute("email", email);
        model.addAttribute("registrations", registrationService.getRegistrationsForStudent(email));
        model.addAttribute("now", LocalDateTime.now());
        return "my-registrations";
    }

    @GetMapping("/events/{id}/feedback")
    public String showFeedbackForm(@PathVariable Long id, Model model) {
        Event event = eventService.getEventById(id);
        FeedbackForm feedbackForm = new FeedbackForm();
        feedbackForm.setEventId(event.getId());
        model.addAttribute("event", event);
        model.addAttribute("feedbackForm", feedbackForm);
        return "feedback";
    }

    @PostMapping("/feedback")
    public String submitFeedback(@Valid @ModelAttribute("feedbackForm") FeedbackForm feedbackForm,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        Event event = eventService.getEventById(feedbackForm.getEventId());
        if (bindingResult.hasErrors()) {
            model.addAttribute("event", event);
            return "feedback";
        }

        feedbackService.submitFeedback(feedbackForm);
        redirectAttributes.addFlashAttribute("successMessage", "Feedback submitted successfully.");
        return "redirect:/events/" + feedbackForm.getEventId();
    }
}
