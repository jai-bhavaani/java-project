package com.example.librarysystem.controller;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.service.LibraryManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
public class LibraryController {

    private final LibraryManager libraryManager;

    public LibraryController(LibraryManager libraryManager) {
        this.libraryManager = libraryManager;
    }

    @GetMapping("/")
    public String index(Model model, @RequestParam(required = false) String search) {
        if (search != null && !search.isEmpty()) {
            List<Book> matches = libraryManager.searchBooks(search);
            model.addAttribute("books", matches);
            model.addAttribute("recommendations", libraryManager.getSimilarBooksByQuery(search));
        } else {
            model.addAttribute("books", libraryManager.getAllBooks());
            model.addAttribute("recommendations", List.of());
        }
        addStatsToModel(model);
        return "index";
    }

    private void addStatsToModel(Model model) {
        model.addAttribute("totalBooks", libraryManager.getTotalBooksCount());
        model.addAttribute("activeBorrows", libraryManager.getActiveBorrowsCount());
        model.addAttribute("overdueCount", libraryManager.getOverdueBooksCount());
    }

    @PostMapping("/borrow")
    public String borrowBook(@RequestParam Long studentId, @RequestParam Long bookId, Model model) {
        try {
            libraryManager.borrowBook(studentId, bookId);
            return "redirect:/?success=borrowed";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("books", libraryManager.getAllBooks());
            return "index";
        }
    }

    @PostMapping("/return")
    public String returnBook(@RequestParam Long transactionId, Model model) {
        try {
            libraryManager.returnBook(transactionId);
            return "redirect:/?success=returned";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("books", libraryManager.getAllBooks());
            return "index";
        }
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model, @RequestParam(required = false) String studentSearch) {
        model.addAttribute("books", libraryManager.getAllBooks());
        if (studentSearch != null && !studentSearch.isEmpty()) {
            model.addAttribute("transactions", libraryManager.searchTransactions(studentSearch));
            model.addAttribute("studentSearch", studentSearch);
            model.addAttribute("activeTab", "students");
        } else {
            model.addAttribute("transactions", libraryManager.getAllTransactions());
            model.addAttribute("activeTab", "inventory");
        }
        addStatsToModel(model);
        model.addAttribute("nowDate", LocalDate.now());
        return "admin";
    }

    @PostMapping("/admin/books")
    public String addBook(@RequestParam String title, @RequestParam String author, @RequestParam String isbn, @RequestParam int totalCopies, Model model) {
        try {
            libraryManager.addBook(title, author, isbn, totalCopies);
            return "redirect:/admin?success=added";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("books", libraryManager.getAllBooks());
            return "admin";
        }
    }
    @GetMapping("/api/books/suggestions")
    @ResponseBody
    public List<Book> getSuggestions(@RequestParam String q) {
        return libraryManager.getSearchSuggestions(q);
    }
}
