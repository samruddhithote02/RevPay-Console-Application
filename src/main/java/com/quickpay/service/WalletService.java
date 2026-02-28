package com.quickpay.service;

import com.quickpay.model.Wallet;
import com.quickpay.repository.WalletRepository;
import com.quickpay.util.LoggerUtil;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

public class WalletService {
    private static final Logger logger = LoggerUtil.getLogger(WalletService.class);
    private final WalletRepository walletRepository = new WalletRepository();
    private final NotificationService notificationService = new NotificationService();

    public double getBalance(int userId) {
        Optional<Wallet> wallet = walletRepository.getWalletByUserId(userId);
        return wallet.map(Wallet::getBalance).orElse(0.0);
    }

    public boolean addMoney(int userId, double amount) {
        if (amount <= 0)
            return false;
        return walletRepository.updateBalance(userId, amount);
    }

    public boolean withdrawMoney(int userId, double amount) {
        if (amount <= 0)
            return false;
        double balance = getBalance(userId);
        if (balance >= amount) {
            boolean success = walletRepository.updateBalance(userId, -amount);
            if (success) {
                double newBalance = getBalance(userId);
                if (newBalance < 500) {
                    notificationService.sendNotification(userId, "Alert: Your balance is below 500!", "ALERT");
                    logger.warn("Low balance alert triggered for user " + userId + ". Balance: " + newBalance);
                }
            }
            return success;
        }
        return false;
    }
}
