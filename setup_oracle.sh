#!/bin/bash

# RevPay Oracle Database Setup Script
# This script sets up the Oracle database for RevPay application

echo "=========================================="
echo "RevPay - Oracle Database Setup"
echo "=========================================="
echo ""

# Configuration
DB_USER="revpay_user"
DB_PASSWORD="YourSecurePassword123"
DB_HOST="localhost"
DB_PORT="1521"
DB_SID="XE"

echo "Database Configuration:"
echo "  Host: $DB_HOST"
echo "  Port: $DB_PORT"
echo "  SID: $DB_SID"
echo "  User: $DB_USER"
echo ""

# Check if Oracle is running
echo "Checking Oracle Database connection..."
if ! command -v sqlplus &> /dev/null; then
    echo "ERROR: sqlplus not found. Please install Oracle Database."
    exit 1
fi

# Prompt for SYSTEM password
echo ""
read -sp "Enter SYSTEM password: " SYSTEM_PASSWORD
echo ""

# Create user
echo ""
echo "Creating database user: $DB_USER..."
sqlplus -S system/$SYSTEM_PASSWORD@$DB_HOST:$DB_PORT/$DB_SID <<EOF
WHENEVER SQLERROR EXIT SQL.SQLCODE

-- Drop user if exists
BEGIN
   EXECUTE IMMEDIATE 'DROP USER $DB_USER CASCADE';
EXCEPTION
   WHEN OTHERS THEN NULL;
END;
/

-- Create user
CREATE USER $DB_USER IDENTIFIED BY "$DB_PASSWORD";

-- Grant privileges
GRANT CONNECT, RESOURCE, CREATE VIEW, CREATE TRIGGER TO $DB_USER;
GRANT UNLIMITED TABLESPACE TO $DB_USER;

EXIT;
EOF

if [ $? -eq 0 ]; then
    echo "✓ User created successfully"
else
    echo "✗ Failed to create user"
    exit 1
fi

# Run schema
echo ""
echo "Creating database schema..."
sqlplus -S $DB_USER/$DB_PASSWORD@$DB_HOST:$DB_PORT/$DB_SID <<EOF
WHENEVER SQLERROR EXIT SQL.SQLCODE
@db_schema_plsql.sql
EXIT;
EOF

if [ $? -eq 0 ]; then
    echo "✓ Schema created successfully"
else
    echo "✗ Failed to create schema"
    exit 1
fi

# Run loan table
echo ""
echo "Adding loan table and procedures..."
sqlplus -S $DB_USER/$DB_PASSWORD@$DB_HOST:$DB_PORT/$DB_SID <<EOF
WHENEVER SQLERROR EXIT SQL.SQLCODE
@add_loan_table_oracle.sql
EXIT;
EOF

if [ $? -eq 0 ]; then
    echo "✓ Loan table added successfully"
else
    echo "✗ Failed to add loan table"
    exit 1
fi

# Verify setup
echo ""
echo "Verifying database setup..."
sqlplus -S $DB_USER/$DB_PASSWORD@$DB_HOST:$DB_PORT/$DB_SID <<EOF
SET PAGESIZE 0 FEEDBACK OFF VERIFY OFF HEADING OFF ECHO OFF
SELECT 'Tables: ' || COUNT(*) FROM user_tables;
SELECT 'Procedures: ' || COUNT(*) FROM user_procedures WHERE object_type = 'PROCEDURE';
SELECT 'Functions: ' || COUNT(*) FROM user_procedures WHERE object_type = 'FUNCTION';
SELECT 'Triggers: ' || COUNT(*) FROM user_triggers;
EXIT;
EOF

echo ""
echo "=========================================="
echo "Database setup completed successfully!"
echo "=========================================="
echo ""
echo "Next steps:"
echo "1. Update DBConnection.java with your credentials"
echo "2. Replace pom.xml with pom_oracle.xml"
echo "3. Run: mvn clean install"
echo "4. Run: mvn exec:java"
echo ""
