package com.healthy.healthy;

import com.healthy.healthy.model.User;
import com.healthy.healthy.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        // Cek kalau database masih kosong, kita isi user tes
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("riezky");
            admin.setPassword("123");
            admin.setFullName("Moch Riezky");
            admin.setRole("ADMIN");
            userRepository.save(admin);
            
            User doctor = new User();
            doctor.setUsername("dokter1");
            doctor.setPassword("123");
            doctor.setFullName("Dr. Strange");
            doctor.setRole("DOCTOR");
            userRepository.save(doctor);

            System.out.println(">>> DATA TEST BERHASIL DI-INSTALL! <<<");
        }
    }
}