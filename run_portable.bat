@echo off
echo ==============================================
echo   Starting RevPay Application (Portable Mode)
echo ==============================================

set JAVA_HOME=%~dp0..\.tools\jdk\jdk-17.0.18+8
set PATH=%JAVA_HOME%\bin;%PATH%
set MAVEN_HOME=%~dp0..\.tools\maven\apache-maven-3.9.6

echo Using portable Java: %JAVA_HOME%
echo Using portable Maven: %MAVEN_HOME%

call "%MAVEN_HOME%\bin\mvn.cmd" compile exec:java -Dexec.mainClass="com.quickpay.main.QuickPayApp"

pause
