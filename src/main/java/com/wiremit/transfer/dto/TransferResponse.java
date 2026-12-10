package com.wiremit.transfer.dto;

import com.wiremit.transfer.model.Transfer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        Integer id,
        Integer customerId,
        Integer recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        String status,
        LocalDateTime createdAt) {
    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.id(),
                transfer.customerId(),
                transfer.recipientId(),
                transfer.amount(),
                transfer.fee(),
                transfer.total(),
                transfer.status(),
                transfer.createdAt());
    }
}