# Expense Sharing Application (Splitwise Clone)

A robust backend system for managing shared expenses, similar to Splitwise. Built with Spring Boot, this application supports multiple split strategies, balance tracking, and intelligent debt simplification algorithms.

## 🚀 Features

### Core Functionality
- **User Management**: Create and manage user profiles
- **Multiple Split Types**:
  - **EQUAL**: Split expenses equally among participants
  - **EXACT**: Specify exact amounts for each participant
  - **PERCENTAGE**: Split based on percentage distribution
- **Balance Tracking**: Real-time calculation of who owes whom
- **Debt Simplification**: Intelligent algorithm to minimize the number of transactions needed
- **Group Management**: Create and manage expense groups
- **Expense History**: Track all expenses with timestamps and settlement status

### Technical Highlights
- ✅ **Strategy Pattern** for extensible split calculations
- ✅ **RESTful API** design following industry standards
- ✅ **JPA/Hibernate** for database operations
- ✅ **Global Exception Handling** for robust error management
- ✅ **H2 In-Memory Database** for easy setup and testing
- ✅ **Clean Architecture** with proper separation of concerns

---

## 🛠️ Tech Stack

- **Framework**: Spring Boot 4.0.1
- **Language**: Java 23
- **Database**: H2 (in-memory)
- **ORM**: Hibernate/JPA
- **Build Tool**: Maven
- **Architecture**: Layered (Controller → Service → Repository)

---

## 📋 Prerequisites

- Java 23 or higher
- Maven 3.6+
- Git

---

## ⚙️ Installation & Setup

### 1. Clone the Repository
```bash
git clone <your-repository-url>
cd expense-sharing-app
```

### 2. Build the Project
```bash
./mvnw clean install
```

### 3. Run the Application
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Verify Installation
```bash
curl http://localhost:8080/api/users
```

You should receive an empty array `[]` if successful.

---

## 🏗️ System Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                             │
│                    (cURL, Postman, Frontend)                     │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTP/REST
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      CONTROLLER LAYER                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │    User      │  │   Expense    │  │   Balance    │          │
│  │  Controller  │  │  Controller  │  │  Controller  │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│           @RestController - REST API Endpoints                   │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                       SERVICE LAYER                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │    User      │  │   Expense    │  │   Balance    │          │
│  │   Service    │  │   Service    │  │   Service    │          │
│  └──────────────┘  └──────┬───────┘  └──────────────┘          │
│                            │                                      │
│                            ▼                                      │
│                   ┌────────────────┐                             │
│                   │  Split Factory │                             │
│                   └────────┬───────┘                             │
│                            │                                      │
│              ┌─────────────┼─────────────┐                       │
│              ▼             ▼             ▼                       │
│         ┌────────┐   ┌────────┐   ┌──────────┐                 │
│         │ EQUAL  │   │ EXACT  │   │PERCENTAGE│                 │
│         │Strategy│   │Strategy│   │ Strategy │                 │
│         └────────┘   └────────┘   └──────────┘                 │
│                    Strategy Pattern                              │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                    REPOSITORY LAYER                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │    User      │  │   Expense    │  │   Balance    │          │
│  │  Repository  │  │  Repository  │  │  Repository  │          │
│  └──────────────┘  └──────────────┘  └──────────────┘          │
│                JPA Repository Interfaces                         │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      PERSISTENCE LAYER                           │
│                    Hibernate ORM / JPA                           │
└────────────────────────────┬────────────────────────────────────┘
                             │
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                       DATABASE LAYER                             │
│                    H2 In-Memory Database                         │
│     Users | Expenses | Splits | Balances | Groups               │
└─────────────────────────────────────────────────────────────────┘
```

---

### Request Flow Example

```
User creates expense with EQUAL split
         │
         ▼
┌─────────────────────────────┐
│ POST /api/expenses          │
│ ExpenseController           │
└──────────┬──────────────────┘
           │
           ▼
┌─────────────────────────────┐
│ ExpenseService              │
│ - Validate input            │
│ - Get split strategy        │
└──────────┬──────────────────┘
           │
           ▼
┌─────────────────────────────┐
│ SplitStrategyFactory        │
│ - Returns EqualSplitStrategy│
└──────────┬──────────────────┘
           │
           ▼
┌─────────────────────────────┐
│ EqualSplitStrategy          │
│ - Calculate: amount ÷ n     │
└──────────┬──────────────────┘
           │
           ▼
