package com.undoschool.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponseDTO {
    private Long id;
    /**
     * ISO-8601 string already converted to the consumer's timezone (e.g. parent's timezone).
     */
    private String startTime;
    private String endTime;
}