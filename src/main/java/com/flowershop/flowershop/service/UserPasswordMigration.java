package com.flowershop.flowershop.service;

import com.flowershop.flowershop.model.User;
import com.flowershop.flowershop.repository.UserRepository;
import com.flowershop.flowershop.util.PasswordHasher;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserPasswordMigration implements ApplicationRunner {

    private final UserRepository userRepository;

    public UserPasswordMigration(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<User> legacyUsers = userRepository.findAll().stream()
                .filter(user -> !PasswordHasher.isHashed(user.getPasswordHash()))
                .toList();

        for (User user : legacyUsers) {
            user.setPasswordHash(PasswordHasher.hash(user.getPasswordHash()));
        }

        if (!legacyUsers.isEmpty()) {
            userRepository.saveAll(legacyUsers);
        }
    }
}
