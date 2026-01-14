This is my project structure.

BankingApp
├── .mvn/
│   └── wrapper/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── banking/
│   │   │           └── BankingApp/
│   │   │               ├── aspect/
│   │   │               │   └── AuditAspect.java
│   │   │               │
│   │   │               ├── config/
│   │   │               │   ├── ApplicationConfig.java
│   │   │               │   ├── EmailConfig.java
│   │   │               │   ├── JwtAuthenticationFilter.java
│   │   │               │   └── SecurityConfig.java
│   │   │               │
│   │   │               ├── controller/
│   │   │               │   ├── AccountController.java
│   │   │               │   ├── AuditController.java
│   │   │               │   ├── AuthController.java
│   │   │               │   └── TransactionController.java
│   │   │               │
│   │   │               ├── dto/
│   │   │               │   ├── AccountDTO.java
│   │   │               │   ├── CreateAccountRequest.java
│   │   │               │   ├── DepositRequest.java
│   │   │               │   ├── WithdrawRequest.java
│   │   │               │   ├── TransferRequest.java
│   │   │               │   ├── LoginRequest.java
│   │   │               │   ├── RegisterRequest.java
│   │   │               │   └── VerifyRequest.java
│   │   │               │
│   │   │               ├── exception/
│   │   │               │   └── GlobalExceptionHandler.java
│   │   │               │
│   │   │               ├── model/
│   │   │               │   ├── Account.java
│   │   │               │   ├── Transaction.java
│   │   │               │   ├── AuditLog.java
│   │   │               │   ├── User.java
│   │   │               │   └── Role.java
│   │   │               │
│   │   │               ├── repository/
│   │   │               │   ├── AccountRepository.java
│   │   │               │   ├── TransactionRepository.java
│   │   │               │   ├── AuditRepository.java
│   │   │               │   ├── UserRepository.java
│   │   │               │   └── RoleRepository.java
│   │   │               │
│   │   │               ├── response/
│   │   │               │   ├── AccountCreateResponse.java
│   │   │               │   ├── DepositWithdrawResponse.java
│   │   │               │   ├── TransactionResponse.java
│   │   │               │   ├── LoginResponse.java
│   │   │               │   └── RegisterResponse.java
│   │   │               │
│   │   │               ├── service/
│   │   │               │   ├── AccountService.java
│   │   │               │   ├── TransactionService.java
│   │   │               │   ├── AuthService.java
│   │   │               │   ├── EmailService.java
│   │   │               │   ├── JwtService.java
│   │   │               │   └── AuditService.java
│   │   │               │
│   │   │               └── BankingAppApplication.java
│   │   │
│   │   └── resources/
│   │       ├── templates/
│   │       ├── static/
│   │       │   └── email/
│   │       │       └── anya.png
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── HELP.md
├── LICENSE
├── README.md
└── pom.xml


	# 🏦 Banking Application – Spring Boot Backend

A **secure and scalable Banking Application backend** built using **Spring Boot**, featuring JWT authentication, role-based access control, auditing, transaction management, and email notifications.

---

##  Features

-  User Registration & Login (JWT Authentication)
-  Role-Based Authorization (ADMIN / USER)
-  Account Creation & Management
-  Deposit, Withdraw & Fund Transfer
-  Transaction History
-  Audit Logging using Spring AOP
-  Email Notifications (SMTP)
-  Global Exception Handling
-  MySQL Database Integration

---

## Tech Stack

| Layer |
|------|-----------|
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT |
| Database | MySQL |
| ORM | Spring Data JPA (Hibernate) |
| Email | JavaMailSender (SMTP) |
| Build Tool | Maven |
| Architecture | REST API |

---


## EMAIL SMTP
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

⭐ If you find this project useful, don’t forget to star the repository!


