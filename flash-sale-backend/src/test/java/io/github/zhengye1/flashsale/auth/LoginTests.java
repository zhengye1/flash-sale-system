package io.github.zhengye1.flashsale.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.zhengye1.flashsale.TestcontainersConfiguration;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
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
class LoginTests {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    static Stream<String> missingCredentials() {
        return Stream.of(
                """
                {"password": "Passw0rd!"}
                """,
                """
                {"username": "alice"}
                """,
                """
                {"username":"", "password": "Passw0rd!"}
                """,
                """
                {"username":"alice", "password": ""}
                """,
                """
                {"username": null, "password": "passw0rd"}
                """,
                """
                {"username": "alice", "password": null}
                """,
                """
                {"username": "   ", "password": "passw0rd"}
                """,
                """
                {"username": "alice", "password": "   "}
                """
        );
    }

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        userRepository.save(new User("alice", new BCryptPasswordEncoder().encode("Passw0rd!"), Role.USER));
    }


    @Test
    void loginReturnsTokenWhenCredentialsValid() throws Exception {
        // Arrange
        String body = """
            {"username": "alice", "password": "Passw0rd!"}
            """;
        // Act + Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600));
    }

    @Test
    void loginSucceedsWhenUsernameCaseDiffers() throws Exception {
        // Arrange
        String body = """
            {"username": "ALICE", "password": "Passw0rd!"}
            """;
        // Act + Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
    }

    @ParameterizedTest
    @CsvSource({"bob, Passw0rd!", "alice, wrong"})
    void loginReturns401WhenCredentialsWrong(String username, String password) throws Exception {
        // Arrange
        String body = """
            {"username": "%s", "password": "%s"}
            """.formatted(username, password);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("missingCredentials")
    void loginReturns400WhenCredentialMissing(String body) throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }
}
