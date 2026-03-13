package io.urls.users;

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

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = {DbContextInitializer.class})
public class UsersIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser
    public void register_shouldCreateUserWithUniqueIdUsername() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // Arrange
            String email = "newuser@example.com";
            String baseNick = "newuser";
            jwtUtils.when(JwtUtils::currentEmail).thenReturn(email);
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("New");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("User");
            jwtUtils.when(JwtUtils::currentName).thenReturn("New User");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn(baseNick);

            // Act & Assert
            this.mockMvc.perform(post("/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value(email))
                    .andExpect(jsonPath("$.preferredUsername").value(containsString(baseNick + "_")));
        }
    }

    @Test
    @WithMockUser
    public void updateUsername_shouldChangeNickname() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // Arrange
            String email = "update@example.com";
            jwtUtils.when(JwtUtils::currentEmail).thenReturn(email);
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("Update");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("Me");
            jwtUtils.when(JwtUtils::currentName).thenReturn("Update Me");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn("initial");

            // Register first
            this.mockMvc.perform(post("/users")).andExpect(status().isOk());

            // Act: Update to something else
            String newNick = "better_nickname";
            this.mockMvc.perform(put("/users/me/username").param("newUsername", newNick))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.preferredUsername").value(newNick));
        }
    }

    @Test
    @WithMockUser
    public void updateUsername_shouldFailIfTaken() throws Exception {
        try (MockedStatic<JwtUtils> jwtUtils = Mockito.mockStatic(JwtUtils.class)) {
            // 1. Create User A
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("userA@example.com");
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("User");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("A");
            jwtUtils.when(JwtUtils::currentName).thenReturn("User A");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn("usera");
            this.mockMvc.perform(post("/users")).andExpect(status().isOk());

            // 2. Set User A's name explicitly
            String takenName = "absolute_unique_name";
            this.mockMvc.perform(put("/users/me/username").param("newUsername", takenName))
                    .andExpect(status().isOk());

            // 3. Create User B and try to take User A's name
            jwtUtils.when(JwtUtils::currentEmail).thenReturn("userB@example.com");
            jwtUtils.when(JwtUtils::currentGivenName).thenReturn("User");
            jwtUtils.when(JwtUtils::currentSurname).thenReturn("B");
            jwtUtils.when(JwtUtils::currentName).thenReturn("User B");
            jwtUtils.when(JwtUtils::currentPreferredUsername).thenReturn("userb");
            this.mockMvc.perform(post("/users")).andExpect(status().isOk());

            // Act: Try to take takenName
            this.mockMvc.perform(put("/users/me/username").param("newUsername", takenName))
                    .andExpect(status().isBadRequest()); // In this project, ResourceAlreadyReservedException -> 400
        }
    }
}
