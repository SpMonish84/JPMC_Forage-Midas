package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionConsumer {
    private static final Logger logger = LoggerFactory.getLogger(TransactionConsumer.class);
    
    private final DatabaseConduit databaseConduit;

    public TransactionConsumer(DatabaseConduit databaseConduit) {
        this.databaseConduit = databaseConduit;
    }

    @KafkaListener(topics = "transactions", groupId = "midas-group")
    public void consumeTransaction(Transaction transaction) {
        logger.info("Received transaction: {}", transaction);
        
        long senderId = transaction.getSenderId();
        long recipientId = transaction.getRecipientId();
        float amount = transaction.getAmount();
        
        // Update sender balance
        UserRecord sender = databaseConduit.findById(senderId);
        if (sender != null) {
            float newSenderBalance = sender.getBalance() - amount;
            databaseConduit.updateBalance(senderId, newSenderBalance);
            logger.info("Updated sender {} balance from {} to {}", senderId, sender.getBalance(), newSenderBalance);
        } else {
            logger.warn("Sender with ID {} not found", senderId);
        }
        
        // Update recipient balance
        UserRecord recipient = databaseConduit.findById(recipientId);
        if (recipient != null) {
            float newRecipientBalance = recipient.getBalance() + amount;
            databaseConduit.updateBalance(recipientId, newRecipientBalance);
            logger.info("Updated recipient {} balance from {} to {}", recipientId, recipient.getBalance(), newRecipientBalance);
        } else {
            logger.warn("Recipient with ID {} not found", recipientId);
        }
    }
}

