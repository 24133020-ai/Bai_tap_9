package vn.iotstar;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@SpringBootApplication
public class Springboot19Application {

    public static void main(String[] args) {
        SpringApplication.run(Springboot19Application.class, args);
    }

    /** Dữ liệu mẫu: user01 / admin01, mật khẩu 123456. */
    @Bean
    CommandLineRunner init(RoleRepository roleRepository, UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        return args -> {
            Role userRole = role(roleRepository, "ROLE_USER");
            Role adminRole = role(roleRepository, "ROLE_ADMIN");
            create(userRepository, passwordEncoder, "user01", "Nguyễn Hữu Trung", userRole);
            create(userRepository, passwordEncoder, "admin01", "Quản Trị Viên", adminRole);
        };
    }

    private Role role(RoleRepository repository, String name) {
        return repository.findByName(name)
                .orElseGet(() -> repository.save(Role.builder().name(name).build()));
    }

    private void create(UserRepository repository, PasswordEncoder encoder,
                        String username, String fullName, Role role) {
        if (repository.findByUsername(username).isPresent()) return;
        repository.save(User.builder()
                .username(username)
                .email(username + "@gmail.com")
                .password(encoder.encode("123456"))
                .fullName(fullName)
                .images("/images/user.png")
                .role(role)
                .enabled(true)
                .build());
    }
}
