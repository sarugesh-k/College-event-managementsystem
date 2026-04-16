package com.collegeeventsystem.repository;

import com.collegeeventsystem.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByEventIdOrderBySubmittedAtDesc(Long eventId);
}
