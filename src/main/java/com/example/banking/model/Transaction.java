package com.example.banking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "transactions")
public class Transaction {

    @Id
    private String id;

    private String accountNumber;

    // For transfers, the counterpart account (destination for debit tx, source for credit tx)
    private String relatedAccountNumber;

    private String type; // DEPOSIT, WITHDRAW, TRANSFER_DEBIT, TRANSFER_CREDIT

    private BigDecimal amount;

    private BigDecimal balanceAfterTransaction;

    private String description;

    private LocalDateTime timestamp;
}
