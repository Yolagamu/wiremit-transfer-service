package com.wiremit.transfer.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transfer(
        Integer id,
        Integer customerId,
        Integer recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        String status,
        LocalDateTime createdAt) {
}