┌─────────────────────────────┐
│ ExpenseRepository.save()    │
│ SplitRepository.saveAll()   │
└──────────┬──────────────────┘
           │
           ▼
┌─────────────────────────────┐
│ BalanceService              │
│ - Update balances           │
│ - Calculate net amounts     │
└──────────┬──────────────────┘
           │
           ▼
┌─────────────────────────────┐
│ Return expense with splits  │
│ JSON Response to client     │
└─────────────────────────────┘
```

---

### Database Entity Relationships

```
┌─────────────┐
│    USER     │
│─────────────│
│ userId (PK) │
│ name        │
│ email       │◄────────┐
│ phone       │         │
└──────┬──────┘         │
       │                │
       │                │ Many-to-Many
       │                │ (Group Members)
       │                │
       │         ┌──────┴──────┐
       │         │    GROUP    │
       │         │─────────────│
       │         │ groupId(PK) │
       │         │ name        │
       │         │ createdBy   │
       │         └─────────────┘
       │
       │ One-to-Many
       │ (Paid By)
       │
       ▼
┌─────────────┐
│  EXPENSE    │
│─────────────│
│expenseId(PK)│
│description  │
│amount       │
│paidBy (FK)  │──────────┐
│splitType    │          │
│groupId (FK) │          │
│createdAt    │          │
│isSettled    │          │
└──────┬──────┘          │
       │                 │
       │ One-to-Many     │
       │                 │
       ▼                 │
┌─────────────┐          │
│    SPLIT    │          │
│─────────────│          │
│ splitId(PK) │          │
│expenseId(FK)│          │ Many-to-One
│ userId (FK) │──────────┤ (User)
│ amount      │          │
└─────────────┘          │
                         │
       ┌─────────────────┘
       │
       ▼
┌─────────────┐
│   BALANCE   │
│─────────────│
│balanceId(PK)│
│fromUser(FK) │───┐
│toUser (FK)  │───┤ Many-to-One (User)
│amount       │   │
└─────────────┘   │
                  │
    ┌─────────────┘
    │
    ▼
 (Back to USER)
```

---

### Strategy Pattern Architecture

```
┌───────────────────────────────────────────┐
│           <<interface>>                    │
│         SplitStrategy                     │
│───────────────────────────────────────────│
│ + calculateSplits(expense, users): List   │
└───────────────┬───────────────────────────┘
                │
                │ implements
    ┌───────────┼───────────┬──────────────┐
    │           │           │              │
    ▼           ▼           ▼              ▼
┌─────────┐ ┌─────────┐ ┌──────────┐  ┌─────────┐
│  EQUAL  │ │  EXACT  │ │PERCENTAGE│  │ FUTURE  │
│Strategy │ │Strategy │ │ Strategy │  │Strategy │
├─────────┤ ├─────────┤ ├──────────┤  ├─────────┤
│calculate│ │calculate│ │calculate │  │calculate│
│amount/n │ │custom   │ │amount*%  │  │  TBD    │
└─────────┘ └─────────┘ └──────────┘  └─────────┘

        ▲
        │ uses
        │
┌───────────────────┐
│ SplitStrategyFactory│
│───────────────────│
│ + getStrategy()   │
└───────────────────┘
        ▲
        │ called by
        │
┌───────────────────┐
│  ExpenseService   │
└───────────────────┘
```

**Benefits:**
- ✅ Open-Closed Principle: Open for extension, closed for modification
- ✅ Single Responsibility: Each strategy handles one split type
- ✅ Easy Testing: Mock strategies independently
- ✅ Extensibility: Add new split types without changing existing code

---

### Debt Simplification Algorithm Flow

```
Start: Multiple user balances
        │
        ▼
┌────────────────────────────────┐
│ Calculate Net Balance for      │
│ each user:                     │
│ netBalance = totalOwed - totalOwes│
└────────────┬───────────────────┘
             │
             ▼
┌────────────────────────────────┐
│ Separate into two lists:       │
│ • Creditors (positive balance) │
│ • Debtors (negative balance)   │
└────────────┬───────────────────┘
             │
             ▼
┌────────────────────────────────┐
│ Sort both lists by absolute    │
│ amount (largest first)         │
└────────────┬───────────────────┘
             │
             ▼
