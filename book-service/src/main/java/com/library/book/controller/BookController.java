package com.library.book.controller;

import com.library.book.model.Book;
import com.library.book.model.Genre;
import com.library.book.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * USER-facing endpoints
 * GET /api/books?q=gatsby&genre=FICTION
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<List<Book>> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Genre genre) {
        return ResponseEntity.ok(bookService.searchBooks(q, genre));
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<?> availability(@PathVariable java.util.UUID id) {
        return ResponseEntity.ok(bookService.getAvailabilityInfo(id));
    }
}
