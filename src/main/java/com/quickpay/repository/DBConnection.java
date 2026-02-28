package com.quickpay.repository;

import com.quickpay.util.LoggerUtil;
import org.apache.logging.log4j.Logger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
   // private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String URL =
//    	    "jdbc:oracle:thin:@//LAPTOP-KTVAIVRA:1521/XEPDB1";
    		"jdbc:oracle:thin:@localhost:1521/XEPDB1";
    		
    private static final String USER = "revvvpay"
    		+ "";
    private static final String PASSWORD = "rev123";
    private static final Logger logger = LoggerUtil.getLogger(DBConnection.class);

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                // Load driver class
                Class.forName("oracle.jdbc.driver.OracleDriver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                connection.setAutoCommit(false); // Recommended for Oracle multi-table operations
                logger.info("Database connected successfully (Oracle).");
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
