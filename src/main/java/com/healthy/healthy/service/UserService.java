package com.healthy.healthy.service;

import com.healthy.healthy.model.User;
import com.healthy.healthy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Logika Register
    public User registerUser(User user) {
        return userRepository.save(user);
    }

    // Logika Login
    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            return userOpt.get(); // Berhasil login
        }
        return null; // Gagal
    }
}