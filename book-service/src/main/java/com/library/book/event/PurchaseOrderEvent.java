package com.library.book.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Async event published to Kafka topic "purchase_order.created".
 * Vendor Service consumes this independently — no blocking call.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderEvent {

    private UUID orderId;
    private UUID bookId;
    private String bookTitle;
    private String bookIsbn;
    private UUID vendorId;
    private int quantity;
    private LocalDateTime createdAt;
}
