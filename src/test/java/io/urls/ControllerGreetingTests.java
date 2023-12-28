package io.urls;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource("classpath:test.properties")
@ContextConfiguration(initializers = {DbContextInitializer.class})
public class ControllerGreetingTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void greetingDefault() throws Exception {
        this.mockMvc
                .perform(get("/"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, World!"));
    }

    @Test
    public void greetingParamNone() throws Exception {
        this.mockMvc
                .perform(get("/greeting"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
                //.andExpect(jsonPath("$.message").value("Hello, World!"));
    }

    @Test
    public void greetingParamName() throws Exception {
        this.mockMvc
                .perform(get("/greeting").param("name", "MIMUW"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
                //.andExpect(jsonPath("$.message").value("Hello, MIMUW!"));
    }

}
