package com.example.librarysystem.repository;

import com.example.librarysystem.entity.BorrowTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowTransactionRepository extends JpaRepository<BorrowTransaction, Long> {
    List<BorrowTransaction> findByStudentIdAndReturnDateIsNull(Long studentId);
}
