package vn.iotstar.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
                               @Value("${ADMIN_EMAIL:admin@example.com}") String adminEmail,
                               @Value("${ADMIN_PASSWORD:123456}") String adminPassword) {
        return args -> {
            Role userRole = roles.findByNameIgnoreCase("USER").orElseGet(() -> roles.save(new Role("USER")));
            Role adminRole = roles.findByNameIgnoreCase("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            create(users, encoder, adminEmail.toLowerCase(), "System Administrator", adminPassword, adminRole);
            create(users, encoder, "user@example.com", "Nguyễn Văn A", "123456", userRole);
        };
    }

    private void create(UserRepository users, PasswordEncoder encoder, String email,
                        String fullName, String password, Role role) {
        if (users.existsByEmailIgnoreCase(email)) return;
        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPassword(encoder.encode(password));
        user.setRole(role);
        user.setEnabled(true);
        users.save(user);
    }
}
