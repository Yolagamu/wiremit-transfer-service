package com.wiremit.transfer.dto;

import java.math.BigDecimal;

public record TransferRequest(
        Integer customerId,
        Integer recipientId,
        BigDecimal amount) {
}
