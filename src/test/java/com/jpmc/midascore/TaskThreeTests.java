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
public class TaskThreeTests {
    static final Logger logger = LoggerFactory.getLogger(TaskThreeTests.class);

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private UserPopulator userPopulator;

    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private UserRepository userRepository;

    @Test
    void task_three_verifier() throws InterruptedException {
        userPopulator.populate();
        String[] transactionLines = fileLoader.loadStrings("/test_data/mnbvcxz.vbnm");
        for (String transactionLine : transactionLines) {
            kafkaProducer.send(transactionLine);
        }
        Thread.sleep(3000);

        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
        logger.info("----------------------------------------------------------");
        
        // Query Waldorf's balance
        Optional<User> waldorfOpt = userRepository.findByUsername("waldorf");
        if (waldorfOpt.isPresent()) {
            User waldorf = waldorfOpt.get();
            double balance = waldorf.getBalance();
            int balanceRoundedDown = (int) Math.floor(balance);
            logger.info("User{username='waldorf', balance={}}", balance);
            logger.info("Waldorf's balance (rounded down to nearest integer): {}", balanceRoundedDown);
        } else {
            logger.warn("User 'waldorf' not found in database");
        }
        
        logger.info("Test completed");
    }
}
