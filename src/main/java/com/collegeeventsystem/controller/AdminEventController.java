package com.collegeeventsystem.controller;

import com.collegeeventsystem.dto.EventFilterForm;
import com.collegeeventsystem.dto.EventForm;
import com.collegeeventsystem.service.EventService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/events")
public class AdminEventController {

    private final EventService eventService;

    public AdminEventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public String dashboard(@ModelAttribute("filter") EventFilterForm filter, Model model) {
        model.addAttribute("eventViews", eventService.getDashboardViews(filter));
        return "admin/dashboard";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("eventForm", new EventForm());
        model.addAttribute("formAction", "/admin/events");
        model.addAttribute("pageTitle", "Create Event");
        return "admin/event-form";
    }

    @PostMapping
    public String createEvent(@Valid @ModelAttribute("eventForm") EventForm eventForm,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/admin/events");
            model.addAttribute("pageTitle", "Create Event");
            return "admin/event-form";
        }

        eventService.createEvent(eventForm);
        redirectAttributes.addFlashAttribute("successMessage", "Event created successfully.");
        return "redirect:/admin/events";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("eventForm", eventService.toForm(eventService.getEventById(id)));
        model.addAttribute("formAction", "/admin/events/" + id);
        model.addAttribute("pageTitle", "Edit Event");
        return "admin/event-form";
    }

    @PostMapping("/{id}")
    public String updateEvent(@PathVariable Long id,
                              @Valid @ModelAttribute("eventForm") EventForm eventForm,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/admin/events/" + id);
            model.addAttribute("pageTitle", "Edit Event");
            return "admin/event-form";
        }

        eventService.updateEvent(id, eventForm);
        redirectAttributes.addFlashAttribute("successMessage", "Event updated successfully.");
        return "redirect:/admin/events";
    }

    @PostMapping("/{id}/delete")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        eventService.deleteEvent(id);
        redirectAttributes.addFlashAttribute("successMessage", "Event deleted successfully.");
        return "redirect:/admin/events";
    }
}
