package com.fraud.controller;

import com.fraud.model.TransactionDto;
import com.fraud.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<?> receiveTransaction(@RequestBody TransactionDto dto) {
        String id = transactionService.publish(dto);
        var body = java.util.Map.of("status", "ACCEPTED", "transactionId", id);
        return ResponseEntity.accepted().body(body);
    }
}
