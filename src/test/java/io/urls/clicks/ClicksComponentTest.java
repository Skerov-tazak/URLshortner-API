package io.urls.clicks;

import io.urls.model.tables.records.ClicksRecord;
import org.jooq.DSLContext;
import org.jooq.SelectConditionStep;
import org.jooq.SelectSeekStep1;
import org.jooq.SelectWhereStep;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClicksComponentTest {

	@Mock
	private DSLContext dslContext;

	@Mock
	private SelectWhereStep<ClicksRecord> selectWhereStep;

	@Mock
	private SelectConditionStep<ClicksRecord> selectConditionStep;

	@Mock
	private SelectSeekStep1<ClicksRecord, Integer> selectSeekStep;

	@InjectMocks
	private ClicksComponent clicksComponent;

	private ClicksRecord clicksRecord;

	@BeforeEach
	void setUp() {
		clicksRecord = new ClicksRecord();
		clicksRecord.setId(1);
		clicksRecord.setShortUrl("abc12");
		clicksRecord.setClickedAt(LocalDateTime.now());
	}

	@Test
	void streamAllClicks_shouldReturnStreamOfAllClicks() {
		// Arrange
		when(dslContext.selectFrom(io.urls.model.tables.Clicks.CLICKS)).thenReturn(selectWhereStep);
		when(selectWhereStep.orderBy(io.urls.model.tables.Clicks.CLICKS.ID)).thenReturn(selectSeekStep);
		when(selectSeekStep.fetchStream()).thenReturn(Stream.of(clicksRecord));

		// Act
		Stream<ClicksRecord> result = clicksComponent.streamAllClicks();
		List<ClicksRecord> records = result.toList();

		// Assert
		assertEquals(1, records.size());
		assertEquals(clicksRecord, records.get(0));
		verify(dslContext).selectFrom(io.urls.model.tables.Clicks.CLICKS);
		verify(selectWhereStep).orderBy(io.urls.model.tables.Clicks.CLICKS.ID);
		verify(selectSeekStep).fetchStream();
	}

	@Test
	void getTotalClicksCount_shouldReturnCorrectCount() {
		// Arrange
		org.jooq.SelectSelectStep<org.jooq.Record1<Integer>> selectStep = mock(org.jooq.SelectSelectStep.class);
		org.jooq.SelectJoinStep<org.jooq.Record1<Integer>> joinStep = mock(org.jooq.SelectJoinStep.class);

		when(dslContext.selectCount()).thenReturn(selectStep);
		when(selectStep.from(io.urls.model.tables.Clicks.CLICKS)).thenReturn(joinStep);
		when(joinStep.fetchOne(0, long.class)).thenReturn(5L);

		// Act
		long count = clicksComponent.getTotalClicksCount();

		// Assert
		assertEquals(5L, count);
		verify(dslContext).selectCount();
		verify(selectStep).from(io.urls.model.tables.Clicks.CLICKS);
	}

	@Test
	void streamClicksByShortUrl_shouldReturnClicksForShortUrl() {
		// Arrange
		String shortUrl = "abc12";

		when(dslContext.selectFrom(io.urls.model.tables.Clicks.CLICKS)).thenReturn(selectWhereStep);
		when(selectWhereStep.where(io.urls.model.tables.Clicks.CLICKS.SHORT_URL.eq(shortUrl)))
				.thenReturn(selectConditionStep);
		when(selectConditionStep.orderBy(io.urls.model.tables.Clicks.CLICKS.ID)).thenReturn(selectSeekStep);
		when(selectSeekStep.fetchStream()).thenReturn(Stream.of(clicksRecord));

		// Act
		Stream<ClicksRecord> result = clicksComponent.streamClicksByShortUrl(shortUrl);
		List<ClicksRecord> records = result.toList();

		// Assert
		assertEquals(1, records.size());
		assertEquals(clicksRecord, records.get(0));
		verify(dslContext).selectFrom(io.urls.model.tables.Clicks.CLICKS);
		verify(selectWhereStep).where(io.urls.model.tables.Clicks.CLICKS.SHORT_URL.eq(shortUrl));
		verify(selectConditionStep).orderBy(io.urls.model.tables.Clicks.CLICKS.ID);
		verify(selectSeekStep).fetchStream();
	}

	@Test
	void insertClick_shouldInsertClickAndReturnRowCount() {
		// Arrange
		String shortUrl = "abc12";
		org.jooq.InsertSetStep<ClicksRecord> insertSetStep = mock(org.jooq.InsertSetStep.class);
		org.jooq.InsertSetMoreStep<ClicksRecord> insertSetMoreStep = mock(org.jooq.InsertSetMoreStep.class);

		when(dslContext.insertInto(io.urls.model.tables.Clicks.CLICKS)).thenReturn(insertSetStep);
		when(insertSetStep.set(io.urls.model.tables.Clicks.CLICKS.SHORT_URL, shortUrl)).thenReturn(insertSetMoreStep);
		when(insertSetMoreStep.set(eq(io.urls.model.tables.Clicks.CLICKS.CLICKED_AT), any(LocalDateTime.class))).thenReturn(insertSetMoreStep);
		when(insertSetMoreStep.execute()).thenReturn(1);

		// Act
		int rowsAffected = clicksComponent.insertClick(shortUrl);

		// Assert
		assertEquals(1, rowsAffected);
		verify(dslContext).insertInto(io.urls.model.tables.Clicks.CLICKS);
		verify(insertSetStep).set(io.urls.model.tables.Clicks.CLICKS.SHORT_URL, shortUrl);
	}
}
