package com.finance.data.processing.backend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SummaryResponse {
    private Double totalIncome;
    private Double totalExpense;
    private Double netBalance;
}
