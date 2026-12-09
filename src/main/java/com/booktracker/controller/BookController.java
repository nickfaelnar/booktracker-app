package com.booktracker.controller;

import com.booktracker.service.BookService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String genre,
                       @RequestParam(defaultValue = "false") boolean archived,
                       Model model) {
        model.addAttribute("books", bookService.searchBooks(q, genre, archived));
        model.addAttribute("query", q == null ? "" : q);
        model.addAttribute("genre", genre == null ? "" : genre);
        model.addAttribute("showArchived", archived);
        model.addAttribute("settings", bookService.getSettings());
        return "index";
    }

    @PostMapping("/books")
    public String addBook(@RequestParam String title,
                          @RequestParam String author,
                          @RequestParam String isbn,
                          @RequestParam(defaultValue = "General") String genre) {
        bookService.addBook(title, author, isbn, genre);
        return "redirect:/";
    }

    @PostMapping("/books/{id}/archive")
    public String archiveBook(@PathVariable Long id) {
        bookService.archiveBook(id);
        return "redirect:/";
    }

    @PostMapping("/books/{id}/lend")
    public String lendBook(@PathVariable Long id, @RequestParam String borrowerName) {
        bookService.lendBook(id, borrowerName);
        return "redirect:/";
    }

    @PostMapping("/books/{id}/return")
    public String returnBook(@PathVariable Long id) {
        bookService.returnBook(id);
        return "redirect:/";
    }

    @PostMapping("/books/{id}/rate")
    public String rateBook(@PathVariable Long id, @RequestParam int rating) {
        bookService.updateRating(id, rating);
        return "redirect:/";
    }

    @GetMapping("/books/export")
    public ResponseEntity<String> exportBooks() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=library.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bookService.exportCsv());
    }

    @GetMapping("/settings")
    public String settingsPage(Model model) {
        model.addAttribute("settings", bookService.getSettings());
        return "settings";
    }

    @PostMapping("/settings")
    public String updateSettings(@RequestParam String libraryName,
                                 @RequestParam int defaultLoanDays,
                                 @RequestParam(defaultValue = "false") boolean darkMode,
                                 @RequestParam(defaultValue = "false") boolean compactView) {
        bookService.getSettings().setLibraryName(libraryName);
        bookService.getSettings().setDefaultLoanDays(defaultLoanDays);
        bookService.getSettings().setDarkMode(darkMode);
        bookService.getSettings().setCompactView(compactView);
        return "redirect:/settings";
    }
}
