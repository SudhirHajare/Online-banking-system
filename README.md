# Banking System (Spring Boot + MongoDB)

A basic banking system REST API demonstrating core banking operations: creating accounts,
deposits, withdrawals, transfers, balance checks, and transaction history — built with
Spring Boot 3 and MongoDB.

## Tech Stack
- Java 17
- Spring Boot 3.3.2 (Web, Data MongoDB, Validation)
- MongoDB
- Maven
- Lombok

## Project Structure
```
banking-system/
├── pom.xml
└── src/main/
    ├── java/com/example/banking/
    │   ├── BankingSystemApplication.java
    │   ├── controller/AccountController.java
    │   ├── service/AccountService.java
    │   ├── repository/AccountRepository.java
    │   ├── repository/TransactionRepository.java
    │   ├── model/Account.java
    │   ├── model/Transaction.java
    │   ├── dto/CreateAccountRequest.java
    │   ├── dto/AmountRequest.java
    │   ├── dto/TransferRequest.java
    │   └── exception/ (custom exceptions + global handler)
    └── resources/application.properties
```

## Prerequisites
- Java 17+ installed
- Maven 3.6+ installed
- MongoDB running locally (default: `mongodb://localhost:27017`) or a MongoDB Atlas URI

## Setup & Run

1. Unzip the project and move into the folder:
   ```bash
   cd banking-system
   ```

2. Update MongoDB connection details if needed in
   `src/main/resources/application.properties`:
   ```properties
   spring.data.mongodb.uri=mongodb://localhost:27017/bankingdb
   ```
   For MongoDB Atlas, replace with your connection string, e.g.:
   ```properties
   spring.data.mongodb.uri=mongodb+srv://<user>:<password>@<cluster-url>/bankingdb
   ```

3. Build and run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
   The app starts on `http://localhost:8080`.

   No manual schema/collection setup is required — MongoDB creates the
   `accounts` and `transactions` collections automatically on first insert.

## API Endpoints

| Method | Endpoint                                | Description                          |
|--------|------------------------------------------|---------------------------------------|
| POST   | `/api/accounts`                          | Create a new account                  |
| GET    | `/api/accounts`                          | List all accounts                     |
| GET    | `/api/accounts/{accountNumber}`          | Get account details                   |
| GET    | `/api/accounts/{accountNumber}/balance`  | Get account balance                   |
| POST   | `/api/accounts/{accountNumber}/deposit`  | Deposit money                         |
| POST   | `/api/accounts/{accountNumber}/withdraw` | Withdraw money                        |
| POST   | `/api/accounts/transfer`                 | Transfer money between two accounts   |
| GET    | `/api/accounts/{accountNumber}/transactions` | Get transaction history           |
| PUT    | `/api/accounts/{accountNumber}/close`    | Close an account (balance must be 0)  |

### 1. Create Account
`POST /api/accounts`
```json
{
  "accountHolderName": "John Doe",
  "email": "john.doe@example.com",
  "accountType": "SAVINGS",
  "initialDeposit": 1000.0
}
```

### 2. Deposit
`POST /api/accounts/AC1234567890/deposit`
```json
{
  "amount": 500.0,
  "description": "Salary credit"
}
```

### 3. Withdraw
`POST /api/accounts/AC1234567890/withdraw`
```json
{
  "amount": 200.0,
  "description": "ATM withdrawal"
}
```

### 4. Transfer
`POST /api/accounts/transfer`
```json
{
  "fromAccountNumber": "AC1234567890",
  "toAccountNumber": "AC9876543210",
  "amount": 300.0,
  "description": "Rent payment"
}
```

### 5. Get Balance
`GET /api/accounts/AC1234567890/balance`

### 6. Transaction History
`GET /api/accounts/AC1234567890/transactions`

### 7. Close Account
`PUT /api/accounts/AC1234567890/close`
(Balance must be exactly 0 to close.)

## Notes
- Account numbers are auto-generated in the format `AC` + 10 digits.
- All monetary values use `BigDecimal` for accuracy.
- Basic validation is enforced using `jakarta.validation` (e.g., amount > 0, required fields).
- A global exception handler returns clean JSON error responses for common cases
  (account not found, insufficient balance, validation errors).
- This is a learning/demo project — it does not include authentication/authorization,
  which you'd want to add (e.g., Spring Security + JWT) before using it in production.

## Possible Enhancements
- Add JWT-based authentication and role-based access control
- Add pagination for transaction history and account listing
- Add interest calculation for savings accounts
- Add scheduled statements/reports generation
- Add unit and integration tests (JUnit + Testcontainers for MongoDB)
- Dockerize with a `docker-compose.yml` for app + MongoDB
