package Lab04.LamTanPhat.spring.config;

import Lab04.LamTanPhat.spring.entities.Role;
import Lab04.LamTanPhat.spring.entities.User;
import Lab04.LamTanPhat.spring.repositories.RoleRepository;
import Lab04.LamTanPhat.spring.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class DatabaseInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Tạo Role nếu chưa có
            Role adminRole = roleRepository.findByName("ADMIN");
            if (adminRole == null) {
                adminRole = new Role("ADMIN");
                roleRepository.save(adminRole);
            }

            Role userRole = roleRepository.findByName("USER");
            if (userRole == null) {
                userRole = new Role("USER");
                roleRepository.save(userRole);
            }

            // 2. Tạo tài khoản Admin mặc định nếu chưa có
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("123456")); // Pass: 123456
                admin.setEmail("admin@gmail.com");
                admin.setFullName("Admin Cute");
                admin.setProvider(User.Provider.LOCAL);

                Set<Role> roles = new HashSet<>();
                roles.add(adminRole);
                admin.setRoles(roles);

                userRepository.save(admin);
                System.out.println("✅ Đã tạo tài khoản Admin: admin / 123456");
            }
        };
    }
}