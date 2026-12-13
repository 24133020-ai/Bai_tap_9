package vn.iotstar.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

/** Thay cho bước "INSERT INTO roles ..." thủ công trong hướng dẫn, và tạo sẵn 1 ADMIN để đăng nhập. */
@Slf4j
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
                               @Value("${app.admin.username}") String adminUsername,
                               @Value("${app.admin.email}") String adminEmail,
                               @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            roles.findByName("ROLE_USER").orElseGet(() -> roles.save(Role.builder().name("ROLE_USER").build()));
            Role adminRole = roles.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roles.save(Role.builder().name("ROLE_ADMIN").build()));

            if (!users.existsByUsername(adminUsername) && !users.existsByEmail(adminEmail)) {
                users.save(User.builder()
                        .username(adminUsername)
                        .email(adminEmail)
                        .password(encoder.encode(adminPassword))
                        .fullName("Administrator")
                        .enabled(true)
                        .role(adminRole)
                        .build());
                log.info("Đã tạo tài khoản ADMIN: {}", adminUsername);
            }
        };
    }
}
