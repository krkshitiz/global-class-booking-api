package com.undoschool.booking.repository;

import com.undoschool.booking.entity.Offering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OfferingRepository extends JpaRepository<Offering, Long> {

    /**
     * Fetch an offering together with its sessions to avoid N+1 problems.
     */
    @Query("SELECT o FROM Offering o LEFT JOIN FETCH o.sessions WHERE o.id = :id")
    Optional<Offering> findByIdWithSessions(@Param("id") Long id);
}