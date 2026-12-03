package com.golubev.media_portal.popular;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ViewStatisticsServiceTest {
    private static final String CURRENT_HOUR_KEY = "media-portal:views:hour:2026120322";

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ZSetOperations<String, String> sortedSets;

    @Test
    void recordsViewsInTheCurrentUtcHourAndSetsExpiry() {
        when(redisTemplate.opsForZSet()).thenReturn(sortedSets);
        ViewStatisticsService service = service();

        service.recordView(ContentType.ARTICLE, 42L);

        verify(sortedSets).incrementScore(CURRENT_HOUR_KEY, "ARTICLE:42", 1);
        verify(redisTemplate).expire(CURRENT_HOUR_KEY, Duration.ofHours(2));
    }

    @Test
    void returnsRankedContentFromRedisSortedSet() {
        when(redisTemplate.opsForZSet()).thenReturn(sortedSets);
        when(sortedSets.reverseRangeWithScores(CURRENT_HOUR_KEY, 0L, 1L))
                .thenReturn(Set.of(new DefaultTypedTuple<>("VIDEO:7", 12.0)));

        List<PopularContentResponse> result = service().getTop(2);

        assertEquals(List.of(new PopularContentResponse("VIDEO", 7L, 12L)), result);
    }

    private ViewStatisticsService service() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-03T22:30:00Z"), ZoneOffset.UTC);
        return new ViewStatisticsService(redisTemplate, clock);
    }
}
