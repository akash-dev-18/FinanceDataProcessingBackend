package com.finance.data.processing.backend.dto.request;



import com.finance.data.processing.backend.enums.RecordType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RecordCreateRequest {

    @NotNull(message = "Amount is required")
    @Positive
    private Double amount;

    @NotNull(message = "Type is required")
    private RecordType type;

    @NotBlank(message = "Category is required")
    private String category;

    @NotNull(message = "Date is required")
    private LocalDate date;

    private String notes;
}
