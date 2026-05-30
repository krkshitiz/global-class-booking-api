package com.undoschool.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionRequestDTO {
    /**
     * Expect ISO-8601 strings with offset/timezone (e.g. "2026-05-30T10:00:00+05:30" or "2026-05-30T04:30:00Z")
     */
    private String startTime;
    private String endTime;
}