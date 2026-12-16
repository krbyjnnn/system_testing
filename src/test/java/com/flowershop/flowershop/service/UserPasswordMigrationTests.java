package com.flowershop.flowershop.service;

import com.flowershop.flowershop.model.User;
import com.flowershop.flowershop.repository.UserRepository;
import com.flowershop.flowershop.util.PasswordHasher;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserPasswordMigrationTests {

    @Test
    void upgradesLegacyPasswordsBeforeLogin() {
        User legacyUser = new User("Staff", "staff", "legacy password", "STAFF");
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findAll()).thenReturn(List.of(legacyUser));

        new UserPasswordMigration(userRepository).run(null);

        assertTrue(PasswordHasher.isHashed(legacyUser.getPasswordHash()));
        assertTrue(PasswordHasher.matches("legacy password", legacyUser.getPasswordHash()));
        verify(userRepository).saveAll(List.of(legacyUser));
    }
}