┌────────────────────────────────┐
│ Use Two-Pointer Approach:      │
│ while (creditors && debtors):  │
│   largestCreditor ↔ largestDebtor│
└────────────┬───────────────────┘
             │
             ▼
┌────────────────────────────────┐
│ settleAmount = min(             │
│   creditor.amount,              │
│   |debtor.amount|               │
│ )                               │
└────────────┬───────────────────┘
             │
             ▼
┌────────────────────────────────┐
│ Create Transaction:             │
│ debtor pays creditor            │
│ (settleAmount)                  │
└────────────┬───────────────────┘
             │
             ▼
┌────────────────────────────────┐
│ Update balances:                │
│ creditor -= settleAmount        │
│ debtor += settleAmount          │
└────────────┬───────────────────┘
             │
             ▼
┌────────────────────────────────┐
│ Remove users with zero balance │
└────────────┬───────────────────┘
             │
             ▼
        Repeat until
      all balanced!
             │
             ▼
┌────────────────────────────────┐
│ Return: Minimum transactions   │
│ needed to settle all debts     │
└────────────────────────────────┘

Example:
Before: 
  Alice owes Bob: ₹1000
  Alice owes Charlie: ₹500
  Bob owes Charlie: ₹800

Net balances:
  Alice: -₹1500 (debtor)
  Bob: +₹200 (creditor)
  Charlie: +₹1300 (creditor)

After simplification (2 transactions):
  Alice pays Charlie: ₹1300
  Alice pays Bob: ₹200

Reduced from 3 to 2 transactions!
Time Complexity: O(n log n)
```

---

### Component Interaction Diagram

```
┌──────────────┐
│   Client     │
└──────┬───────┘
       │ HTTP Request
       ▼
┌──────────────────────────────────────────────┐
│         Spring Boot Application              │
│                                              │
│  ┌────────────────────────────────────┐    │
│  │     @RestController Layer          │    │
│  │  • Input validation                │    │
│  │  • Request mapping                 │    │
│  │  • Response formatting             │    │
│  └───────────────┬────────────────────┘    │
│                  │                          │
│  ┌───────────────▼────────────────────┐    │
│  │     @Service Layer                 │    │
│  │  • Business logic                  │    │
│  │  • Transaction management          │    │
│  │  • Strategy pattern implementation │    │
│  └───────────────┬────────────────────┘    │
│                  │                          │
│  ┌───────────────▼────────────────────┐    │
│  │   @Repository Layer (JPA)          │    │
│  │  • Data access abstraction         │    │
│  │  • Query generation                │    │
│  └───────────────┬────────────────────┘    │
│                  │                          │
│  ┌───────────────▼────────────────────┐    │
│  │    Hibernate ORM                   │    │
│  │  • Object-Relational Mapping       │    │
│  │  • SQL generation                  │    │
│  │  • Connection pooling (HikariCP)   │    │
│  └───────────────┬────────────────────┘    │
│                  │                          │
└──────────────────┼──────────────────────────┘
                   │ JDBC
                   ▼
           ┌────────────────┐
           │  H2 Database   │
           └────────────────┘
```

---

## 📚 API Documentation

### User Endpoints

#### Create User
```bash
POST /api/users
Content-Type: application/json

{
  "name": "Alice",
  "email": "alice@example.com",
  "phone": "1234567890"
}
```

**Response:**
```json
{
  "userId": "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
  "name": "Alice",
  "email": "alice@example.com",
  "phone": "1234567890"
}
```

#### Get All Users
```bash
GET /api/users
```

#### Get User by ID
```bash
GET /api/users/{userId}
```

---

### Expense Endpoints

#### Create Expense - EQUAL Split
```bash
POST /api/expenses
Content-Type: application/json

{
  "description": "Dinner at restaurant",
  "amount": 3000.0,
  "paidByUserId": "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
  "splitType": "EQUAL",
  "participantUserIds": [
    "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
    "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
    "b967296a-521e-4abd-968f-414c5765fd0d"
  ]
}
```

**Result**: ₹3000 ÷ 3 = ₹1000 per person

#### Create Expense - EXACT Split
```bash
POST /api/expenses
Content-Type: application/json

