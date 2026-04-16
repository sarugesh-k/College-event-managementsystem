package com.collegeeventsystem.config;

import com.collegeeventsystem.model.Event;
import com.collegeeventsystem.repository.EventRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedEvents(EventRepository eventRepository) {
        return args -> {
            if (eventRepository.count() > 0) {
                return;
            }

            Event workshop = new Event();
            workshop.setTitle("AI Innovation Workshop");
            workshop.setDescription("A hands-on workshop covering prompt engineering, AI ethics, and project prototyping for students across departments.");
            workshop.setDate(LocalDateTime.now().plusDays(7).withHour(10).withMinute(0));
            workshop.setDepartment("Computer Science");
            workshop.setType("Workshop");
            workshop.setCapacity(120);

            Event seminar = new Event();
            seminar.setTitle("Future Leaders Seminar");
            seminar.setDescription("An industry seminar focused on leadership, communication, and career growth with guest alumni speakers.");
            seminar.setDate(LocalDateTime.now().plusDays(12).withHour(14).withMinute(30));
            seminar.setDepartment("Management Studies");
            seminar.setType("Seminar");
            seminar.setCapacity(80);

            Event cultural = new Event();
            cultural.setTitle("Campus Cultural Night");
            cultural.setDescription("An evening celebration of dance, music, spoken word, and inter-department performances.");
            cultural.setDate(LocalDateTime.now().plusDays(20).withHour(18).withMinute(0));
            cultural.setDepartment("Cultural Council");
            cultural.setType("Cultural Program");
            cultural.setCapacity(250);

            eventRepository.saveAll(List.of(workshop, seminar, cultural));
        };
    }
}
