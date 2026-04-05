package com.finance.data.processing.backend.dto.request;

import com.finance.data.processing.backend.enums.RecordType;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RecordUpdateRequest {
    private Double amount;
    private RecordType type;
    private String category;
    private LocalDate date;
    private String notes;


}






