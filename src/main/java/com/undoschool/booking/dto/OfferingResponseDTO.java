package com.undoschool.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferingResponseDTO {
    private Long id;
    private String title;
    private Long teacherId;
    private List<SessionResponseDTO> sessions;
}