{
  "description": "Shopping",
  "amount": 1500.0,
  "paidByUserId": "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
  "splitType": "EXACT",
  "participantUserIds": [
    "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
    "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
    "b967296a-521e-4abd-968f-414c5765fd0d"
  ],
  "splitData": {
    "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a": 500.0,
    "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a": 700.0,
    "b967296a-521e-4abd-968f-414c5765fd0d": 300.0
  }
}
```

**Result**: Each person pays their specified amount

#### Create Expense - PERCENTAGE Split
```bash
POST /api/expenses
Content-Type: application/json

{
  "description": "Hotel booking",
  "amount": 6000.0,
  "paidByUserId": "b967296a-521e-4abd-968f-414c5765fd0d",
  "splitType": "PERCENTAGE",
  "participantUserIds": [
    "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
    "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
    "b967296a-521e-4abd-968f-414c5765fd0d"
  ],
  "splitData": {
    "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a": 40.0,
    "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a": 35.0,
    "b967296a-521e-4abd-968f-414c5765fd0d": 25.0
  }
}
```

**Result**: 
- Alice pays 40% of ₹6000 = ₹2400
- Bob pays 35% of ₹6000 = ₹2100
- Charlie pays 25% of ₹6000 = ₹1500

#### Get All Expenses
```bash
GET /api/expenses
```

#### Get Expense by ID
```bash
GET /api/expenses/{expenseId}
```

---

### Balance Endpoints

#### Get User Balance
```bash
GET /api/balances/user/{userId}
```

**Response:**
```json
{
  "userId": "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
  "userName": "Alice",
  "owes": [
    {
      "userId": "b967296a-521e-4abd-968f-414c5765fd0d",
      "userName": "Charlie",
      "amount": 400.0
    }
  ],
  "owedBy": [
    {
      "userId": "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
      "userName": "Bob",
      "amount": 1500.0
    }
  ],
  "totalOwes": 400.0,
  "totalOwedBy": 1500.0
}
```

#### Simplify All Debts
```bash
GET /api/balances/simplify
```

**Response:**
```json
[
  {
    "fromUserId": "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
    "fromUserName": "Bob",
    "toUserId": "b967296a-521e-4abd-968f-414c5765fd0d",
    "toUserName": "Charlie",
    "amount": 2200.0
  },
  {
    "fromUserId": "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
    "fromUserName": "Bob",
    "toUserId": "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
    "toUserName": "Alice",
    "amount": 1100.0
  }
]
```

---

### Group Endpoints

#### Create Group
```bash
POST /api/groups
Content-Type: application/json

{
  "name": "Trip to Goa",
  "memberUserIds": [
    "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a",
    "bb532ab4-351e-4b6b-a3b3-fe87aba1dd7a",
    "b967296a-521e-4abd-968f-414c5765fd0d"
  ],
  "createdBy": "bd334127-172b-4bd5-8ceb-aae6e5b9bd7a"
}
```

#### Get All Groups
```bash
GET /api/groups
```

#### Get Group by ID
```bash
GET /api/groups/{groupId}
```

---

## 🧪 Testing Guide

### Complete Test Flow

```bash
# 1. Create Users
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","phone":"1234567890"}'

curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Bob","email":"bob@example.com","phone":"9876543210"}'

curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Charlie","email":"charlie@example.com","phone":"5555555555"}'

# 2. Get All Users (copy the userIds for next steps)
curl -X GET http://localhost:8080/api/users

# 3. Create Expense with EQUAL Split
curl -X POST http://localhost:8080/api/expenses \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Dinner",
    "amount": 3000.0,
    "paidByUserId": "ALICE_USER_ID",
    "splitType": "EQUAL",
    "participantUserIds": ["ALICE_USER_ID", "BOB_USER_ID", "CHARLIE_USER_ID"]
  }'

# 4. Check Balance
curl -X GET http://localhost:8080/api/balances/user/ALICE_USER_ID

