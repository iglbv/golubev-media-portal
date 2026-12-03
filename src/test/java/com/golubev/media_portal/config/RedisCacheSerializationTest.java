package com.golubev.media_portal.config;

import com.golubev.media_portal.article.ArticleResponse;
import com.golubev.media_portal.podcast.EpisodeResponse;
import com.golubev.media_portal.podcast.PodcastResponse;
import com.golubev.media_portal.video.VideoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisCacheSerializationTest {
    private final JdkSerializationRedisSerializer serializer = new JdkSerializationRedisSerializer();

    @Test
    void cachedContentResponsesCanBeSerialized() {
        ArticleResponse article = new ArticleResponse(1L, "Title", "Text", "Author",
                LocalDateTime.of(2026, 12, 3, 10, 0));
        VideoResponse video = new VideoResponse(2L, "Video", "https://example.com/video", 60);
        PodcastResponse podcast = new PodcastResponse(3L, "Podcast",
                List.of(new EpisodeResponse(4L, 1, "Episode", "https://example.com/audio", 120)));

        assertEquals(article, roundTrip(article));
        assertEquals(video, roundTrip(video));
        assertEquals(podcast, roundTrip(podcast));
    }

    private Object roundTrip(Object value) {
        return serializer.deserialize(serializer.serialize(value));
    }
}
