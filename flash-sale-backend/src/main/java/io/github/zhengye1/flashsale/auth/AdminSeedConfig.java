package io.github.zhengye1.flashsale.auth;

import jakarta.validation.Validator;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@EnableConfigurationProperties(AdminProperties.class)
class AdminSeedConfig {
    @Bean
    AdminSeeder adminSeeder(
            AdminProperties properties,
            Validator validator,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return new AdminSeeder(properties, validator, userRepository, passwordEncoder);
    }

    @Bean
    ApplicationRunner seedAdmin(AdminSeeder seeder) {
        return args -> seeder.seed();
    }
}
