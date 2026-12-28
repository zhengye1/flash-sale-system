package io.github.zhengye1.flashsale.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import io.github.zhengye1.flashsale.TestcontainersConfiguration;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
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

    @Autowired
    JwtDecoder jwtDecoder;

    // U+5BC6 is 3 bytes in UTF-8
    private static final String THREE_BYTE_CHAR = "\u5bc6";

    static Stream<String> missingCredentials() {
        return Stream.of("""
            {"password": "Passw0rd!"}
            """, """
            {"username": "alice"}
            """, """
            {"username":"", "password": "Passw0rd!"}
            """, """
            {"username":"alice", "password": ""}
            """, """
            {"username": null, "password": "passw0rd"}
            """, """
            {"username": "alice", "password": null}
            """, """
            {"username": "   ", "password": "passw0rd"}
            """, """
            {"username": "alice", "password": "   "}
            """);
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
        String responseBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = JsonPath.read(responseBody, "$.accessToken");
        Jwt jwt = jwtDecoder.decode(token);
        assertThat(jwt.getSubject()).isEqualTo("alice");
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
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Invalid username or password."));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("missingCredentials")
    void loginReturns400WhenCredentialMissing(String body) throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginIssuesTokenWithExpectedClaims() throws Exception {
        // Arrange
        String body = """
            {"username": "alice", "password": "Passw0rd!"}
            """;
        // Act
        String responseBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = JsonPath.read(responseBody, "$.accessToken");
        Jwt jwt = jwtDecoder.decode(token);
        assertThat(jwt.getSubject()).isEqualTo("alice");
        assertThat(jwt.getClaimAsString("role")).isEqualTo("USER");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("flash-sale-backend");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofSeconds(3600));
    }

    @ParameterizedTest
    @ValueSource(strings = {"alice", "bob"})
    void loginReturns400WhenPasswordExceeds72Bytes(String username) throws Exception {
        // Arrange
        String password = THREE_BYTE_CHAR.repeat(25); // 75 bytes
        assertThat(password.getBytes(StandardCharsets.UTF_8)).hasSize(75);
        String body = """
            {"username": "%s", "password": "%s"}
            """.formatted(username, password);

        // Act + Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field", hasItem("password")));
    }
}
