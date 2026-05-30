package com.undoschool.booking.repository;

import com.undoschool.booking.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SessionRepository extends JpaRepository<Session, Long> {

    /**
     * Check whether any session of the offerings already booked by the parent overlaps
     * with any session of the offering identified by :newOfferingId.
     *
     * Overlap logic: (s1.startTime < s2.endTime) AND (s1.endTime > s2.startTime)
     *
     * Returns true if there is at least one overlapping session, false otherwise.
     */
    @Query(
            "SELECT CASE WHEN (COUNT(s1) > 0) THEN true ELSE false END " +
                    "FROM Booking b " +
                    "JOIN b.offering o " +
                    "JOIN o.sessions s1, Session s2 " +   // cross-join s2 and then filter by offering id
                    "WHERE b.parent.id = :parentId " +
                    "AND s2.offering.id = :newOfferingId " +
                    "AND s1.startTime < s2.endTime " +
                    "AND s1.endTime > s2.startTime"
    )
    boolean hasOverlappingSessions(@Param("parentId") Long parentId, @Param("newOfferingId") Long newOfferingId);
}