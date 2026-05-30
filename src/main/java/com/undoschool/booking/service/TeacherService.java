package com.undoschool.booking.service;

import com.undoschool.booking.dto.OfferingResponseDTO;
import com.undoschool.booking.dto.SessionRequestDTO;
import com.undoschool.booking.dto.SessionResponseDTO;
import com.undoschool.booking.entity.Offering;
import com.undoschool.booking.entity.Session;
import com.undoschool.booking.entity.User;
import com.undoschool.booking.exception.ResourceNotFoundException;
import com.undoschool.booking.repository.OfferingRepository;
import com.undoschool.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final UserRepository userRepository;
    private final OfferingRepository offeringRepository;

    /**
     * Create an offering for a teacher.
     */
    @Transactional
    public OfferingResponseDTO createOffering(Long teacherId, String title) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found: " + teacherId));

        // Optional: you can validate role == TEACHER here
        Offering offering = Offering.builder()
                .title(title)
                .teacher(teacher)
                .build();

        Offering saved = offeringRepository.save(offering);

        return OfferingResponseDTO.builder()
                .id(saved.getId())
                .title(saved.getTitle())
                .teacherId(teacher.getId())
                .sessions(List.of())
                .build();
    }

    /**
     * Add sessions to an offering. Parses incoming ISO-8601 strings (with offset) into Instant and persists them.
     */
    @Transactional
    public void addSessions(Long teacherId, Long offeringId, List<SessionRequestDTO> sessionDTOs) {
        Offering offering = offeringRepository.findByIdWithSessions(offeringId)
                .orElseThrow(() -> new ResourceNotFoundException("Offering not found: " + offeringId));

        if (!offering.getTeacher().getId().equals(teacherId)) {
            throw new ResourceNotFoundException("Offering not found for teacher: " + teacherId);
        }

        // Convert each DTO into Session (Instant parsing) and add to offering
        for (SessionRequestDTO dto : sessionDTOs) {
            // Parse using OffsetDateTime (flexible for offset-containing ISO strings)
            var startInstant = OffsetDateTime.parse(dto.getStartTime()).toInstant();
            var endInstant = OffsetDateTime.parse(dto.getEndTime()).toInstant();

            Session session = Session.builder()
                    .startTime(startInstant)
                    .endTime(endInstant)
                    .offering(offering)
                    .build();

            offering.getSessions().add(session);
        }

        // Save offering; cascade will persist sessions
        offeringRepository.save(offering);
    }

    // Helper to map entity -> DTO using teacher timezone as baseline if needed
    private SessionResponseDTO mapSession(Session session, String timezone) {
        ZonedDateTime start = ZonedDateTime.ofInstant(session.getStartTime(), ZoneId.of(timezone));
        ZonedDateTime end = ZonedDateTime.ofInstant(session.getEndTime(), ZoneId.of(timezone));
        return SessionResponseDTO.builder()
                .id(session.getId())
                .startTime(start.toString())
                .endTime(end.toString())
                .build();
    }

    /**
     * Fetch all offerings for a teacher.
     */
    @Transactional(readOnly = true)
    public List<OfferingResponseDTO> getTeacherOfferings(Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found: " + teacherId));

        List<Offering> offerings = offeringRepository.findAll().stream()
                .filter(o -> o.getTeacher().getId().equals(teacherId))
                .toList();

        return offerings.stream()
                .map(o -> mapOfferingToDto(o, teacher.getTimezone()))
                .collect(Collectors.toList());
    }
    /**
     * Mapping helper: convert offering and its sessions into DTO with timezone conversion
     */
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
}