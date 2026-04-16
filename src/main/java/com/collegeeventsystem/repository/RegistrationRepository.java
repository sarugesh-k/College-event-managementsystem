package com.collegeeventsystem.repository;

import com.collegeeventsystem.model.Registration;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    @EntityGraph(attributePaths = "event")
    List<Registration> findByEmailIgnoreCaseOrderByEventDateAsc(String email);

    long countByEventId(Long eventId);

    boolean existsByEventIdAndEmailIgnoreCase(Long eventId, String email);

    @Query("""
            select r.department as department, count(r) as total
            from Registration r
            where r.event.id = :eventId
            group by r.department
            order by count(r) desc
            """)
    List<DepartmentRegistrationCount> countRegistrationsByDepartment(@Param("eventId") Long eventId);
}
