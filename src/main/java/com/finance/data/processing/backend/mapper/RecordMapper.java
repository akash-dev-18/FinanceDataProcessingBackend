package com.finance.data.processing.backend.mapper;


import com.finance.data.processing.backend.Entity.FinancialRecord;
import com.finance.data.processing.backend.Entity.User;
import com.finance.data.processing.backend.dto.request.RecordCreateRequest;
import com.finance.data.processing.backend.dto.request.RecordUpdateRequest;
import com.finance.data.processing.backend.dto.response.RecordResponse;

public class RecordMapper {


    public static FinancialRecord toEntity(RecordCreateRequest req, User user) {
        return FinancialRecord.builder()
                .amount(req.getAmount())
                .type(req.getType())
                .category(req.getCategory())
                .date(req.getDate())
                .notes(req.getNotes())
                .user(user)
                .build();
    }


    public static void updateEntity(FinancialRecord record, RecordUpdateRequest req) {

        if (req.getAmount() != null) {
            record.setAmount(req.getAmount());
        }
        if (req.getType() != null) {
            record.setType(req.getType());
        }
        if (req.getCategory() != null) {
            record.setCategory(req.getCategory());
        }
        if (req.getDate() != null) {
            record.setDate(req.getDate());
        }
        if (req.getNotes() != null) {
            record.setNotes(req.getNotes());
        }
    }


    public static RecordResponse toResponse(FinancialRecord record) {
        return RecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType())
                .category(record.getCategory())
                .date(record.getDate())
                .notes(record.getNotes())
                .build();
    }
}