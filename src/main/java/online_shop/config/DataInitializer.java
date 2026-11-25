package online_shop.config;
import online_shop.Entity.RoleEntity;
import online_shop.Entity.UserEntity;
import online_shop.reposiroty.RoleRepository;
import online_shop.reposiroty.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;
@Component
public class DataInitializer implements CommandLineRunner {

        private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final PasswordEncoder passwordEncoder;

        public DataInitializer(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
            this.userRepository = userRepository;
            this.roleRepository = roleRepository;
            this.passwordEncoder = passwordEncoder;
        }

        @Override
        public void run(String... args) {
            // ساخت نقش‌ها اگر در دیتابیس نیستند
            createRoleIfNotFound("CUSTOMER");
            createRoleIfNotFound("STAFF");
            RoleEntity adminRole = createRoleIfNotFound("ADMIN");

            // ساخت یک کاربر ادمین پیش‌فرض
            if (!userRepository.existsByUsername("superadmin")) {
                UserEntity admin = new UserEntity();
                admin.setUsername("superadmin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@shop.com");
                admin.setRoles(Set.of(adminRole));

                userRepository.save(admin);
                System.out.println("کاربر ادمین با نام کاربری superadmin و رمز admin123 ساخته شد.");
            }
        }

        private RoleEntity createRoleIfNotFound(String roleName) {
            return roleRepository.findByRoleName(roleName)
                    .orElseGet(() -> {
                        RoleEntity role = new RoleEntity();
                        role.setRoleName(roleName);
                        return roleRepository.save(role);
                    });
        }
    }

