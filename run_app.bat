@echo off
echo ================================
echo   Starting RevPay Application
echo ================================
echo.
echo Checking database connection...
echo Database: XE @ localhost:1521
echo.
echo Starting application...
echo.
java -cp "target/classes;%USERPROFILE%\.m2\repository\com\oracle\database\jdbc\ojdbc8\21.9.0.0\ojdbc8-21.9.0.0.jar;%USERPROFILE%\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar;%USERPROFILE%\.m2\repository\org\apache\logging\log4j\log4j-core\2.20.0\log4j-core-2.20.0.jar;%USERPROFILE%\.m2\repository\org\apache\logging\log4j\log4j-api\2.20.0\log4j-api-2.20.0.jar" com.quickpay.main.QuickPayApp
