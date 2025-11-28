package com.studentreport;

import com.studentreport.model.User;
import com.studentreport.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapData implements CommandLineRunner {
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public BootstrapData(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepo.findByUsername("teacher1").isEmpty()) {
            User t = new User();
            t.setUsername("teacher1"); t.setPassword(passwordEncoder.encode("pass123")); t.setRole("TEACHER");
            userRepo.save(t);
        }
        if (userRepo.findByUsername("student1").isEmpty()) {
            User s = new User();
            s.setUsername("student1"); s.setPassword(passwordEncoder.encode("pass123")); s.setRole("STUDENT");
            userRepo.save(s);
        }
        if (userRepo.findByUsername("parent1").isEmpty()) {
            User p = new User();
            p.setUsername("parent1"); p.setPassword(passwordEncoder.encode("pass123")); p.setRole("PARENT");
            userRepo.save(p);
        }
    }
}
