package com.library.vendor.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mirror of the event published by Book Service.
 * Kafka deserialises the JSON payload into this class.
 */
@Data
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
