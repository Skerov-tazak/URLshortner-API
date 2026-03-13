package io.urls.clicks;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClicksController.class)
public class ClicksControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClicksService clicksService;

    private Clicks clicks;
    private Map<Integer, Integer> activityMap;

    @BeforeEach
    void setUp() {
        clicks = Clicks.builder()
                .id(1)
                .shortUrl("abc12")
                .clickedAt(LocalDateTime.now())
                .build();

        activityMap = new HashMap<>();
        for (int i = 0; i < 24; i++) {
            activityMap.put(i, i % 5); // Some sample data
        }
    }

    @Test
    @WithMockUser
    void getAllClicks_shouldReturnAllClicks() throws Exception {
        // Arrange
        when(clicksService.streamAllClicks()).thenReturn(Stream.of(clicks));

        // Act & Assert
        mockMvc.perform(get("/clicks")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(clicks.getId())))
                .andExpect(jsonPath("$[0].shortUrl", is(clicks.getShortUrl())));

        verify(clicksService).streamAllClicks();
    }

    @Test
    @WithMockUser
    void getTotalClicksCount_shouldReturnCount() throws Exception {
        // Arrange
        when(clicksService.getTotalClicksCount()).thenReturn(10L);

        // Act & Assert
        mockMvc.perform(get("/clicks/total")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("10"));

        verify(clicksService).getTotalClicksCount();
    }

    @Test
    @WithMockUser
    void getLastDayActivity_withoutShortUrl_shouldReturnActivityForAllClicks() throws Exception {
        // Arrange
        when(clicksService.getLastDayActivity(null)).thenReturn(activityMap);

        // Act & Assert
        mockMvc.perform(get("/clicks/total/activity")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.0", is(0)))
                .andExpect(jsonPath("$.1", is(1)));

        verify(clicksService).getLastDayActivity(null);
    }

    @Test
    @WithMockUser
    void getLastDayActivity_withShortUrl_shouldReturnActivityForSpecificShortUrl() throws Exception {
        // Arrange
        String shortUrl = "abc12";
        when(clicksService.getLastDayActivity(shortUrl)).thenReturn(activityMap);

        // Act & Assert
        mockMvc.perform(get("/clicks/total/activity")
                .param("shortUrl", shortUrl)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.0", is(0)))
                .andExpect(jsonPath("$.1", is(1)));

        verify(clicksService).getLastDayActivity(shortUrl);
    }
}
