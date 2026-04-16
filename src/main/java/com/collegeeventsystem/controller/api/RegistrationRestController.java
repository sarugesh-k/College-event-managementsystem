package com.collegeeventsystem.controller.api;

import com.collegeeventsystem.dto.RegistrationForm;
import com.collegeeventsystem.model.Registration;
import com.collegeeventsystem.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/register")
public class RegistrationRestController {

    private final RegistrationService registrationService;

    public RegistrationRestController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    public Registration register(@Valid @RequestBody RegistrationForm form) {
        return registrationService.registerForEvent(form);
    }
}
