package com.golubev.media_portal.popular;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Service
public class ViewStatisticsService {
    private static final String KEY_PREFIX = "media-portal:views:hour:";
    private static final Duration KEY_TTL = Duration.ofHours(2);
    private static final DateTimeFormatter HOUR_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHH").withZone(ZoneOffset.UTC);

    private final StringRedisTemplate redisTemplate;
    private final Clock clock;

    public ViewStatisticsService(StringRedisTemplate redisTemplate, Clock clock) {
        this.redisTemplate = redisTemplate;
        this.clock = clock;
    }

    public void recordView(ContentType contentType, Long contentId) {
        String member = contentType.name() + ":" + contentId;
        String key = currentHourKey();
        redisTemplate.opsForZSet().incrementScore(key, member, 1);
        redisTemplate.expire(key, KEY_TTL);
    }

    public List<PopularContentResponse> getTop(int limit) {
        String key = currentHourKey();
        Set<ZSetOperations.TypedTuple<String>> rankedItems =
                redisTemplate.opsForZSet().reverseRangeWithScores(key, 0, limit - 1L);
        if (rankedItems == null || rankedItems.isEmpty()) {
            return List.of();
        }

        return rankedItems.stream()
                .map(this::toResponse)
                .toList();
    }

    private String currentHourKey() {
        return KEY_PREFIX + HOUR_FORMAT.format(clock.instant());
    }

    private PopularContentResponse toResponse(ZSetOperations.TypedTuple<String> item) {
        String member = item.getValue();
        Double score = item.getScore();
        if (member == null || score == null) {
            throw new IllegalStateException("Redis returned an invalid popular-content entry");
        }

        int separator = member.indexOf(':');
        if (separator <= 0 || separator == member.length() - 1) {
            throw new IllegalStateException("Redis returned an invalid popular-content member");
        }

        ContentType contentType;
        long contentId;
        try {
            contentType = ContentType.valueOf(member.substring(0, separator));
            contentId = Long.parseLong(member.substring(separator + 1));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Redis returned an invalid popular-content member", exception);
        }

        return new PopularContentResponse(contentType.name(), contentId, score.longValue());
    }
}
