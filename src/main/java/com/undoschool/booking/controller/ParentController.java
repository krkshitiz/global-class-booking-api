package com.undoschool.booking.controller;

import com.undoschool.booking.dto.OfferingResponseDTO;
import com.undoschool.booking.service.ParentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parents")
@RequiredArgsConstructor
@Tag(name = "Parent APIs", description = "APIs for parents to browse and book offerings")
public class ParentController {

    private final ParentService parentService;

    @GetMapping("/{parentId}/offerings/available")
    @Operation(summary = "Get available offerings for a parent (excluding already booked)")
    public ResponseEntity<List<OfferingResponseDTO>> getAvailableOfferings(
            @PathVariable Long parentId) {
        List<OfferingResponseDTO> offerings = parentService.getAvailableOfferings(parentId);
        return ResponseEntity.ok(offerings);
    }

    @PostMapping("/{parentId}/bookings/{offeringId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Book an offering for a parent")
    public ResponseEntity<Void> bookOffering(
            @PathVariable Long parentId,
            @PathVariable Long offeringId) {
        parentService.bookOffering(parentId, offeringId);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{parentId}/bookings")
    @Operation(summary = "Get all booked offerings for a parent")
    public ResponseEntity<List<OfferingResponseDTO>> getParentBookings(
            @PathVariable Long parentId) {
        List<OfferingResponseDTO> bookings = parentService.getBookings(parentId);
        return ResponseEntity.ok(bookings);
    }
}