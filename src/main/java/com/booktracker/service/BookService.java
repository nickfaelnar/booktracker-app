package com.booktracker.service;

import com.booktracker.model.Book;
import com.booktracker.model.LibrarySettings;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class BookService {
    private final List<Book> catalog = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final LibrarySettings settings = new LibrarySettings();

    public BookService() {
        seedInitialData();
    }

    private void seedInitialData() {
        addBook("The Pragmatic Programmer", "David Thomas & Andrew Hunt", "978-0135957059", "Technology");
        addBook("Clean Code", "Robert C. Martin", "978-0132350884", "Technology");
        addBook("Design Patterns", "Erich Gamma et al.", "978-0201633610", "Technology");
    }

    public List<Book> searchBooks(String query, String genre, boolean showArchived) {
        String normalized = normalizeQuery(query);
        return catalog.stream()
                .filter(b -> b.isArchived() == showArchived)
                .filter(b -> genre == null || genre.isBlank() || b.getGenre().equalsIgnoreCase(genre))
                .filter(b -> {
                    if (normalized.isEmpty()) return true;
                    if (normalized.startsWith("tag:")) {
                        String tag = normalized.substring(4).trim();
                        return b.getGenre().toLowerCase().contains(tag);
                    }
                    return b.getTitle().toLowerCase().contains(normalized)
                            || b.getAuthor().toLowerCase().contains(normalized);
                })
                .toList();
    }

    private String normalizeQuery(String query) {
        return query == null ? "" : query.trim().toLowerCase();
    }

    public Optional<Book> findById(Long id) {
        return catalog.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public Book addBook(String title, String author, String isbn, String genre) {
        Book book = new Book(idGenerator.getAndIncrement(), title, author, isbn);
        if (genre != null && !genre.isBlank()) book.setGenre(genre);
        catalog.add(book);
        return book;
    }

    public void updateRating(Long id, int rating) {
        findById(id).ifPresent(b -> b.setRating(rating));
    }

    public void archiveBook(Long id) {
        findById(id).ifPresent(book -> book.setArchived(true));
    }

    public void lendBook(Long id, String borrowerName) {
        findById(id).ifPresent(book -> {
            book.setCheckedOut(true);
            book.setBorrowerName(borrowerName);
            book.setDueDate(LocalDate.now().plusDays(settings.getDefaultLoanDays()));
        });
    }

    public void returnBook(Long id) {
        findById(id).ifPresent(book -> {
            book.setCheckedOut(false);
            book.setBorrowerName(null);
            book.setDueDate(null);
        });
    }

    public String exportCsv() {
        StringBuilder sb = new StringBuilder("ID,Title,Author,ISBN,Rating,Status,Borrower,DueDate\n");
        List<Book> limited = catalog.stream().limit(500).toList();
        for (Book b : limited) {
            sb.append(b.getId()).append(",")
              .append(escapeCsv(b.getTitle())).append(",")
              .append(escapeCsv(b.getAuthor())).append(",")
              .append(escapeCsv(b.getIsbn())).append(",").append(b.getRating()).append(",")
              .append(b.isCheckedOut() ? "Checked Out" : "Available").append(",")
              .append(escapeCsv(b.getBorrowerName())).append(",")
              .append(b.getDueDate() != null ? b.getDueDate() : "").append("\n");
        }
        return sb.toString();
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }

    public LibrarySettings getSettings() {
        return settings;
    }
}
