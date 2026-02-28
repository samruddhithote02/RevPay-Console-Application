# RevPay Setup Guide

## Quick Start

### Step 1: Database Setup

**Option A - Automated (Windows):**
```cmd
setup_db.bat
```
Enter your MySQL root password when prompted.

**Option B - Manual:**
```sql
-- Login to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE IF NOT EXISTS revpay_db;

-- Import schema
USE revpay_db;
SOURCE db_schema.sql;
```

### Step 2: Configure Database Connection

Open `src/main/java/com/revpay/repository/DBConnection.java` and update:
```java
private static final String PASSWORD = "your_mysql_password";
```

### Step 3: Build Project
```cmd
mvn clean install
```

### Step 4: Run Application
```cmd
mvn exec:java
```

## Troubleshooting

### Issue: "Database connection failed"
- Verify MySQL is running
- Check username/password in DBConnection.java
- Ensure revpay_db exists

### Issue: "ClassNotFoundException: com.mysql.cj.jdbc.Driver"
- Run `mvn clean install` to download dependencies

### Issue: "Port 3306 already in use"
- Another MySQL instance is running
- Change port in DBConnection.java URL

### Issue: Build fails
```cmd
mvn clean install -U
```

## First Time Usage

1. **Register Account**
   - Choose option 1 (Register)
   - Select PERSONAL or BUSINESS
   - Provide username, email, phone, password, security Q&A, PIN

2. **Login**
   - Use username/email/phone with password

3. **Add Money to Wallet**
   - Menu → Wallet → Add Money

4. **Explore Features**
   - Send Money
   - Request Money
   - View Transactions
   - Business Analytics (for BUSINESS accounts)
