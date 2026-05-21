package com.library.vendor.controller;

import com.library.vendor.model.VendorOrder;
import com.library.vendor.model.VendorOrderStatus;
import com.library.vendor.repository.VendorOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * VENDOR-facing endpoints
 * GET  /api/vendors/orders          — list all received orders
 * PUT  /api/vendors/orders/{id}/ship — vendor marks order as shipped
 */
@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorOrderRepository vendorOrderRepository;

    @GetMapping("/orders")
    public ResponseEntity<List<VendorOrder>> listOrders() {
        return ResponseEntity.ok(vendorOrderRepository.findAll());
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<VendorOrder> getOrder(@PathVariable UUID orderId) {
        return vendorOrderRepository.findById(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Vendor ships the order — status advances to SHIPPED */
    @PutMapping("/orders/{orderId}/ship")
    public ResponseEntity<VendorOrder> shipOrder(@PathVariable UUID orderId) {
        VendorOrder order = vendorOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setStatus(VendorOrderStatus.SHIPPED);
        order.setProcessedAt(LocalDateTime.now());
        return ResponseEntity.ok(vendorOrderRepository.save(order));
    }
}
