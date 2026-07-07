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
@Document(collection = "accounts")
public class Account {

    @Id
    private String id;

    private String accountNumber;

    private String accountHolderName;

    private String email;

    private String accountType; // SAVINGS, CURRENT

    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Builder.Default
    private String status = "ACTIVE"; // ACTIVE, CLOSED

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
