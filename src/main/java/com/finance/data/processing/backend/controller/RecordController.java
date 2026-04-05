package com.finance.data.processing.backend.controller;


import com.finance.data.processing.backend.Entity.User;
import com.finance.data.processing.backend.dto.request.RecordCreateRequest;
import com.finance.data.processing.backend.dto.request.RecordUpdateRequest;
import com.finance.data.processing.backend.dto.response.RecordResponse;
import com.finance.data.processing.backend.service.UserService;
import com.finance.data.processing.backend.enums.RecordType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/records")
@RequiredArgsConstructor
public class RecordController {

    private final com.finance.data.processing.backend.service.RecordService service;
    private final UserService userService;


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<RecordResponse> create(
            @Valid @RequestBody RecordCreateRequest request,
            Authentication authentication
    ) {
        String email = authentication.getName();
        User user = userService.getByEmail(email);

        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request, user));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    @GetMapping
    public ResponseEntity<List<RecordResponse>> getAll(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(service.getAll(type, category, startDate, endDate));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public ResponseEntity<RecordResponse> update(
            @PathVariable Long id,
            @RequestBody RecordUpdateRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}