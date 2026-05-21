package com.library.book.repository;

import com.library.book.model.Book;
import com.library.book.model.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookRepository extends JpaRepository<Book, UUID> {

    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String title, String author);

    List<Book> findByGenre(Genre genre);

    List<Book> findByGenreAndTitleContainingIgnoreCase(Genre genre, String title);
}