# 5. Simplify Debts
curl -X GET http://localhost:8080/api/balances/simplify
```

---

## 🏗️ Architecture & Design

### Project Structure
```
expense-sharing-app/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/splitwise/expense_sharing_app/
│   │   │       ├── controller/       # REST API endpoints
│   │   │       ├── service/          # Business logic
│   │   │       ├── repository/       # Database access
│   │   │       ├── model/            # Entity classes
│   │   │       ├── dto/              # Data Transfer Objects
│   │   │       ├── strategy/         # Split calculation strategies
│   │   │       └── exception/        # Exception handling
│   │   └── resources/
│   │       └── application.properties
│   └── test/
└── pom.xml
```

---

## 🧮 Debt Simplification Algorithm

The debt simplification feature uses a **greedy algorithm** to minimize the number of transactions:

### How It Works:
1. Calculate net balance for each user (total owed - total owes)
2. Separate users into creditors (positive balance) and debtors (negative balance)
3. Sort both lists by amount
4. Use two-pointer approach to match largest debtor with largest creditor
5. Create minimum transactions to settle all debts

### Example:
**Original Debts:**
- Alice → Bob: ₹1000
- Alice → Charlie: ₹500
- Bob → Charlie: ₹1200

**After Simplification:**
- Alice → Charlie: ₹1500 (single transaction)
- Bob → Charlie: ₹200 (reduced amount)

**Result**: 3 transactions reduced to 2!

### Time Complexity: O(n log n)
Where n is the number of users with non-zero balances.

---

## 🔒 Error Handling

The application includes comprehensive error handling:

- **404 Not Found**: User or expense doesn't exist
- **400 Bad Request**: Invalid input (e.g., percentages don't sum to 100)
- **409 Conflict**: Duplicate email
- **500 Internal Server Error**: Unexpected errors

**Example Error Response:**
```json
{
  "message": "User not found with ID: xyz",
  "timestamp": "2025-12-24T16:30:00.123456"
}
```

---

## 📊 Database Schema

### Users Table
- `user_id` (VARCHAR, PK)
- `name` (VARCHAR)
- `email` (VARCHAR, UNIQUE)
- `phone` (VARCHAR)

### Expenses Table
- `expense_id` (VARCHAR, PK)
- `description` (VARCHAR)
- `amount` (DOUBLE)
- `paid_by` (VARCHAR, FK → Users)
- `split_type` (ENUM)
- `group_id` (VARCHAR, FK → Groups)
- `created_at` (TIMESTAMP)
- `is_settled` (BOOLEAN)

### Splits Table
- `split_id` (VARCHAR, PK)
- `expense_id` (VARCHAR, FK → Expenses)
- `user_id` (VARCHAR, FK → Users)
- `amount` (DOUBLE)

### Balances Table
- `balance_id` (VARCHAR, PK)
- `from_user_id` (VARCHAR, FK → Users)
- `to_user_id` (VARCHAR, FK → Users)
- `amount` (DOUBLE)

### Groups Table
- `group_id` (VARCHAR, PK)
- `name` (VARCHAR)
- `created_by` (VARCHAR, FK → Users)

---

## 🎯 Key Design Decisions

### 1. Why Strategy Pattern?
- **Extensibility**: Adding new split types (e.g., ratio-based, shares-based) requires only creating a new strategy class
- **Testability**: Each strategy can be unit tested independently
- **Maintainability**: Split logic is isolated and doesn't pollute the service layer

### 2. Why H2 Database?
- **Easy Setup**: No external database installation required
- **Fast Testing**: In-memory operation for quick test cycles
- **Production Ready**: Can easily switch to PostgreSQL/MySQL by changing properties

### 3. Why UUID for IDs?
- **Distributed System Ready**: No ID collision across multiple instances
- **Security**: Non-sequential IDs prevent enumeration attacks
- **Scalability**: No need for centralized ID generation

### 4. Balance Reconciliation
- Automatic balance consolidation: If A owes B ₹100 and B owes A ₹60, system stores only "A owes B ₹40"
- Prevents inconsistent states and simplifies queries

---

## 🚀 Future Enhancements

- [ ] JWT Authentication & Authorization
- [ ] PostgreSQL/MySQL support for production
- [ ] Email notifications for new expenses
- [ ] Currency conversion support
- [ ] Expense categories and tags
- [ ] Recurring expenses
- [ ] Settlement confirmation workflow
- [ ] Export to PDF/CSV
- [ ] Mobile app integration (REST API ready)
- [ ] WebSocket for real-time updates

---

## 🐛 Known Issues

None at this time. All core features are fully functional.

---

## 📝 License

This project is created for educational purposes.

---

## 👤 Author

**Aditya**

- GitHub: [@your-username]
- Email: your.email@example.com

---

## 🙏 Acknowledgments

- Inspired by Splitwise
- Built as part of [Assignment/Course Name]
- Special thanks to [Instructor/Organization]

---

## 📞 Support

For questions or issues, please create an issue in the GitHub repository or contact the author.

---

**Happy Expense Sharing! 💰**
