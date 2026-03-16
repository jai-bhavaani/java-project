package com.example.librarysystem.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "borrow_transactions")
public class BorrowTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private LocalDate borrowDate;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnDate;

    protected BorrowTransaction() {}

    public BorrowTransaction(Book book, Student student, LocalDate borrowDate, LocalDate dueDate) {
        this.book = book;
        this.student = student;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public Student getStudent() { return student; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public void markAsReturned(LocalDate returnDate) {
        if (this.returnDate != null) {
            throw new IllegalStateException("Transaction already marked as returned.");
        }
        this.returnDate = returnDate;
    }
    
    public boolean isOverdue(LocalDate currentDate) {
        return this.returnDate == null && currentDate.isAfter(this.dueDate);
    }
}
