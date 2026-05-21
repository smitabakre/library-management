package com.library.book.service;

import com.library.book.model.BorrowRecord;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Sealed result of a borrow attempt.
 * SUCCESS     → borrow record created, dueDate = now + 7 days
 * UNAVAILABLE → no copies free; carries nextReturnDate for Admin to relay to User
 */
@Getter
public class BorrowResult {

    public enum Status { SUCCESS, UNAVAILABLE }

    private final Status status;
    private final BorrowRecord borrowRecord;      // non-null on SUCCESS
    private final LocalDateTime nextReturnDate;   // non-null when hasCopiesInSystem=true
    private final boolean hasCopiesInSystem;

    private BorrowResult(Status status, BorrowRecord record,
                         LocalDateTime nextReturn, boolean hasCopies) {
        this.status = status;
        this.borrowRecord = record;
        this.nextReturnDate = nextReturn;
        this.hasCopiesInSystem = hasCopies;
    }

    public static BorrowResult success(BorrowRecord record) {
        return new BorrowResult(Status.SUCCESS, record, null, true);
    }

    public static BorrowResult unavailable(LocalDateTime nextReturn, boolean hasCopiesInSystem) {
        return new BorrowResult(Status.UNAVAILABLE, null, nextReturn, hasCopiesInSystem);
    }
}
