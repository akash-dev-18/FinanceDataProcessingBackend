package com.finance.data.processing.backend.service;

import com.finance.data.processing.backend.Entity.FinancialRecord;
import com.finance.data.processing.backend.Entity.User;
import com.finance.data.processing.backend.Repository.FinancialRecordRepository;
import com.finance.data.processing.backend.dto.request.RecordCreateRequest;
import com.finance.data.processing.backend.dto.response.RecordResponse;
import com.finance.data.processing.backend.enums.RecordType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecordServiceTest {

    @Mock
    private FinancialRecordRepository repo;

    @InjectMocks
    private RecordService recordService;

    private User testUser;
    private FinancialRecord testRecord;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("test@test.com");

        testRecord = new FinancialRecord();
        testRecord.setId(UUID.randomUUID());
        testRecord.setAmount(100.0);
        testRecord.setType(RecordType.INCOME);
        testRecord.setCategory("Salary");
        testRecord.setDate(LocalDate.now());
        testRecord.setUser(testUser);
        testRecord.setDeleted(false);
    }

    @Test
    void createRecord_ShouldReturnSavedRecord() {
        // Arrange
        RecordCreateRequest request = new RecordCreateRequest();
        request.setAmount(100.0);
        request.setType(RecordType.INCOME);
        request.setCategory("Salary");
        request.setDate(LocalDate.now());
        request.setNotes("Test note");

        when(repo.save(any(FinancialRecord.class))).thenReturn(testRecord);

        // Act
        RecordResponse response = recordService.create(request, testUser);

        // Assert
        assertNotNull(response);
        assertEquals(100.0, response.getAmount());
        assertEquals(RecordType.INCOME, response.getType());
        assertEquals("Salary", response.getCategory());
        
        // Verify mapper logic and repo save
        ArgumentCaptor<FinancialRecord> captor = ArgumentCaptor.forClass(FinancialRecord.class);
        verify(repo, times(1)).save(captor.capture());
        
        FinancialRecord savedEntity = captor.getValue();
        assertEquals(100.0, savedEntity.getAmount());
        assertEquals(RecordType.INCOME, savedEntity.getType());
        assertEquals("Salary", savedEntity.getCategory());
        assertEquals("Test note", savedEntity.getNotes());
        assertEquals(testUser, savedEntity.getUser());
    }

    @Test
    void deleteRecord_ShouldSoftDelete() {
        // Arrange
        Long recordId = 1L;
        // Mock returning the record when findById is called
        FinancialRecord recordWithId = new FinancialRecord();
        recordWithId.setDeleted(false);
        when(repo.findById(recordId)).thenReturn(Optional.of(recordWithId));
        when(repo.save(any(FinancialRecord.class))).thenReturn(recordWithId);

        // Act
        recordService.delete(recordId);

        // Assert
        ArgumentCaptor<FinancialRecord> captor = ArgumentCaptor.forClass(FinancialRecord.class);
        verify(repo, times(1)).save(captor.capture());
        assertTrue(captor.getValue().isDeleted());
    }

    @Test
    void updateRecord_ShouldUpdateFields() {
        // Arrange
        Long recordId = 1L;
        FinancialRecord existingRecord = new FinancialRecord();
        existingRecord.setAmount(50.0);
        existingRecord.setCategory("Food");
        existingRecord.setDeleted(false);

        com.finance.data.processing.backend.dto.request.RecordUpdateRequest updateReq = new com.finance.data.processing.backend.dto.request.RecordUpdateRequest();
        updateReq.setAmount(200.0);
        updateReq.setType(RecordType.EXPENSE);
        updateReq.setCategory("Dining");
        updateReq.setDate(LocalDate.now());

        when(repo.findById(recordId)).thenReturn(Optional.of(existingRecord));
        when(repo.save(any(FinancialRecord.class))).thenReturn(existingRecord);

        // Act
        RecordResponse response = recordService.update(recordId, updateReq);

        // Assert
        assertNotNull(response);
        ArgumentCaptor<FinancialRecord> captor = ArgumentCaptor.forClass(FinancialRecord.class);
        verify(repo, times(1)).save(captor.capture());
        
        FinancialRecord updatedEntity = captor.getValue();
        assertEquals(200.0, updatedEntity.getAmount());
        assertEquals("Dining", updatedEntity.getCategory());
        assertEquals(RecordType.EXPENSE, updatedEntity.getType());
    }
}
