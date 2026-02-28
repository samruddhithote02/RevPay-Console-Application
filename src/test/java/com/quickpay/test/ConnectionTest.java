package com.quickpay.test;

import com.quickpay.repository.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * A simple utility to verify the Oracle database connection.
 */
public class ConnectionTest {
    public static void main(String[] args) {
        System.out.println("Checking Oracle connection...");
        try (Connection conn = DBConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ SUCCESS: Connected to Oracle Database!");

                // Run a simple query to verify communication
                try (Statement stmt = conn.createStatement();
                        ResultSet rs = stmt.executeQuery("SELECT 'Connection is active!' FROM DUAL")) {
                    if (rs.next()) {
                        System.out.println("✅ Result from DUAL table: " + rs.getString(1));
                    }
                }
            } else {
                System.out.println("❌ FAILED: Connection is null or closed.");
            }
        } catch (Exception e) {
            System.err.println("❌ ERROR: Connection failed.");
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection();
        }
    }
}
