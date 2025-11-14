package com.jpmc.midascore;

import com.jpmc.midascore.component.DatabaseConduit;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.model.User;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserPopulator {
    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private DatabaseConduit databaseConduit;

    @Autowired
    private UserRepository userRepository;

    public void populate() {
        String[] userLines = fileLoader.loadStrings("/test_data/lkjhgfdsa.hjkl");
        for (String userLine : userLines) {
            String[] userData = userLine.split(", ");
            // Populate UserRecord (old system)
            UserRecord userRecord = new UserRecord(userData[0], Float.parseFloat(userData[1]));
            databaseConduit.save(userRecord);
            
            // Populate User (new system)
            User user = new User();
            user.setUsername(userData[0]);
            user.setBalance((double) Float.parseFloat(userData[1]));
            userRepository.save(user);
        }
    }
}
