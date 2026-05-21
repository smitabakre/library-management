package com.library.vendor.consumer;

import com.library.vendor.model.VendorOrder;
import com.library.vendor.model.VendorOrderStatus;
import com.library.vendor.repository.VendorOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Async Kafka consumer — listens to "purchase_order.created" topic.
 * Completely decoupled from Book Service; processes independently.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseOrderConsumer {

    private final VendorOrderRepository vendorOrderRepository;

    @KafkaListener(
        topics     = "${library.kafka.topics.purchase-order-created}",
        groupId    = "vendor-service-group"
    )
    public void handlePurchaseOrder(PurchaseOrderEvent event) {
        log.info("Received purchase order event [orderId={}, book='{}', qty={}]",
                event.getOrderId(), event.getBookTitle(), event.getQuantity());

        VendorOrder order = VendorOrder.builder()
                .orderId(event.getOrderId())
                .bookId(event.getBookId())
                .bookTitle(event.getBookTitle())
                .bookIsbn(event.getBookIsbn())
                .vendorId(event.getVendorId())
                .quantity(event.getQuantity())
                .status(VendorOrderStatus.RECEIVED)
                .receivedAt(LocalDateTime.now())
                .build();

        vendorOrderRepository.save(order);

        log.info("Purchase order saved by vendor service [orderId={}]. " +
                 "Vendor will process and ship asynchronously.", event.getOrderId());

        // In a real system: notify vendor staff, call external vendor API, etc.
    }
}
