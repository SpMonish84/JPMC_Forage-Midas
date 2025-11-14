package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRecordRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DatabaseConduit {
    private final UserRecordRepository userRepository;

    public DatabaseConduit(UserRecordRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void save(UserRecord userRecord) {
        userRepository.save(userRecord);
    }

    public UserRecord findById(long id) {
        Optional<UserRecord> userRecord = userRepository.findById(id);
        return userRecord.orElse(null);
    }

    public void updateBalance(long userId, float newBalance) {
        UserRecord userRecord = findById(userId);
        if (userRecord != null) {
            userRecord.setBalance(newBalance);
            userRepository.save(userRecord);
        }
    }
}
