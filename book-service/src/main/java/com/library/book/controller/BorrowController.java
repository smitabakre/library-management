package com.library.book.controller;

import com.library.book.model.BorrowRecord;
import com.library.book.service.BookService;
import com.library.book.service.BorrowResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * USER-facing borrow / return endpoints
 * POST /api/borrows
 * PUT  /api/borrows/{id}/return
 */
@RestController
@RequestMapping("/api/borrows")
@RequiredArgsConstructor
public class BorrowController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<?> borrow(@RequestBody BorrowRequest req) {
        BorrowResult result = bookService.borrowBook(req.getUserId(), req.getBookId());

        if (result.getStatus() == BorrowResult.Status.SUCCESS) {
            return ResponseEntity.ok(result.getBorrowRecord());
        }

        // Not available — return info for admin/user display
        return ResponseEntity.status(409).body(
                java.util.Map.of(
                        "available", false,
                        "hasCopiesInSystem", result.isHasCopiesInSystem(),
                        "nextReturnDate", result.getNextReturnDate() != null
                                ? result.getNextReturnDate().toString() : "N/A",
                        "message", result.isHasCopiesInSystem()
                                ? "All copies are currently borrowed. Next available: "
                                  + result.getNextReturnDate()
                                : "Book not in inventory. Admin may raise a purchase order."
                )
        );
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BorrowRecord> returnBook(@PathVariable UUID id) {
        return ResponseEntity.ok(bookService.returnBook(id));
    }

    @Data
    static class BorrowRequest {
        @NotBlank private String userId;
        @NotNull  private UUID bookId;
    }
}
