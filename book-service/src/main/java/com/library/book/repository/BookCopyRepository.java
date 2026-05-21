package com.library.book.repository;

import com.library.book.model.BookCopy;
import com.library.book.model.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookCopyRepository extends JpaRepository<BookCopy, UUID> {

    Optional<BookCopy> findFirstByBook_IdAndStatus(UUID bookId, CopyStatus status);

    List<BookCopy> findByBook_IdAndStatus(UUID bookId, CopyStatus status);

    int countByBook_IdAndStatus(UUID bookId, CopyStatus status);
}
