package com.undoschool.booking.service;

import com.undoschool.booking.dto.OfferingResponseDTO;
import com.undoschool.booking.dto.SessionResponseDTO;
import com.undoschool.booking.entity.Booking;
import com.undoschool.booking.entity.Offering;
import com.undoschool.booking.entity.Session;
import com.undoschool.booking.entity.User;
import com.undoschool.booking.exception.BookingConflictException;
import com.undoschool.booking.exception.ResourceNotFoundException;
import com.undoschool.booking.repository.BookingRepository;
import com.undoschool.booking.repository.OfferingRepository;
import com.undoschool.booking.repository.SessionRepository;
import com.undoschool.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParentService {

    private final UserRepository userRepository;
    private final OfferingRepository offeringRepository;
    private final BookingRepository bookingRepository;
    private final SessionRepository sessionRepository;

    /**
     * Return offerings available to the parent. Excludes offerings already booked by the parent.
     * Converts session instants to the parent's local timezone string representation.
     */
    @Transactional(readOnly = true)
    public List<OfferingResponseDTO> getAvailableOfferings(Long parentId) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found: " + parentId));

        // Find offerings already booked by the parent
        List<Booking> existing = bookingRepository.findByParentId(parentId);
        Set<Long> bookedOfferingIds = existing.stream()
                .map(b -> b.getOffering().getId())
                .collect(Collectors.toSet());

        List<Offering> allOfferings = offeringRepository.findAll();

        return allOfferings.stream()
                .filter(o -> !bookedOfferingIds.contains(o.getId()))
                .map(o -> mapOfferingToDto(o, parent.getTimezone()))
                .collect(Collectors.toList());
    }

    /**
     * Book an entire offering for a parent. Uses pessimistic locking on the parent row to avoid race conditions.
     */
    @Transactional
    public void bookOffering(Long parentId, Long offeringId) {
        // 1. acquire pessimistic lock on parent
        User parent = userRepository.findByIdForUpdate(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found: " + parentId));

        // 2. check offering exists
        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new ResourceNotFoundException("Offering not found: " + offeringId));

        // 3. conflict detection at DB layer
        boolean hasConflict = sessionRepository.hasOverlappingSessions(parentId, offeringId);
        if (hasConflict) {
            throw new BookingConflictException("Schedule conflict detected.");
        }

        // 4. persist booking
        Booking booking = Booking.builder()
                .parent(parent)
                .offering(offering)
                .build();
        bookingRepository.save(booking);
    }

    /**
     * Get offerings the parent has booked, with session times converted to parent's timezone.
     */
    @Transactional(readOnly = true)
    public List<OfferingResponseDTO> getBookings(Long parentId) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found: " + parentId));

        List<Booking> bookings = bookingRepository.findByParentId(parentId);

        return bookings.stream()
                .map(Booking::getOffering)
                .map(o -> mapOfferingToDto(o, parent.getTimezone()))
                .collect(Collectors.toList());
    }

    // Mapping helper: convert offering and its sessions into DTO with timezone conversion
    private OfferingResponseDTO mapOfferingToDto(Offering offering, String timezone) {
        List<SessionResponseDTO> sessions = offering.getSessions().stream()
                .map(s -> mapSession(s, timezone))
                .collect(Collectors.toList());

        return OfferingResponseDTO.builder()
                .id(offering.getId())
                .title(offering.getTitle())
                .teacherId(offering.getTeacher().getId())
                .sessions(sessions)
                .build();
    }

    private SessionResponseDTO mapSession(Session session, String timezone) {
        ZonedDateTime start = ZonedDateTime.ofInstant(session.getStartTime(), ZoneId.of(timezone));
        ZonedDateTime end = ZonedDateTime.ofInstant(session.getEndTime(), ZoneId.of(timezone));
        return SessionResponseDTO.builder()
                .id(session.getId())
                .startTime(start.toString())
                .endTime(end.toString())
                .build();
    }
}