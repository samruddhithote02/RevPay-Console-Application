package com.quickpay.service;

import com.quickpay.model.MoneyRequest;
import com.quickpay.model.Transaction;
import com.quickpay.model.User;
import com.quickpay.repository.MoneyRequestRepository;
import com.quickpay.repository.TransactionRepository;
import com.quickpay.repository.UserRepository;
import com.quickpay.util.LoggerUtil;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;

public class TransactionService {
    private static final Logger logger = LoggerUtil.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository = new TransactionRepository();
    private final UserRepository userRepository = new UserRepository();
    private final MoneyRequestRepository moneyRequestRepository = new MoneyRequestRepository();
    private final NotificationService notificationService = new NotificationService();

    public boolean sendMoney(int senderId, String receiverIdentifier, double amount) {
        if (amount <= 0)
            return false;

        Optional<User> receiverOpt = userRepository.findByEmailPhoneOrUsername(receiverIdentifier);
        if (!receiverOpt.isPresent()) {
            // Try assuming it's an ID
            try {
                int receiverId = Integer.parseInt(receiverIdentifier);
                receiverOpt = userRepository.findById(receiverId);
            } catch (NumberFormatException ignored) {
            }
        }

        if (!receiverOpt.isPresent()) {
            logger.warn("Receiver not found: " + receiverIdentifier);
            return false;
        }

        int receiverId = receiverOpt.get().getUserId();
        if (senderId == receiverId) {
            logger.warn("Cannot send money to self.");
            return false;
        }

        if (com.quickpay.util.PLSQLHelper.sendMoney(senderId, receiverId, amount)) {
            logger.info("Transfer successful via PL/SQL: " + amount + " from " + senderId + " to " + receiverId);
            return true;
        }
        return false;
    }

    public List<Transaction> getTransactionHistory(int userId) {
        return transactionRepository.getTransactionsByUserId(userId);
    }

    public boolean requestMoney(int senderId, String receiverIdentifier, double amount) {
        Optional<User> receiverOpt = userRepository.findByEmailPhoneOrUsername(receiverIdentifier);
        if (!receiverOpt.isPresent())
            return false;

        int receiverId = receiverOpt.get().getUserId();
        MoneyRequest req = new MoneyRequest();
        req.setSenderId(senderId);
        req.setReceiverId(receiverId);
        req.setAmount(amount);
        req.setStatus("PENDING");

        moneyRequestRepository.createRequest(req);
        notificationService.sendNotification(receiverId, "New Money Request of " + amount + " from user " + senderId,
                "REQUEST");
        return true;
    }

    public List<MoneyRequest> getPendingRequests(int userId) {
        return moneyRequestRepository.getRequestsByReceiverId(userId); // Requests where I am the receiver (payer)
    }

    public boolean processMoneyRequest(int receiverId, int requestId, boolean accept) {
        // receiverId here is the person who received the request (the one who needs to
        // PAY)
        Optional<MoneyRequest> reqOpt = moneyRequestRepository.getRequestById(requestId);
        if (!reqOpt.isPresent())
            return false;

        MoneyRequest req = reqOpt.get();
        if (req.getReceiverId() != receiverId)
            return false; // Not your request
        if (!"PENDING".equalsIgnoreCase(req.getStatus()))
            return false; // Already processed

        if (!accept) {
            moneyRequestRepository.updateStatus(requestId, "DECLINED");
            notificationService.sendNotification(req.getSenderId(),
                    "Request " + requestId + " was declined by user " + receiverId, "REQUEST");
            return true;
        }

        // Accept -> pay
        // We can reuse sendMoney logic but we need to identify user by ID.
        // sendMoney takes identifier string.
        boolean success = sendMoney(receiverId, String.valueOf(req.getSenderId()), req.getAmount());
        if (success) {
            moneyRequestRepository.updateStatus(requestId, "ACCEPTED");
            notificationService.sendNotification(req.getSenderId(),
                    "Request " + requestId + " accepted. Money received.", "TRANSACTION");
            return true;
        }
        return false;
    }
}
