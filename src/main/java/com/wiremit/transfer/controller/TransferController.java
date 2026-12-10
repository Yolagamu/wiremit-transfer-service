package com.wiremit.transfer.controller;

import com.wiremit.transfer.dto.TransferRequest;
import com.wiremit.transfer.dto.TransferResponse;
import com.wiremit.transfer.model.Transfer;
import com.wiremit.transfer.service.TransferService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    // 1. Create a new transfer
    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> createTransfer(
            @RequestBody TransferRequest request) {

        Transfer transfer = transferService.createTransfer(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TransferResponse.from(transfer));
    }

    // 2. Get a transfer by ID
    @GetMapping("/transfers/{id}")
    public ResponseEntity<TransferResponse> getTransfer(
            @PathVariable Integer id) {

        Transfer transfer = transferService.getTransfer(id);

        return ResponseEntity.ok(TransferResponse.from(transfer));
    }

    // 3. Cancel a pending transfer
    @PatchMapping("/transfers/{id}/cancel")
    public ResponseEntity<TransferResponse> cancelTransfer(
            @PathVariable Integer id) {

        Transfer transfer = transferService.cancelTransfer(id);

        return ResponseEntity.ok(TransferResponse.from(transfer));
    }

    // 4. Get all transfers belonging to a customer
    @GetMapping("/customers/{id}/transfers")
    public ResponseEntity<List<TransferResponse>> getCustomerTransfers(
            @PathVariable Integer id,
            @RequestParam(required = false) String status) {

        List<TransferResponse> transfers = transferService.getCustomerTransfers(id, status)
                .stream()
                .map(TransferResponse::from)
                .toList();

        return ResponseEntity.ok(transfers);
    }
}