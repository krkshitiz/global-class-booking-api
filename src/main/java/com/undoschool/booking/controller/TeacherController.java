package com.undoschool.booking.controller;

import com.undoschool.booking.dto.AddSessionsRequestDTO;
import com.undoschool.booking.dto.CreateOfferingRequestDTO;
import com.undoschool.booking.dto.OfferingResponseDTO;
import com.undoschool.booking.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teachers")
@RequiredArgsConstructor
@Tag(name = "Teacher APIs", description = "APIs for teachers to manage offerings and sessions")
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping("/{teacherId}/offerings")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an offering for a teacher")
    public ResponseEntity<OfferingResponseDTO> createOffering(
            @PathVariable Long teacherId,
            @RequestBody CreateOfferingRequestDTO request) {
        OfferingResponseDTO result = teacherService.createOffering(teacherId, request.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/offerings/{offeringId}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add sessions to an offering")
    public ResponseEntity<Void> addSessions(
            @PathVariable Long offeringId,
            @RequestParam Long teacherId,
            @RequestBody AddSessionsRequestDTO request) {
        teacherService.addSessions(teacherId, offeringId, request.getSessions());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{teacherId}/offerings")
    @Operation(summary = "Get all offerings for a teacher")
    public ResponseEntity<List<OfferingResponseDTO>> getTeacherOfferings(
            @PathVariable Long teacherId) {
        List<OfferingResponseDTO> offerings = teacherService.getTeacherOfferings(teacherId);
        return ResponseEntity.ok(offerings);
    }
}