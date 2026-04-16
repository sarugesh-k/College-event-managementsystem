package com.collegeeventsystem.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required.")
    @Size(max = 120, message = "Title must be at most 120 characters.")
    @Column(nullable = false, length = 120)
    private String title;

    @NotBlank(message = "Description is required.")
    @Size(max = 2000, message = "Description must be at most 2000 characters.")
    @Column(nullable = false, length = 2000)
    private String description;

    @NotNull(message = "Event date is required.")
    @Future(message = "Event date must be in the future.")
    @Column(nullable = false)
    private LocalDateTime date;

    @NotBlank(message = "Department is required.")
    @Size(max = 100, message = "Department must be at most 100 characters.")
    @Column(nullable = false, length = 100)
    private String department;

    @NotBlank(message = "Event type is required.")
    @Size(max = 80, message = "Event type must be at most 80 characters.")
    @Column(nullable = false, length = 80)
    private String type;

    @NotNull(message = "Capacity is required.")
    @Positive(message = "Capacity must be greater than zero.")
    @Column(nullable = false)
    private Integer capacity;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("registeredAt DESC")
    @JsonIgnore
    private List<Registration> registrations = new ArrayList<>();

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("submittedAt DESC")
    @JsonIgnore
    private List<Feedback> feedbackEntries = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public List<Registration> getRegistrations() {
        return registrations;
    }

    public void setRegistrations(List<Registration> registrations) {
        this.registrations = registrations;
    }

    public List<Feedback> getFeedbackEntries() {
        return feedbackEntries;
    }

    public void setFeedbackEntries(List<Feedback> feedbackEntries) {
        this.feedbackEntries = feedbackEntries;
    }
}
