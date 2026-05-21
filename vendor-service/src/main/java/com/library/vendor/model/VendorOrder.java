package com.library.vendor.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vendor_orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VendorOrder {

    @Id
    private UUID orderId;          // Same as PurchaseOrder.id from book-service

    @Column(name = "book_id",    nullable = false) private UUID bookId;
    @Column(name = "book_title", nullable = false) private String bookTitle;
    @Column(name = "book_isbn")                    private String bookIsbn;
    @Column(name = "vendor_id",  nullable = false) private UUID vendorId;
    @Column(nullable = false)                      private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VendorOrderStatus status;

    @Column(name = "received_at") private LocalDateTime receivedAt;
    @Column(name = "processed_at") private LocalDateTime processedAt;
}
