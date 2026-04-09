package com.shieldhealthy.service;

import com.shieldhealthy.model.BloodType;
import com.shieldhealthy.model.Role;
import com.shieldhealthy.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void testSuccessfulRegistration() {
        User user = userService.register("John Doe", "john.doe@example.com", "password123", "08123456789");
        assertNotNull(user);
        assertNotNull(user.getId());
        assertEquals("John Doe", user.getFullName());
        assertEquals("john.doe@example.com", user.getEmail());
        assertEquals(Role.PATIENT, user.getRole());
    }

    @Test
    void testDuplicateEmailRegistrationFails() {
        userService.register("Alice", "alice@example.com", "password123", "08111111111");
        assertThrows(IllegalArgumentException.class, () ->
                userService.register("Alice2", "alice@example.com", "password456", "08222222222")
        );
    }

    @Test
    void testSuccessfulLogin() {
        userService.register("Bob Smith", "bob.smith@example.com", "mypassword", "08999999999");
        Optional<User> result = userService.login("bob.smith@example.com", "mypassword");
        assertTrue(result.isPresent());
        assertEquals("Bob Smith", result.get().getFullName());
    }

    @Test
    void testWrongPasswordLoginFails() {
        userService.register("Carol", "carol@example.com", "correctpassword", "08000000000");
        Optional<User> result = userService.login("carol@example.com", "wrongpassword");
        assertFalse(result.isPresent());
    }

    @Test
    void testProfileUpdate() {
        User user = userService.register("Dave", "dave@example.com", "password", "0800000000");
        User updated = userService.updateProfile(user.getId(), "Dave Updated", "08123456789", BloodType.A, "Peanuts");
        assertEquals("Dave Updated", updated.getFullName());
        assertEquals("08123456789", updated.getPhone());
        assertEquals(BloodType.A, updated.getBloodType());
        assertEquals("Peanuts", updated.getAllergies());
    }

    @Test
    void testChangePasswordSucceeds() {
        User user = userService.register("Eve", "eve@example.com", "oldpassword", "08111000000");
        // Should not throw
        assertDoesNotThrow(() -> userService.changePassword(user.getId(), "oldpassword", "newpassword"));
        // New password must work
        Optional<User> result = userService.login("eve@example.com", "newpassword");
        assertTrue(result.isPresent());
    }

    @Test
    void testChangePasswordWithWrongOldPasswordFails() {
        User user = userService.register("Frank", "frank@example.com", "mypassword", "08222000000");
        assertThrows(IllegalArgumentException.class, () ->
                userService.changePassword(user.getId(), "wrongoldpassword", "newpassword")
        );
        // Original password still works
        Optional<User> result = userService.login("frank@example.com", "mypassword");
        assertTrue(result.isPresent());
    }
}
