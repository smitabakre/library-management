package com.library.book.controller;

import com.library.book.model.PurchaseOrder;
import com.library.book.service.BookService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * ADMIN endpoint — raises a purchase order (fires Kafka event asynchronously)
 * POST /api/purchase-orders
 *
 * VENDOR callback — confirms delivery and adds book copies
 * POST /api/purchase-orders/{id}/deliver
 */
@RestController
@RequestMapping("/api/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final BookService bookService;

    /** Admin raises PO — triggers async Kafka event to Vendor Service */
    @PostMapping
    public ResponseEntity<PurchaseOrder> raisePurchaseOrder(
            @Valid @RequestBody PurchaseOrderRequest req) {
        PurchaseOrder order = bookService.raisePurchaseOrder(
                req.getBookId(), req.getVendorId(), req.getQuantity());
        return ResponseEntity.accepted().body(order);   // 202 Accepted — async
    }

    /** Vendor notifies delivery → inventory updated */
    @PostMapping("/{orderId}/deliver")
    public ResponseEntity<Void> confirmDelivery(
            @PathVariable UUID orderId,
            @RequestParam(defaultValue = "1") int copiesReceived) {
        bookService.confirmDelivery(orderId, copiesReceived);
        return ResponseEntity.ok().build();
    }

    @Data
    static class PurchaseOrderRequest {
        @NotNull private UUID bookId;
        @NotNull private UUID vendorId;
        @Min(1)  private int quantity = 1;
    }
}
