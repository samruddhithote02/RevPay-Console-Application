# RevPay - Oracle PL/SQL Migration Guide

## Table of Contents
1. [Overview](#overview)
2. [Project Capabilities](#project-capabilities)
3. [MySQL to Oracle Migration Changes](#mysql-to-oracle-migration-changes)
4. [Prerequisites](#prerequisites)
5. [Database Setup](#database-setup)
6. [Code Changes Required](#code-changes-required)
7. [Running the Application](#running-the-application)
8. [Testing](#testing)
9. [Troubleshooting](#troubleshooting)

---

## Overview

**RevPay** is a console-based financial application built with Java that provides secure digital payment and money management capabilities for both personal and business users. This guide covers the migration from MySQL to Oracle Database with PL/SQL stored procedures, functions, and triggers.

### Architecture
- **Language**: Java 8+
- **Database**: Oracle Database 11g+ (migrated from MySQL)
- **Security**: BCrypt (password hashing), AES-256 (card encryption)
- **Logging**: Log4j2
- **Build Tool**: Maven

---

## Project Capabilities

### 1. Personal Account Features

#### Authentication & Security
- **User Registration**: Create account with full name, username, email, phone, password, and security questions
- **Secure Login**: Multi-factor authentication using email/phone/username + password
- **Password Hashing**: BCrypt algorithm for secure password storage
- **Account Locking**: Automatic lockout after 5 failed login attempts
- **Password Recovery**: Security question-based password reset
- **Transaction PIN**: Separate PIN for financial transactions (send/withdraw money)
- **Session Management**: Automatic timeout for inactive sessions

#### Wallet Management
- **Add Money**: Deposit funds from credit/debit cards to wallet
- **Withdraw Money**: Transfer funds from wallet to bank account (simulated)
- **Balance Inquiry**: Real-time wallet balance checking
- **Low Balance Alerts**: Automatic notifications when balance drops below $500

#### Money Transfer
- **Send Money**: Transfer funds to other users via:
  - Username
  - Email address
  - Phone number
  - User ID
- **Transaction Notes**: Optional message with each transfer
- **Instant Processing**: Real-time balance updates

#### Money Requests
- **Request Money**: Send payment requests to other users
- **Request Management**: 
  - View incoming requests (accept/decline)
  - View outgoing requests (cancel pending)
  - Track request status (Pending/Accepted/Declined/Cancelled)

#### Payment Methods
- **Add Cards**: Store credit/debit cards with AES-256 encryption
- **Card Management**: 
  - Add multiple payment methods
  - Set default payment method
  - View masked card numbers (last 4 digits)
  - Remove payment methods
- **Secure Storage**: Card details encrypted at rest

#### Transaction History
- **Comprehensive Logs**: View all transactions with details:
  - Transaction ID
  - Type (Send/Receive/Add/Withdraw)
  - Amount
  - Timestamp
  - Status (Success/Failed/Pending)
  - Sender/Receiver information
- **Filtering**: Filter by:
  - Date range
  - Transaction type
  - Amount range
  - Status
- **Search**: Search transactions by keywords
- **Export**: Export transaction history (future enhancement)

#### Notifications
- **Real-time Alerts**: In-app notifications for:
  - Money sent/received
  - Money requests (incoming/outgoing)
  - Low balance warnings
  - Card additions/removals
  - Account security events
- **Notification Center**: 
  - View all notifications
  - Mark as read/unread
  - Filter by type (Transaction/Request/Alert)

### 2. Business Account Features

**Note**: Business accounts inherit ALL personal account features plus the following:

#### Business Registration
- **Business Profile**: 
  - Business name
  - Business type (LLC, Corporation, Sole Proprietorship, etc.)
  - Tax ID (EIN)
  - Business address
  - Verification documents
- **Account Verification**: Document upload for business verification

#### Payment Acceptance
- **Accept Payments**: Receive payments from customers via:
  - Payment requests
  - Invoice generation
  - Multiple lookup methods (email/phone/username)

#### Invoice Management
- **Create Invoices**: Generate professional invoices with:
  - Customer information
  - Itemized descriptions
  - Total amount
  - Due date
  - Payment terms
- **Invoice Tracking**: 
  - View all invoices
  - Track paid/unpaid status
  - Send invoice notifications to customers
  - Filter by status, date, customer

#### Business Loans
- **Loan Application**: Apply for business loans with:
  - Loan amount
  - Purpose/reason
  - Duration (months)
  - Financial information
  - Supporting documents
- **Loan Management**:
  - Track application status (Pending/Approved/Rejected/Active/Closed)
  - View loan details (amount, interest rate, duration)
  - Make loan repayments
  - View payment history
  - Track remaining balance
- **Interest Calculation**: Default 8.5% interest rate
- **Repayment Tracking**: Monitor amount paid vs. total due

#### Business Analytics
- **Revenue Reports**: 
  - Total revenue tracking
  - Monthly transaction breakdown
  - Revenue trends over time
- **Transaction Summaries**: 
  - Total transactions processed
  - Average transaction value
  - Transaction volume by period
- **Customer Insights**:
  - Top customers by transaction volume
  - Customer payment patterns
  - Repeat customer identification
- **Outstanding Invoices**: 
  - Total unpaid invoices
  - Aging reports
  - Payment collection tracking
- **Payment Trends**: 
  - Peak transaction times
  - Payment method preferences
  - Seasonal patterns

#### Business Notifications
- **Invoice Notifications**: Automatic alerts to customers for:
  - New invoices
  - Payment reminders
  - Payment confirmations
- **Loan Updates**: Notifications for:
  - Application status changes
  - Payment due dates
  - Payment confirmations

### 3. Security Features

#### Data Protection
- **Password Security**: 
  - BCrypt hashing with salt
  - Minimum password requirements
  - Password change with verification
- **Card Encryption**: 
  - AES-256 encryption for card numbers
  - Secure key management
  - Encrypted storage at rest
- **Transaction PIN**: 
  - Separate from login password
  - Required for money transfers
  - PIN verification before transactions

#### Account Security
- **Failed Login Protection**: 
  - Track failed attempts
  - Automatic account lockout after 5 failures
  - Manual unlock required
- **Session Management**: 
  - Automatic timeout
  - Secure session handling
- **Audit Trail**: 
  - Complete transaction logging
  - Timestamp tracking
  - User activity monitoring

#### Fraud Prevention
- **Transaction Validation**: 
  - Balance verification
  - Duplicate transaction prevention
  - Amount limit checks
- **User Verification**: 
  - Security questions
  - Email/phone verification
  - Transaction PIN confirmation

### 4. Database Features (Oracle PL/SQL)

#### Stored Procedures
- **add_money_proc**: Adds funds to wallet with transaction logging
- **withdraw_money_proc**: Withdraws funds with balance validation
- **send_money_proc**: Transfers money between users with atomic operations

#### Functions
- **get_wallet_balance**: Returns current wallet balance
- **is_account_locked**: Checks account lock status

#### Triggers
- **low_balance_trigger**: Automatic notification when balance < $500
- **transaction_logger_trigger**: Logs receiver notifications for transactions
- **transaction_sender_trigger**: Logs sender notifications for transactions

#### Data Integrity
- **Foreign Key Constraints**: Maintain referential integrity
- **Check Constraints**: Validate data at database level
- **Unique Constraints**: Prevent duplicate entries
- **Cascade Deletes**: Clean up related records

---

## MySQL to Oracle Migration Changes

### 1. Data Type Conversions

| MySQL | Oracle | Notes |
|-------|--------|-------|
| `INT` | `NUMBER` | Integer values |
| `DECIMAL(10,2)` | `NUMBER(10,2)` | Decimal values |
| `VARCHAR(n)` | `VARCHAR2(n)` | String values |
| `TEXT` | `CLOB` | Large text |
| `BOOLEAN` | `NUMBER(1)` | 0=False, 1=True |
| `TIMESTAMP` | `TIMESTAMP` | Same |
| `AUTO_INCREMENT` | `GENERATED BY DEFAULT AS IDENTITY` | Auto-increment |

### 2. Syntax Differences

#### Auto-Increment
**MySQL:**
```sql
user_id INT PRIMARY KEY AUTO_INCREMENT
```

**Oracle:**
```sql
user_id NUMBER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY
```

#### Boolean Values
**MySQL:**
```sql
account_locked BOOLEAN DEFAULT FALSE
```

**Oracle:**
```sql
account_locked NUMBER(1) DEFAULT 0 CHECK (account_locked IN (0, 1))
```

#### Current Timestamp
**MySQL:**
```sql
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
```

**Oracle:**
```sql
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
-- or use SYSDATE for DATE type
```

#### Foreign Key Constraints
**MySQL:**
```sql
FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
```

**Oracle:**
```sql
CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
```

### 3. PL/SQL Enhancements

Oracle provides advanced features not available in MySQL:

- **Stored Procedures**: Business logic in database
- **Functions**: Reusable calculations
- **Triggers**: Automatic event handling
- **Packages**: Organized code modules
- **Exception Handling**: Robust error management

---

## Prerequisites

### 1. Software Requirements
- **Java Development Kit (JDK)**: Version 8 or higher
- **Oracle Database**: 11g or higher (or Oracle XE for development)
- **Maven**: Version 3.6+
- **Oracle SQL Developer** (optional): For database management

### 2. Oracle Database Installation

#### Option A: Oracle Database XE (Express Edition) - Recommended for Development
1. Download Oracle XE from [Oracle Website](https://www.oracle.com/database/technologies/xe-downloads.html)
2. Install following the installer instructions
3. Default connection:
   - Host: `localhost`
   - Port: `1521`
   - SID: `XE`
   - Username: `system`
   - Password: (set during installation)

#### Option B: Oracle Cloud Free Tier
1. Sign up at [Oracle Cloud](https://www.oracle.com/cloud/free/)
2. Create an Autonomous Database
3. Download wallet credentials
4. Update connection string accordingly

### 3. Oracle JDBC Driver
The Oracle JDBC driver (ojdbc8.jar) will be automatically downloaded by Maven.

---

## Database Setup

### Step 1: Create Database User

Connect to Oracle as SYSTEM user and create a dedicated user for RevPay:

```sql
-- Connect as SYSTEM
sqlplus system/<password>@localhost:1521/XE

-- Create user
CREATE USER revpay_user IDENTIFIED BY "YourSecurePassword123";

-- Grant privileges
GRANT CONNECT, RESOURCE, CREATE VIEW, CREATE TRIGGER TO revpay_user;
GRANT UNLIMITED TABLESPACE TO revpay_user;

-- Exit
EXIT;
```

### Step 2: Run Database Schema

Connect as the new user and run the schema:

```bash
# Connect as revpay_user
sqlplus revpay_user/YourSecurePassword123@localhost:1521/XE

# Run the schema file
@db_schema_plsql.sql

# Verify tables created
SELECT table_name FROM user_tables;

# Exit
EXIT;
```

### Step 3: Add Loan Table (if not included)

```bash
sqlplus revpay_user/YourSecurePassword123@localhost:1521/XE
@add_loan_table_oracle.sql
EXIT;
```

---

## Code Changes Required

### 1. Update pom.xml

Replace MySQL dependency with Oracle JDBC driver:

```xml
<!-- Remove MySQL dependency -->
<!-- <dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <version>8.3.0</version>
</dependency> -->

<!-- Add Oracle JDBC Driver -->
<dependency>
  <groupId>com.oracle.database.jdbc</groupId>
  <artifactId>ojdbc8</artifactId>
  <version>21.9.0.0</version>
</dependency>
```

### 2. Update DBConnection.java

Replace the entire file with Oracle connection details:

```java
package com.revpay.repository;

import com.revpay.util.LoggerUtil;
import org.apache.logging.log4j.Logger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Oracle Connection Details
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USER = "revpay_user";
    private static final String PASSWORD = "YourSecurePassword123";
    private static final Logger logger = LoggerUtil.getLogger(DBConnection.class);

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("oracle.jdbc.driver.OracleDriver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                connection.setAutoCommit(false); // Important for Oracle
                logger.info("Oracle Database connected successfully.");
            }
        } catch (ClassNotFoundException | SQLException e) {
            logger.error("Database connection failed: " + e.getMessage());
            throw new RuntimeException("Database connection failed", e);
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed.");
            } catch (SQLException e) {
                logger.error("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
```

### 3. Update Repository Classes

#### Key Changes Needed:

**Boolean Handling:**
```java
// MySQL
pstmt.setBoolean(1, false);

// Oracle
pstmt.setInt(1, 0); // 0 for false, 1 for true
```

**ResultSet Boolean:**
```java
// MySQL
boolean locked = rs.getBoolean("account_locked");

// Oracle
boolean locked = rs.getInt("account_locked") == 1;
```

**Auto-generated Keys:**
```java
// MySQL
PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

// Oracle - Same, but ensure you commit
PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
// ... execute ...
conn.commit(); // Important!
```

### 4. Transaction Management

Oracle requires explicit commits:

```java
try {
    // Execute SQL
    pstmt.executeUpdate();
    conn.commit(); // Add this for Oracle
} catch (SQLException e) {
    conn.rollback(); // Rollback on error
    throw e;
}
```

---

## Running the Application

### Step 1: Clean and Build

```bash
cd /home/sakthivel/consoleupdated/console/RevPay
mvn clean install
```

### Step 2: Run the Application

```bash
mvn exec:java
```

Or using compiled JAR:

```bash
java -cp target/RevPay-1.0-SNAPSHOT.jar:target/dependency/* com.revpay.main.RevPayApp
```

### Step 3: First Time Setup

1. **Register a Personal Account**:
   - Choose option 2 (Register)
   - Select Personal Account
   - Enter details (name, email, phone, password, security question)

2. **Add Money to Wallet**:
   - Login with your credentials
   - Choose "Wallet Management" → "Add Money"
   - Enter amount (e.g., 1000)

3. **Test Transactions**:
   - Register another user
   - Send money between accounts
   - Check transaction history

4. **Test Business Features** (Optional):
   - Register a Business Account
   - Create invoices
   - Apply for loans
   - View analytics

---

## Testing

### Manual Testing Checklist

#### Authentication
- [ ] Register personal account
- [ ] Register business account
- [ ] Login with email
- [ ] Login with phone
- [ ] Login with username
- [ ] Test wrong password (5 times to lock account)
- [ ] Test forgot password recovery
- [ ] Change password

#### Wallet Operations
- [ ] Add money to wallet
- [ ] Withdraw money from wallet
- [ ] Check balance
- [ ] Test low balance alert (reduce balance below 500)

#### Money Transfer
- [ ] Send money by username
- [ ] Send money by email
- [ ] Send money by phone
- [ ] Test insufficient funds error
- [ ] View transaction history

#### Money Requests
- [ ] Request money from another user
- [ ] Accept incoming request
- [ ] Decline incoming request
- [ ] Cancel outgoing request

#### Payment Methods
- [ ] Add credit card
- [ ] Add debit card
- [ ] Set default payment method
- [ ] View payment methods
- [ ] Remove payment method

#### Business Features
- [ ] Create invoice
- [ ] View invoices
- [ ] Mark invoice as paid
- [ ] Apply for loan
- [ ] View loan status
- [ ] Make loan repayment
- [ ] View business analytics

#### Notifications
- [ ] View all notifications
- [ ] Mark notification as read
- [ ] Filter notifications by type

### Database Verification

```sql
-- Check user count
SELECT COUNT(*) FROM users;

-- Check wallet balances
SELECT u.username, w.balance 
FROM users u 
JOIN wallet w ON u.user_id = w.user_id;

-- Check recent transactions
SELECT * FROM transactions 
ORDER BY timestamp DESC 
FETCH FIRST 10 ROWS ONLY;

-- Check notifications
SELECT u.username, n.message, n.type, n.created_at
FROM notifications n
JOIN users u ON n.user_id = u.user_id
ORDER BY n.created_at DESC
FETCH FIRST 10 ROWS ONLY;

-- Test stored procedure
BEGIN
    add_money_proc(1, 100);
END;
/

-- Test function
SELECT get_wallet_balance(1) FROM DUAL;
```

---

## Troubleshooting

### Common Issues

#### 1. Connection Failed

**Error**: `ORA-12154: TNS:could not resolve the connect identifier`

**Solution**:
- Verify Oracle service is running
- Check connection string format: `jdbc:oracle:thin:@localhost:1521:XE`
- Ensure port 1521 is not blocked by firewall

#### 2. Driver Not Found

**Error**: `ClassNotFoundException: oracle.jdbc.driver.OracleDriver`

**Solution**:
```bash
mvn clean install -U
```

#### 3. Insufficient Privileges

**Error**: `ORA-01031: insufficient privileges`

**Solution**:
```sql
-- Connect as SYSTEM
GRANT CONNECT, RESOURCE TO revpay_user;
GRANT UNLIMITED TABLESPACE TO revpay_user;
```

#### 4. Table Already Exists

**Error**: `ORA-00955: name is already used by an existing object`

**Solution**:
```sql
-- Drop existing tables
DROP TABLE invoices CASCADE CONSTRAINTS;
DROP TABLE business_details CASCADE CONSTRAINTS;
DROP TABLE notifications CASCADE CONSTRAINTS;
DROP TABLE money_requests CASCADE CONSTRAINTS;
DROP TABLE transactions CASCADE CONSTRAINTS;
DROP TABLE payment_methods CASCADE CONSTRAINTS;
DROP TABLE wallet CASCADE CONSTRAINTS;
DROP TABLE loan_applications CASCADE CONSTRAINTS;
DROP TABLE users CASCADE CONSTRAINTS;

-- Re-run schema
@db_schema_plsql.sql
```

#### 5. Commit Not Working

**Error**: Changes not persisting

**Solution**:
- Ensure `connection.setAutoCommit(false)` in DBConnection
- Add explicit `conn.commit()` after DML operations
- Check for exceptions that trigger rollback

#### 6. Boolean Conversion Issues

**Error**: `Invalid column type` when using boolean

**Solution**:
- Use `setInt(index, value ? 1 : 0)` instead of `setBoolean()`
- Use `getInt(column) == 1` instead of `getBoolean()`

#### 7. Sequence/Identity Issues

**Error**: `ORA-02287: sequence number not allowed here`

**Solution**:
- Don't insert values for IDENTITY columns
- Let Oracle auto-generate the ID
- Use `RETURN_GENERATED_KEYS` to retrieve generated ID

### Logging

Check application logs for detailed error information:

```bash
cat logs/revpay.log
```

### Database Logs

Check Oracle alert log:

```bash
# Location varies by installation
# Oracle XE on Linux:
cat /u01/app/oracle/diag/rdbms/xe/XE/trace/alert_XE.log
```

---

## Performance Optimization

### 1. Connection Pooling

For production, implement connection pooling:

```xml
<!-- Add HikariCP dependency -->
<dependency>
    <groupId>com.zaxxer</groupId>
    <artifactId>HikariCP</artifactId>
    <version>5.0.1</version>
</dependency>
```

### 2. Prepared Statement Caching

Oracle supports statement caching:

```java
((OracleConnection) conn).setStatementCacheSize(20);
((OracleConnection) conn).setImplicitCachingEnabled(true);
```

### 3. Batch Operations

For bulk inserts:

```java
pstmt.addBatch();
// ... add more batches
pstmt.executeBatch();
conn.commit();
```

---

## Future Enhancements

1. **Web Interface**: REST API with Spring Boot
2. **Mobile App**: React Native or Flutter
3. **Microservices**: Break into smaller services
4. **Real Payment Gateway**: Integrate Stripe/PayPal
5. **Email Notifications**: SMTP integration
6. **SMS Notifications**: Twilio integration
7. **Admin Dashboard**: System management interface
8. **Reporting**: Advanced analytics and reports
9. **Scheduled Payments**: Recurring transactions
10. **Multi-currency**: Support multiple currencies

---

## Support & Contact

For issues or questions:
- Check logs: `logs/revpay.log`
- Review database schema: `db_schema_plsql.sql`
- Verify connection: `DBConnection.java`

---

## License

This project is for educational purposes.

---

**Last Updated**: February 6, 2026
**Version**: 1.0 (Oracle Migration)
