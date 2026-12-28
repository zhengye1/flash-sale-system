package io.github.zhengye1.flashsale.auth;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.zhengye1.flashsale.TestcontainersConfiguration;
import io.github.zhengye1.flashsale.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminUserTests {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    TokenService tokenService;

    private static final String ACCESS_DENIED_DETAIL = "You don't have permission to perform this operation";

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.save(new User("alice", new BCryptPasswordEncoder().encode("Passw0rd!"), Role.USER));
        userRepository.save(new User("admin", new BCryptPasswordEncoder().encode("Passw0rd!"), Role.ADMIN));
    }

    @Test
    void getAdminUsersReturns200ForAdmin() throws Exception {
        // Arrange
        String token = tokenService.issue("admin", Role.ADMIN.name());

        // Act + Assert
        mockMvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].username", containsInAnyOrder("alice", "admin")))
                .andExpect(jsonPath("$[?(@.username == 'alice')].role", contains("USER")))
                .andExpect(jsonPath("$[?(@.username == 'admin')].role", contains("ADMIN")))
                .andExpect(jsonPath("$[*].id", everyItem(notNullValue())))
                .andExpect(jsonPath("$[*].passwordHash").doesNotExist());
    }

    @Test
    void getAdminUsersReturns403ForUser() throws Exception {
        // Arrange
        String token = tokenService.issue("alice", Role.USER.name());

        // Act + Assert
        mockMvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value(ACCESS_DENIED_DETAIL));
    }

    @Test
    void postAdminUsersReturns403ForUser() throws Exception {
        // Arrange
        String token = tokenService.issue("alice", Role.USER.name());

        // Act + Assert
        mockMvc.perform(post("/api/admin/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.detail").value(ACCESS_DENIED_DETAIL));
    }

    @Test
    void getAdminUsersReturns401WithoutToken() throws Exception {
        // Act + Assert
        mockMvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
    }
}
