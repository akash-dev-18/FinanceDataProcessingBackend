package com.finance.data.processing.backend.dto.response;



import com.finance.data.processing.backend.enums.RecordType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class RecordResponse {

    private UUID id;
    private Double amount;
    private RecordType type;
    private String category;
    private LocalDate date;
    private String notes;
}
