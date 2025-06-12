package io.urls.clicks;

import io.urls.exception.ResourceNotFoundException;
import io.urls.model.tables.records.ClicksRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClicksServiceTest {

    @Mock
    private ClicksComponent clicksComponent;

    @Mock
    private ClicksMapper clicksMapper;

    @InjectMocks
    private ClicksService clicksService;

    private ClicksRecord clicksRecord;
    private Clicks clicks;

    @BeforeEach
    void setUp() {
        clicksRecord = new ClicksRecord();
        clicksRecord.setId(1);
        clicksRecord.setShortUrl("abc12");
        clicksRecord.setClickedAt(LocalDateTime.now());

        clicks = Clicks.builder()
                .id(1)
                .shortUrl("abc12")
                .clickedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getAllClicks_shouldReturnListOfClicks() {
        // Arrange
        when(clicksComponent.getAllClicks()).thenReturn(Collections.singletonList(clicksRecord));
        when(clicksMapper.fromRecord(clicksRecord)).thenReturn(clicks);

        // Act
        List<Clicks> result = clicksService.getAllClicks();

        // Assert
        assertEquals(1, result.size());
        assertEquals(clicks, result.get(0));
        verify(clicksComponent).getAllClicks();
        verify(clicksMapper).fromRecord(clicksRecord);
    }

    @Test
    void getTotalClicksCount_shouldReturnCorrectCount() {
        // Arrange
        when(clicksComponent.getTotalClicksCount()).thenReturn(5L);

        // Act
        long result = clicksService.getTotalClicksCount();

        // Assert
        assertEquals(5L, result);
        verify(clicksComponent).getTotalClicksCount();
    }

    @Test
    void getClicksByShortUrl_shouldReturnListOfClicks() {
        // Arrange
        String shortUrl = "abc12";
        when(clicksComponent.getClicksByShortUrl(shortUrl)).thenReturn(Collections.singletonList(clicksRecord));
        when(clicksMapper.fromRecord(clicksRecord)).thenReturn(clicks);

        // Act
        List<Clicks> result = clicksService.getClicksByShortUrl(shortUrl);

        // Assert
        assertEquals(1, result.size());
        assertEquals(clicks, result.get(0));
        verify(clicksComponent).getClicksByShortUrl(shortUrl);
        verify(clicksMapper).fromRecord(clicksRecord);
    }

    @Test
    void insertClick_shouldThrowExceptionWhenInsertionFails() {
        // Arrange
        String shortUrl = "abc12";
        when(clicksComponent.insertClick(shortUrl)).thenReturn(0);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> clicksService.insertClick(shortUrl));
        verify(clicksComponent).insertClick(shortUrl);
    }

    @Test
    void insertClick_shouldNotThrowExceptionWhenInsertionSucceeds() {
        // Arrange
        String shortUrl = "abc12";
        when(clicksComponent.insertClick(shortUrl)).thenReturn(1);

        // Act & Assert
        assertDoesNotThrow(() -> clicksService.insertClick(shortUrl));
        verify(clicksComponent).insertClick(shortUrl);
    }

    @Test
    void getLastDayActivity_shouldReturnHourlyClicksCountForAllClicks() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        List<ClicksRecord> records = Collections.singletonList(clicksRecord);
        when(clicksComponent.getAllClicks()).thenReturn(records);

        // Act
        Map<Integer, Integer> result = clicksService.getLastDayActivity(null);

        // Assert
        assertNotNull(result);
        assertEquals(24, result.size());
        verify(clicksComponent).getAllClicks();
    }

    @Test
    void getLastDayActivity_shouldReturnHourlyClicksCountForSpecificShortUrl() {
        // Arrange
        String shortUrl = "abc12";
        List<ClicksRecord> records = Collections.singletonList(clicksRecord);
        when(clicksComponent.getAllClicks()).thenReturn(records);

        // Act
        Map<Integer, Integer> result = clicksService.getLastDayActivity(shortUrl);

        // Assert
        assertNotNull(result);
        assertEquals(24, result.size());
        verify(clicksComponent).getAllClicks();
    }
}
