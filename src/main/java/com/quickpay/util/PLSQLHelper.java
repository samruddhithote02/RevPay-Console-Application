package com.quickpay.util;

import com.quickpay.repository.DBConnection;
import org.apache.logging.log4j.Logger;
import java.sql.*;

/**
 * Utility class to call Oracle PL/SQL stored procedures and functions.
 */
public class PLSQLHelper {
    private static final Logger logger = LoggerUtil.getLogger(PLSQLHelper.class);

    /**
     * Calls add_money_proc to add funds to a user's wallet.
     */
    public static boolean addMoney(int userId, double amount) {
        String sql = "{call add_money_proc(?, ?)}";
        try (Connection conn = DBConnection.getConnection();
                CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, userId);
            stmt.setDouble(2, amount);
            stmt.execute();
            logger.info("PL/SQL: Successfully added " + amount + " to user " + userId);
            return true;
        } catch (SQLException e) {
            logger.error("PL/SQL Error in add_money_proc: " + e.getMessage());
            return false;
        }
    }

    /**
     * Calls withdraw_money_proc to deduct funds from a user's wallet.
     */
    public static boolean withdrawMoney(int userId, double amount) {
        String sql = "{call withdraw_money_proc(?, ?)}";
        try (Connection conn = DBConnection.getConnection();
                CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, userId);
            stmt.setDouble(2, amount);
            stmt.execute();
            logger.info("PL/SQL: Successfully withdrew " + amount + " from user " + userId);
            return true;
        } catch (SQLException e) {
            logger.error("PL/SQL Error in withdraw_money_proc: " + e.getMessage());
            return false;
        }
    }

    /**
     * Calls send_money_proc to transfer funds between users.
     */
    public static boolean sendMoney(int senderId, int receiverId, double amount) {
        String sql = "{call send_money_proc(?, ?, ?, ?)}";
        try (Connection conn = DBConnection.getConnection();
                CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, senderId);
            stmt.setInt(2, receiverId);
            stmt.setDouble(3, amount);
            stmt.setString(4, "Transfer via PL/SQL Helper"); // Note parameter
            stmt.execute();
            logger.info("PL/SQL: Successfully transferred " + amount + " from " + senderId + " to " + receiverId);
            return true;
        } catch (SQLException e) {
            logger.error("PL/SQL Error in send_money_proc: " + e.getMessage());
            return false;
        }
    }

    /**
     * Calls apply_for_loan procedure.
     */
    public static int applyForLoan(int userId, double amount, String purpose, int duration) {
        String sql = "{call apply_for_loan(?, ?, ?, ?, ?)}";
        try (Connection conn = DBConnection.getConnection();
                CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, userId);
            stmt.setDouble(2, amount);
            stmt.setString(3, purpose);
            stmt.setInt(4, duration);
            stmt.registerOutParameter(5, Types.NUMERIC);

            stmt.execute();
            int loanId = stmt.getInt(5);
            logger.info("PL/SQL: Loan application created with ID: " + loanId);
            return loanId;
        } catch (SQLException e) {
            logger.error("PL/SQL Error in apply_for_loan: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Calls make_loan_repayment procedure.
     */
    public static boolean repayLoan(int loanId, double amount) {
        String sql = "{call make_loan_repayment(?, ?)}";
        try (Connection conn = DBConnection.getConnection();
                CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, loanId);
            stmt.setDouble(2, amount);
            stmt.execute();
            logger.info("PL/SQL: Loan repayment of " + amount + " processed for loan " + loanId);
            return true;
        } catch (SQLException e) {
            logger.error("PL/SQL Error in make_loan_repayment: " + e.getMessage());
            return false;
        }
    }
}
