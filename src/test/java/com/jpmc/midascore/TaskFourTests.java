package com.jpmc.midascore;

import com.jpmc.midascore.model.User;
import com.jpmc.midascore.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Optional;

@SpringBootTest
@DirtiesContext
@EmbeddedKafka(partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
public class TaskFourTests {
    static final Logger logger = LoggerFactory.getLogger(TaskFourTests.class);

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private UserPopulator userPopulator;

    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private UserRepository userRepository;

    @Test
    void task_four_verifier() throws InterruptedException {
        userPopulator.populate();
        String[] transactionLines = fileLoader.loadStrings("/test_data/alskdjfh.fhdjsk");
        for (String transactionLine : transactionLines) {
            kafkaProducer.send(transactionLine);
        }
        Thread.sleep(3000); // Increased sleep to ensure transactions are processed

        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");

        // Query Wilbur's balance
        Optional<User> wilburOpt = userRepository.findByUsername("wilbur");
        if (wilburOpt.isPresent()) {
            User wilbur = wilburOpt.get();
            double balance = wilbur.getBalance();
            int balanceRoundedDown = (int) Math.floor(balance);
            logger.info("User{username='wilbur', balance={}}", balance);
            logger.info("--- BEGIN TASK FOUR OUTPUT ---");
            logger.info("{}", balanceRoundedDown);
            logger.info("--- END TASK FOUR OUTPUT ---");
        } else {
            logger.warn("User 'wilbur' not found in database");
            logger.info("--- BEGIN TASK FOUR OUTPUT ---");
            logger.info("0");
            logger.info("--- END TASK FOUR OUTPUT ---");
        }

        logger.info("Test completed");
    }
}
