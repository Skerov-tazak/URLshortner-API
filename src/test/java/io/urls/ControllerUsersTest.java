package io.urls;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Please note the commented .andExpect... lines, they indicate what should
// be expected if the test configuration ignored authentication.
// Currently all test routes return 401 Unauthorized since these routes are secured.
@SpringBootTest
@AutoConfigureMockMvc()
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = { DbContextInitializer.class })
public class ControllerUsersTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void shouldListAll() throws Exception {
        this.mockMvc
                .perform(get("/users"))
                .andDo(print())
                .andExpect(status().is4xxClientError());
    }

    @Test
    public void shouldReturnEmptyOnBadEmail() throws Exception {
        this.mockMvc
                .perform(get("/users?email=some_mail@incorrect"))
                .andDo(print())
                .andExpect(status().is4xxClientError());
        // .andExpect(content().string("[]"));
    }

    @Test
    public void shouldReturnEmptyOnBadUsername() throws Exception {
        this.mockMvc
                .perform(get("/users?preferredUsername=some_name_that_does_not_exist"))
                .andDo(print())
                .andExpect(status().is4xxClientError());
        // .andExpect(content().string("[]"));
    }

    @Test
    public void shouldErrorOnBadId() throws Exception {
        this.mockMvc
                .perform(get("/users/10000000000"))
                .andDo(print())
                .andExpect(status().is4xxClientError());
    }
}
