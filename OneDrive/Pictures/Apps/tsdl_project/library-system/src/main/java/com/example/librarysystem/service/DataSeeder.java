package com.example.librarysystem.service;

import com.example.librarysystem.entity.Book;
import com.example.librarysystem.entity.Student;
import com.example.librarysystem.entity.Admin;
import com.example.librarysystem.repository.BookRepository;
import com.example.librarysystem.repository.StudentRepository;
import com.example.librarysystem.repository.AdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;

    public DataSeeder(BookRepository bookRepository, StudentRepository studentRepository, AdminRepository adminRepository) {
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedStudents();
        seedAdmins();
        seedBooks();
    }

    private void seedStudents() {
        if (studentRepository.count() == 0) {
            studentRepository.save(new Student("Alice Johnson", "alice@university.edu", "S1001", "Computer Science"));
            studentRepository.save(new Student("Bob Smith", "bob@university.edu", "S1002", "Mathematics"));
            studentRepository.save(new Student("Charlie Davis", "charlie@university.edu", "S1003", "Physics"));
            studentRepository.save(new Student("Diana Prince", "diana@university.edu", "S1004", "Literature"));
            System.out.println("Default students seeded.");
        }
    }

    private void seedAdmins() {
        if (adminRepository.count() == 0) {
            adminRepository.save(new Admin("System Admin", "admin@library.com", "Main Library"));
            System.out.println("Default admin seeded.");
        }
    }

    private void seedBooks() {
        if (bookRepository.count() == 0) {
            List<Book> books = new ArrayList<>();
            // Initial 7
            books.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", "9780743273565", 5));
            books.add(new Book("To Kill a Mockingbird", "Harper Lee", "9780061120084", 3));
            books.add(new Book("1984", "George Orwell", "9780451524935", 10));
            books.add(new Book("The Pragmatic Programmer", "Andrew Hunt", "9780201616224", 2));
            books.add(new Book("Clean Code", "Robert C. Martin", "9780132350884", 4));
            books.add(new Book("Dune", "Frank Herbert", "9780441172719", 6));
            books.add(new Book("The Hobbit", "J.R.R. Tolkien", "9780547928227", 8));

            // CSE Books
            books.add(new Book("Introduction to Algorithms", "Thomas H. Cormen", "9780262033848", 5));
            books.add(new Book("Database System Concepts", "Abraham Silberschatz", "9780073523323", 4));
            books.add(new Book("Operating System Concepts", "Abraham Silberschatz", "9781118063330", 3));
            books.add(new Book("Computer Networks", "Andrew S. Tanenbaum", "9780132126953", 5));
            books.add(new Book("Artificial Intelligence: A Modern Approach", "Stuart Russell", "9780136042594", 2));
            books.add(new Book("Compilers: Principles, Techniques, and Tools", "Alfred V. Aho", "9780321486813", 3));
            books.add(new Book("Computer Architecture: A Quantitative Approach", "John L. Hennessy", "9780123838728", 2));
            books.add(new Book("Data Structures and Algorithms in Java", "Robert Lafore", "9780672324536", 4));
            books.add(new Book("Design Patterns", "Erich Gamma", "9780201633610", 3));
            books.add(new Book("The C Programming Language", "Brian W. Kernighan", "9780131103627", 10));
            books.add(new Book("Cracking the Coding Interview", "Gayle Laakmann McDowell", "9780984782857", 15));
            books.add(new Book("Python Crash Course", "Eric Matthes", "9781593276034", 7));
            books.add(new Book("Java: The Complete Reference", "Herbert Schildt", "9781260440232", 8));
            books.add(new Book("Effective Java", "Joshua Bloch", "9780134685991", 5));
            books.add(new Book("Head First Design Patterns", "Eric Freeman", "9780596007126", 4));
            books.add(new Book("Discrete Mathematics and Its Applications", "Kenneth H. Rosen", "9781259676512", 10));
            books.add(new Book("The Art of Computer Programming", "Donald E. Knuth", "9780201896831", 2));
            books.add(new Book("Software Engineering", "Roger S. Pressman", "9780078022128", 10));
            books.add(new Book("Computer Organization and Design", "David A. Patterson", "9780128017333", 5));
            books.add(new Book("Digital Logic and Computer Design", "M. Morris Mano", "9788177584097", 8));
            books.add(new Book("Modern Operating Systems", "Andrew S. Tanenbaum", "9780133591620", 5));
            books.add(new Book("TCP/IP Illustrated", "W. Richard Stevens", "9780321336316", 4));
            books.add(new Book("JavaScript: The Good Parts", "Douglas Crockford", "9780596517748", 5));
            books.add(new Book("Eloquent JavaScript", "Marijn Haverbeke", "9781593279509", 6));
            books.add(new Book("Docker: Up and Running", "Karl Matthias", "9781492036730", 6));
            books.add(new Book("Kubernetes: Up and Running", "Brendan Burns", "9781492046530", 4));
            books.add(new Book("Deep Learning", "Ian Goodfellow", "9780262035613", 5));
            books.add(new Book("Hacking: The Art of Exploitation", "Jon Erickson", "9781593271442", 4));
            books.add(new Book("Cryptography and Network Security", "William Stallings", "9780134444284", 6));
            books.add(new Book("Storytelling with Data", "Cole Nussbaumer Knaflic", "9781119002253", 5));
            books.add(new Book("The Mythical Man-Month", "Frederick P. Brooks Jr.", "9780201835953", 5));
            books.add(new Book("Designing Data-Intensive Applications", "Martin Kleppmann", "9781449373320", 10));
            books.add(new Book("Building Microservices", "Sam Newman", "9781491950357", 6));
            books.add(new Book("Clean Architecture", "Robert C. Martin", "9780134494166", 8));
            books.add(new Book("Spring in Action", "Craig Walls", "9781617294945", 8));

            // Adding more to reach ~100
            for (int i = 1; i <= 60; i++) {
                books.add(new Book("CSE-Course-Book-" + i, "Author-" + i, "ISBN-" + (1000 + i), 3));
            }

            bookRepository.saveAll(books);
            System.out.println(books.size() + " books seeded.");
        }
    }
}
