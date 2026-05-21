package com.library.book.repository;

import com.library.book.model.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, UUID> {

    // Active borrows for a specific book (not yet returned)
    @Query("""
        SELECT br FROM BorrowRecord br
        JOIN br.bookCopy bc
        WHERE bc.book.id = :bookId
          AND br.returnedAt IS NULL
        ORDER BY br.dueDate ASC
    """)
    List<BorrowRecord> findActiveBorrowsByBookId(UUID bookId);

    // Active borrows for a user
    List<BorrowRecord> findByUserIdAndReturnedAtIsNull(String userId);
}
