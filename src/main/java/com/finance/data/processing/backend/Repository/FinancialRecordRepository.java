package com.finance.data.processing.backend.Repository;


import com.finance.data.processing.backend.Entity.FinancialRecord;
import com.finance.data.processing.backend.enums.RecordType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    List<FinancialRecord> findByIsDeletedFalse();

    List<FinancialRecord> findByTypeAndIsDeletedFalse(RecordType type);

    List<FinancialRecord> findByCategoryAndIsDeletedFalse(String category);

    List<FinancialRecord> findByDateBetweenAndIsDeletedFalse(LocalDate start, LocalDate end);

    List<FinancialRecord> findTop5ByIsDeletedFalseOrderByCreatedAtDesc();
}