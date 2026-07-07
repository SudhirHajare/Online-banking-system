package com.example.banking.service;

import com.example.banking.dto.CreateAccountRequest;
import com.example.banking.dto.TransferRequest;
import com.example.banking.exception.AccountNotFoundException;
import com.example.banking.exception.InsufficientBalanceException;
import com.example.banking.model.Account;
import com.example.banking.model.Transaction;
import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Random random = new Random();

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    // ---------- Account Management ----------

    public synchronized Account createAccount(CreateAccountRequest request) {
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .accountHolderName(request.getAccountHolderName())
                .email(request.getEmail())
                .accountType(request.getAccountType().toUpperCase())
                .balance(request.getInitialDeposit() != null
                        ? BigDecimal.valueOf(request.getInitialDeposit())
                        : BigDecimal.ZERO)
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Account saved = accountRepository.save(account);

        if (saved.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            recordTransaction(saved.getAccountNumber(), null, "DEPOSIT",
                    saved.getBalance(), saved.getBalance(), "Initial deposit on account opening");
        }

        return saved;
    }

    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found with account number: " + accountNumber));
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account closeAccount(String accountNumber) {
        Account account = getAccountByNumber(accountNumber);
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Cannot close account with a non-zero balance. Please withdraw remaining funds first.");
        }
        account.setStatus("CLOSED");
        account.setUpdatedAt(LocalDateTime.now());
        return accountRepository.save(account);
    }

    public BigDecimal getBalance(String accountNumber) {
        return getAccountByNumber(accountNumber).getBalance();
    }

    // ---------- Core Banking Operations ----------

    public synchronized Account deposit(String accountNumber, BigDecimal amount, String description) {
        validateAmount(amount);
        Account account = getAccountByNumber(accountNumber);
        ensureActive(account);

        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        account.setUpdatedAt(LocalDateTime.now());
        Account saved = accountRepository.save(account);

        recordTransaction(accountNumber, null, "DEPOSIT", amount, newBalance,
                description != null ? description : "Cash deposit");

        return saved;
    }

    public synchronized Account withdraw(String accountNumber, BigDecimal amount, String description) {
        validateAmount(amount);
        Account account = getAccountByNumber(accountNumber);
        ensureActive(account);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance in account " + accountNumber + ". Available balance: " + account.getBalance());
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        account.setUpdatedAt(LocalDateTime.now());
        Account saved = accountRepository.save(account);

        recordTransaction(accountNumber, null, "WITHDRAW", amount, newBalance,
                description != null ? description : "Cash withdrawal");

        return saved;
    }

    public synchronized void transfer(TransferRequest request) {
        BigDecimal amount = BigDecimal.valueOf(request.getAmount());
        validateAmount(amount);

        if (request.getFromAccountNumber().equals(request.getToAccountNumber())) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }

        Account fromAccount = getAccountByNumber(request.getFromAccountNumber());
        Account toAccount = getAccountByNumber(request.getToAccountNumber());

        ensureActive(fromAccount);
        ensureActive(toAccount);

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance in account " + fromAccount.getAccountNumber()
                            + ". Available balance: " + fromAccount.getBalance());
        }

        BigDecimal fromNewBalance = fromAccount.getBalance().subtract(amount);
        BigDecimal toNewBalance = toAccount.getBalance().add(amount);

        fromAccount.setBalance(fromNewBalance);
        fromAccount.setUpdatedAt(LocalDateTime.now());

        toAccount.setBalance(toNewBalance);
        toAccount.setUpdatedAt(LocalDateTime.now());

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        String description = request.getDescription() != null
                ? request.getDescription()
                : "Fund transfer";

        recordTransaction(fromAccount.getAccountNumber(), toAccount.getAccountNumber(),
                "TRANSFER_DEBIT", amount, fromNewBalance, description);

        recordTransaction(toAccount.getAccountNumber(), fromAccount.getAccountNumber(),
                "TRANSFER_CREDIT", amount, toNewBalance, description);
    }

    // ---------- Transaction History ----------

    public List<Transaction> getTransactionHistory(String accountNumber) {
        // Ensures account exists, throws 404 otherwise
        getAccountByNumber(accountNumber);
        return transactionRepository.findByAccountNumberOrderByTimestampDesc(accountNumber);
    }

    // ---------- Helpers ----------

    private void recordTransaction(String accountNumber, String relatedAccountNumber, String type,
                                    BigDecimal amount, BigDecimal balanceAfter, String description) {
        Transaction transaction = Transaction.builder()
                .accountNumber(accountNumber)
                .relatedAccountNumber(relatedAccountNumber)
                .type(type)
                .amount(amount)
                .balanceAfterTransaction(balanceAfter)
                .description(description)
                .timestamp(LocalDateTime.now())
                .build();
        transactionRepository.save(transaction);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private void ensureActive(Account account) {
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new IllegalArgumentException("Account " + account.getAccountNumber() + " is not active");
        }
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            // 10-digit account number prefixed with "AC"
            long number = 1_000_000_000L + (long) (random.nextDouble() * 8_999_999_999L);
            accountNumber = "AC" + number;
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
