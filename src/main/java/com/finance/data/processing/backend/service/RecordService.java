package com.finance.data.processing.backend.service;


import com.finance.data.processing.backend.Repository.FinancialRecordRepository;
import com.finance.data.processing.backend.Entity.FinancialRecord;
import com.finance.data.processing.backend.Entity.User;
import com.finance.data.processing.backend.dto.request.RecordCreateRequest;
import com.finance.data.processing.backend.dto.request.RecordUpdateRequest;
import com.finance.data.processing.backend.dto.response.CategorySummaryResponse;
import com.finance.data.processing.backend.dto.response.RecordResponse;
import com.finance.data.processing.backend.dto.response.SummaryResponse;
import com.finance.data.processing.backend.enums.RecordType;
import com.finance.data.processing.backend.mapper.RecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final FinancialRecordRepository repo;

    public RecordResponse create(RecordCreateRequest req, User user) {
        FinancialRecord record = RecordMapper.toEntity(req, user);
        return RecordMapper.toResponse(repo.save(record));
    }

    public List<RecordResponse> getAll(RecordType type, String category, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        return repo.findByIsDeletedFalse()
                .stream()
                .filter(r -> type == null || r.getType() == type)
                .filter(r -> category == null || r.getCategory().equalsIgnoreCase(category))
                .filter(r -> startDate == null || !r.getDate().isBefore(startDate))
                .filter(r -> endDate == null || !r.getDate().isAfter(endDate))
                .map(RecordMapper::toResponse)
                .toList();
    }


    public RecordResponse update(Long id, RecordUpdateRequest req) {
        FinancialRecord record = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if (record.isDeleted()) {
            throw new RuntimeException("Record already deleted");
        }


        if (req.getAmount() != null) record.setAmount(req.getAmount());
        if (req.getType() != null) record.setType(req.getType());
        if (req.getCategory() != null) record.setCategory(req.getCategory());
        if (req.getDate() != null) record.setDate(req.getDate());
        if (req.getNotes() != null) record.setNotes(req.getNotes());

        return RecordMapper.toResponse(repo.save(record));
    }


    public void delete(Long id) {
        FinancialRecord record = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        record.setDeleted(true);
        repo.save(record);
    }



    public SummaryResponse getSummary() {
        List<FinancialRecord> records = repo.findByIsDeletedFalse();

        double income = 0;
        double expense = 0;

        for (FinancialRecord r : records) {
            if (r.getType() == RecordType.INCOME) {
                income += r.getAmount();
            } else {
                expense += r.getAmount();
            }
        }

        return SummaryResponse.builder()
                .totalIncome(income)
                .totalExpense(expense)
                .netBalance(income - expense)
                .build();
    }


    public List<CategorySummaryResponse> getCategorySummary() {
        List<FinancialRecord> records = repo.findByIsDeletedFalse();
        Map<String, Double> map = new HashMap<>();

        for (FinancialRecord r : records) {
            map.put(
                    r.getCategory(),
                    map.getOrDefault(r.getCategory(), 0.0) + r.getAmount()
            );
        }

        List<CategorySummaryResponse> result = new ArrayList<>();

        for (Map.Entry<String, Double> entry : map.entrySet()) {
            result.add(new CategorySummaryResponse(
                    entry.getKey(),
                    entry.getValue()
            ));
        }
        return result;
    }


    public List<RecordResponse> getRecent() {
        return repo.findTop5ByIsDeletedFalseOrderByCreatedAtDesc()
                .stream()
                .map(RecordMapper::toResponse)
                .toList();
    }


    public Map<Integer, Double> getMonthlyTrends() {
        List<FinancialRecord> records = repo.findByIsDeletedFalse();

        Map<Integer, Double> map = new HashMap<>();

        for (FinancialRecord r : records) {
            int month = r.getDate().getMonthValue();

            map.put(
                    month,
                    map.getOrDefault(month, 0.0) + r.getAmount()
            );
        }

        return map;
    }
}