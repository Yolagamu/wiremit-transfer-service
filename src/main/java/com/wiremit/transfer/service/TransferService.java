package com.wiremit.transfer.service;

import com.wiremit.transfer.dto.TransferRequest;
import com.wiremit.transfer.model.Transfer;
import com.wiremit.transfer.repository.TransferRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final FeeCalculator feeCalculator;

    public TransferService(
            TransferRepository transferRepository,
            FeeCalculator feeCalculator) {

        this.transferRepository = transferRepository;
        this.feeCalculator = feeCalculator;
    }

    // Create a new transfer
    public Transfer createTransfer(TransferRequest request) {

        if (request == null ||
                request.customerId() == null ||
                request.recipientId() == null ||
                request.amount() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer ID, recipient ID and amount are required");
        }

        // Check whether customer exists
        if (!transferRepository.customerExists(request.customerId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer does not exist");
        }

        // Check whether recipient belongs to customer
        if (!transferRepository.recipientBelongsToCustomer(
                request.customerId(), request.recipientId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Recipient does not belong to this customer");
        }

        // Calculate fee
        BigDecimal fee;

        try {
            fee = feeCalculator.calculateFee(request.amount());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage());
        }

        // Calculate total
        BigDecimal total = request.amount().add(fee);

        // Save transfer
        return transferRepository.save(
                request.customerId(),
                request.recipientId(),
                request.amount(),
                fee,
                total);
    }

    // Find a transfer by ID
    public Transfer getTransfer(Integer id) {

        return transferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transfer not found"));
    }

    // Cancel a pending transfer
    public Transfer cancelTransfer(Integer id) {

        Transfer transfer = getTransfer(id);

        if (!"PENDING".equals(transfer.status())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending transfers can be cancelled");
        }

        transferRepository.updateStatus(id, "CANCELLED");

        return getTransfer(id);
    }

    // Get all transfers belonging to a customer
    public List<Transfer> getCustomerTransfers(
            Integer customerId, String status) {

        if (!transferRepository.customerExists(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found");
        }

        return transferRepository.findByCustomer(customerId, status);
    }
}