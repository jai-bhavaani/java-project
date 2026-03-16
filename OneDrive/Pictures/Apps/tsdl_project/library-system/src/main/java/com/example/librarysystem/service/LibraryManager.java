package com.example.librarysystem.service;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.BorrowTransaction;
import com.example.librarysystem.entity.Student;
import com.example.librarysystem.repository.BookRepository;
import com.example.librarysystem.repository.BorrowTransactionRepository;
import com.example.librarysystem.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class LibraryManager {

    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;
    private final BorrowTransactionRepository transactionRepository;

    public LibraryManager(BookRepository bookRepository, StudentRepository studentRepository, BorrowTransactionRepository transactionRepository) {
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> searchBooks(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    public List<Book> getSearchSuggestions(String query) {
        if (query == null || query.length() < 2) {
            return Collections.emptyList();
        }
        
        List<Book> matches = searchBooks(query);
        
        // If we have direct matches, show them. 
        // If matches are few, add recommendations based on the first match.
        if (matches.size() > 0 && matches.size() < 5) {
            List<Book> recommendations = getRecommendedBooks(matches.get(0));
            return Stream.concat(matches.stream(), recommendations.stream())
                         .distinct()
                         .limit(8)
                         .collect(Collectors.toList());
        }
        
        return matches.stream().limit(8).collect(Collectors.toList());
    }

    public List<Book> getRecommendedBooks(Book book) {
        // Simple recommendation: same author or keyword in title
        String firstWord = book.getTitle().split(" ")[0];
        List<Book> sameAuthor = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase("", book.getAuthor());
        List<Book> similarTitle = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(firstWord, "");
        
        return Stream.concat(sameAuthor.stream(), similarTitle.stream())
                     .filter(b -> !b.getId().equals(book.getId()))
                     .distinct()
                     .limit(5)
                     .collect(Collectors.toList());
    }

    public List<Book> getSimilarBooksByQuery(String query) {
        if (query == null || query.length() < 2) return Collections.emptyList();
        
        // Find books that might be related but not direct title/author matches
        // e.g. sharing keywords with books that ARE matches
        List<Book> matches = searchBooks(query);
        if (matches.isEmpty()) {
            // Fallback: search for first word
            String firstWord = query.split(" ")[0];
            return searchBooks(firstWord).stream().limit(5).collect(Collectors.toList());
        }
        
        return matches.stream()
                .flatMap(book -> getRecommendedBooks(book).stream())
                .distinct()
                .filter(b -> !matches.contains(b)) // Only unique recommendations
                .limit(5)
                .collect(Collectors.toList());
    }

    @Transactional
    public Book addBook(String title, String author, String isbn, int totalCopies) {
        Book book = new Book(title, author, isbn, totalCopies);
        return bookRepository.save(book);
    }

    @Transactional
    public BorrowTransaction borrowBook(Long studentId, Long bookId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
                
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        if (!book.canBeBorrowed()) {
            throw new IllegalStateException("Book is currently unavailable");
        }

        book.decreaseAvailableCopies();
        bookRepository.save(book);

        BorrowTransaction transaction = new BorrowTransaction(
                book,
                student,
                LocalDate.now(),
                LocalDate.now().plusDays(14) // 14 days borrow period
        );

        return transactionRepository.save(transaction);
    }

    @Transactional
    public void returnBook(Long transactionId) {
        BorrowTransaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        if (transaction.getReturnDate() != null) {
            throw new IllegalStateException("Book already returned");
        }

        transaction.markAsReturned(LocalDate.now());

        Book book = transaction.getBook();
        book.increaseAvailableCopies();

        bookRepository.save(book);
        transactionRepository.save(transaction);
    }

    public long getTotalBooksCount() {
        return bookRepository.findAll().stream()
                .mapToLong(Book::getTotalCopies)
                .sum();
    }

    public long getActiveBorrowsCount() {
        return transactionRepository.findAll().stream()
                .filter(t -> t.getReturnDate() == null)
                .count();
    }

    public long getOverdueBooksCount() {
        LocalDate now = LocalDate.now();
        return transactionRepository.findAll().stream()
                .filter(t -> t.getReturnDate() == null && t.isOverdue(now))
                .count();
    }

    public List<BorrowTransaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<BorrowTransaction> searchTransactions(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllTransactions();
        }
        String q = query.toLowerCase();
        return transactionRepository.findAll().stream()
                .filter(t -> t.getStudent().getName().toLowerCase().contains(q) ||
                             t.getStudent().getStudentId().toLowerCase().contains(q) ||
                             t.getBook().getTitle().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }
}
