package com.library.book.service;

import com.library.book.event.PurchaseOrderEvent;
import com.library.book.model.*;
import com.library.book.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final KafkaTemplate<String, PurchaseOrderEvent> kafkaTemplate;

    @Value("${library.borrow.duration-days:7}")
    private int borrowDurationDays;

    @Value("${library.kafka.topics.purchase-order-created}")
    private String purchaseOrderTopic;

    // ── USER: Search ──────────────────────────────────────────────────────────

    public List<Book> searchBooks(String query, Genre genre) {
        if (genre != null && query != null && !query.isBlank()) {
            return bookRepository.findByGenreAndTitleContainingIgnoreCase(genre, query);
        } else if (genre != null) {
            return bookRepository.findByGenre(genre);
        } else if (query != null && !query.isBlank()) {
            return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
        }
        return bookRepository.findAll();
    }

    // ── USER: Borrow ──────────────────────────────────────────────────────────

    @Transactional
    public BorrowResult borrowBook(String userId, UUID bookId) {
        Optional<BookCopy> availableCopy =
                bookCopyRepository.findFirstByBook_IdAndStatus(bookId, CopyStatus.AVAILABLE);

        if (availableCopy.isPresent()) {
            BorrowRecord record = createBorrowRecord(userId, availableCopy.get());
            return BorrowResult.success(record);
        }

        // No copy available — find next return date for Admin to inform user
        LocalDateTime nextReturn = getNextReturnDate(bookId);
        boolean hasCopiesInSystem = (nextReturn != null);
        return BorrowResult.unavailable(nextReturn, hasCopiesInSystem);
    }

    private BorrowRecord createBorrowRecord(String userId, BookCopy copy) {
        copy.setStatus(CopyStatus.BORROWED);
        bookCopyRepository.save(copy);

        LocalDateTime now = LocalDateTime.now();
        BorrowRecord record = BorrowRecord.builder()
                .userId(userId)
                .bookCopy(copy)
                .borrowedAt(now)
                .dueDate(now.plusDays(borrowDurationDays))
                .build();

        return borrowRecordRepository.save(record);
    }

    // ── USER: Return ──────────────────────────────────────────────────────────

    @Transactional
    public BorrowRecord returnBook(UUID borrowRecordId) {
        BorrowRecord record = borrowRecordRepository.findById(borrowRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Borrow record not found"));

        if (record.getReturnedAt() != null) {
            throw new IllegalStateException("Book already returned");
        }

        record.setReturnedAt(LocalDateTime.now());
        record.getBookCopy().setStatus(CopyStatus.AVAILABLE);
        bookCopyRepository.save(record.getBookCopy());
        return borrowRecordRepository.save(record);
    }

    // ── ADMIN: Availability info ──────────────────────────────────────────────

    public AvailabilityInfo getAvailabilityInfo(UUID bookId) {
        int availableCount = bookCopyRepository.countByBook_IdAndStatus(bookId, CopyStatus.AVAILABLE);
        LocalDateTime nextReturn = getNextReturnDate(bookId);

        return AvailabilityInfo.builder()
                .bookId(bookId)
                .availableCopies(availableCount)
                .nextReturnDate(nextReturn)
                .daysUntilAvailable(nextReturn != null
                        ? (int) java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), nextReturn)
                        : null)
                .build();
    }

    private LocalDateTime getNextReturnDate(UUID bookId) {
        List<BorrowRecord> active = borrowRecordRepository.findActiveBorrowsByBookId(bookId);
        return active.stream()
                .map(BorrowRecord::getDueDate)
                .min(LocalDateTime::compareTo)
                .orElse(null);
    }

    // ── ADMIN: Raise Purchase Order → ASYNC Kafka event ───────────────────────

    @Transactional
    public PurchaseOrder raisePurchaseOrder(UUID bookId, UUID vendorId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));

        PurchaseOrder order = PurchaseOrder.builder()
                .book(book)
                .vendorId(vendorId)
                .quantity(quantity)
                .status(OrderStatus.PENDING)
                .build();

        order = purchaseOrderRepository.save(order);

        // ── Publish async event — returns immediately ─────────────────────────
        PurchaseOrderEvent event = PurchaseOrderEvent.builder()
                .orderId(order.getId())
                .bookId(book.getId())
                .bookTitle(book.getTitle())
                .bookIsbn(book.getIsbn())
                .vendorId(vendorId)
                .quantity(quantity)
                .createdAt(order.getCreatedAt())
                .build();

        kafkaTemplate.send(purchaseOrderTopic, order.getId().toString(), event);
        log.info("Purchase order event published [orderId={}, bookId={}, vendorId={}]",
                order.getId(), bookId, vendorId);

        return order;   // returns immediately; vendor handles async
    }

    // ── VENDOR callback: update order + add new copies ────────────────────────

    @Transactional
    public void confirmDelivery(UUID orderId, int copiesReceived) {
        PurchaseOrder order = purchaseOrderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        order.setStatus(OrderStatus.DELIVERED);
        purchaseOrderRepository.save(order);

        for (int i = 0; i < copiesReceived; i++) {
            BookCopy copy = BookCopy.builder()
                    .book(order.getBook())
                    .status(CopyStatus.AVAILABLE)
                    .build();
            bookCopyRepository.save(copy);
        }
        log.info("Delivery confirmed [orderId={}, copiesAdded={}]", orderId, copiesReceived);
    }
}
