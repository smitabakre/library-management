package com.library.book.service;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class AvailabilityInfo {
    private UUID bookId;
    private int availableCopies;
    private LocalDateTime nextReturnDate;
    private Integer daysUntilAvailable;   // null when no copies exist in system
}
