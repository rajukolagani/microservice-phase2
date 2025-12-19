
Banking System Simulator – Spring Boot + MongoDB (Microservices)

keyword: README root

Modules (independent Spring Boot projects):
- account-service          : Port 8081, MongoDB accounts_db
- transaction-service      : Port 8082, MongoDB transactions_db
- notification-service     : Port 8083
- eureka-server            : Port 8761
- api-gateway              : Port 8080

Prerequisites:
- Java 17
- Maven 3.x
- MongoDB running locally on mongodb://localhost:27017

How to run (local desktop):

1) Start MongoDB locally.

2) Start Eureka Server:
   cd eureka-server
   mvn clean package
   mvn spring-boot:run

3) Start Account Service:
   cd account-service
   mvn clean package
   mvn spring-boot:run

4) Start Transaction Service:
   cd transaction-service
   mvn clean package
   mvn spring-boot:run

5) Start Notification Service:
   cd notification-service
   mvn clean package
   mvn spring-boot:run

6) Start API Gateway:
   cd api-gateway
   mvn clean package
   mvn spring-boot:run

Access:
- Eureka Dashboard          : http://localhost:8761
- Account APIs (via gateway): http://localhost:8080/api/accounts
- Transaction APIs          : http://localhost:8080/api/transactions
- Notification APIs         : http://localhost:8080/api/notifications

Example flow (via Postman):

1) Create account:
   POST http://localhost:8080/api/accounts
   Body (JSON):
   {
     "holderName": "Raju",
     "initialBalance": 1000
   }

2) Deposit:
   POST http://localhost:8080/api/transactions/deposit
   Body:
   {
     "accountNumber": "<ACCOUNT_NUMBER>",
     "amount": 500
   }

3) Withdraw:
   POST http://localhost:8080/api/transactions/withdraw
   Body:
   {
     "accountNumber": "<ACCOUNT_NUMBER>",
     "amount": 200
   }

4) Transfer:
   POST http://localhost:8080/api/transactions/transfer
   Body:
   {
     "accountNumber": "<SOURCE_ACCOUNT>",
     "destinationAccount": "<DEST_ACCOUNT>",
     "amount": 100
   }

5) Get transactions by account:
   GET http://localhost:8080/api/transactions/account/<ACCOUNT_NUMBER>
