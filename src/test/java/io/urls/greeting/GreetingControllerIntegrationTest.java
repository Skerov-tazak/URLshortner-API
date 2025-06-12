package io.urls.greeting;

import io.urls.DbContextInitializer;
import io.urls.utils.JwtUtils;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = {DbContextInitializer.class})
public class GreetingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void rootEndpoint_shouldReturnGreeting() throws Exception {
        this.mockMvc
                .perform(get("/"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Hello, World!")));
    }

    @Test
    @WithMockUser
    public void greeting_withName_shouldReturnPersonalizedGreeting() throws Exception {
        this.mockMvc
                .perform(get("/greeting").param("name", "TestUser"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Hello, TestUser!")));
    }

    @Test
    @WithMockUser
    public void greeting_withoutName_shouldReturnDefaultGreeting() throws Exception {
        this.mockMvc
                .perform(get("/greeting"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Hello, World!")));
    }

    @Test
    @WithMockUser
    public void greeting_user_shouldReturnGreetingWithEmail() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // Arrange
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("test@example.com");

            // Act & Assert
            this.mockMvc
                    .perform(get("/greeting_user"))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message", is("Hello, test@example.com!")));
        }
    }

    @Test
    public void greeting_withoutAuthentication_shouldDenyAccess() throws Exception {
        this.mockMvc
                .perform(get("/greeting"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void greeting_user_withoutAuthentication_shouldDenyAccess() throws Exception {
        this.mockMvc
                .perform(get("/greeting_user"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }
}
