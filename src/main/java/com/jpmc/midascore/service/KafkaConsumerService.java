package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.model.Incentive;
import com.jpmc.midascore.model.TransactionRecord;
import com.jpmc.midascore.model.User;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class KafkaConsumerService {

    private final UserRepository userRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final RestTemplate restTemplate;

    public KafkaConsumerService(UserRepository userRepository,
                                TransactionRecordRepository transactionRecordRepository,
                                RestTemplate restTemplate) {
        this.userRepository = userRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.restTemplate = restTemplate;
    }

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-core")
    @Transactional
    public void consume(Transaction transaction) {

        Optional<User> senderOpt = userRepository.findById(transaction.getSenderId());
        Optional<User> recipientOpt = userRepository.findById(transaction.getRecipientId());

        if (senderOpt.isPresent() && recipientOpt.isPresent()) {
            User sender = senderOpt.get();
            User recipient = recipientOpt.get();

            if (sender.getBalance() >= transaction.getAmount()) {

                // ✅ Call Incentive API
                Incentive incentive = restTemplate.postForObject(
                        "http://localhost:8080/incentive",
                        transaction,
                        Incentive.class
                );

                double incentiveAmount = (incentive != null && incentive.getAmount() != null)
                        ? incentive.getAmount()
                        : 0.0;

                // ✅ Update balances
                sender.setBalance(sender.getBalance() - transaction.getAmount());
                recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

                // ✅ Save record
                TransactionRecord record = new TransactionRecord(
                        sender, recipient, (double) transaction.getAmount(), incentiveAmount
                );

                transactionRecordRepository.save(record);
                userRepository.save(sender);
                userRepository.save(recipient);
            }
        }
    }
}

