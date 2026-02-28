package com.quickpay.test;

import com.quickpay.repository.UserRepository;
import com.quickpay.util.PLSQLHelper;
import com.quickpay.model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PLSQLIntegrationTest {
    private final UserRepository userRepository = new UserRepository();

    @Test
    public void testPLSQLAddMoney() {
        // Test with a known user or a newly registered user
        String email = "plsql_test_" + System.currentTimeMillis() + "@test.com";
        User user = new User();
        user.setFullName("PLSQL Test User");
        user.setUsername("plsqluser_" + System.currentTimeMillis());
        user.setEmail(email);
        user.setPhone("123" + (System.currentTimeMillis() % 10000000));
        user.setHashedPassword("password");
        user.setSecurityQuestion("Q");
        user.setSecurityAnswer("A");
        user.setTransactionPin("1234");
        user.setAccountType("PERSONAL");

        boolean registered = userRepository.registerUser(user);
        assertTrue(registered, "User should be registered");

        int userId = user.getUserId();
        boolean success = PLSQLHelper.addMoney(userId, 1000.0);
        assertTrue(success, "Should be able to add money via PL/SQL");
    }

    @Test
    public void testPLSQLSendMoney() {
        // This test requires two users. For simplicity, we can just test the call
        // itself.
        // In a real scenario, we'd verify the balance changes.
        boolean result = PLSQLHelper.sendMoney(1, 2, 0.0); // Procedural call check (should fail in DB with amount <= 0)
        assertFalse(result, "Should fail with invalid amount or users");
    }
}
