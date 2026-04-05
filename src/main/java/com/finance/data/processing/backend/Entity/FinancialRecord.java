package com.finance.data.processing.backend.Entity;


import com.finance.data.processing.backend.enums.RecordType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "financial_records",indexes = {
        @Index(name = "idx_record_type",columnList = "type"),
        @Index(name = "idx_record_category",columnList = "category"),
        @Index(name = "idx_record_date",columnList = "date")
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class FinancialRecord extends BaseEntity {

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecordType type;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private LocalDate date;

    private String notes;

    @Column(nullable = false)
    @Builder.Default
    private boolean isDeleted = false;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


}
