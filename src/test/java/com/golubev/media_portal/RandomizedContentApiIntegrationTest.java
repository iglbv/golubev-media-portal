package com.golubev.media_portal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.golubev.media_portal.article.ArticleRepository;
import com.golubev.media_portal.podcast.PodcastRepository;
import com.golubev.media_portal.video.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.golubev.media_portal.popular.ViewStatisticsService;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RandomizedContentApiIntegrationTest {
    private static final String LATIN = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String CYRILLIC = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя";
    private static final String VIDEO_URL_PREFIX = "https://example.com/";
    private static final String AUDIO_URL_PREFIX = "https://example.com/audio/";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ArticleRepository articleRepository;
    @Autowired
    private VideoRepository videoRepository;
    @Autowired
    private PodcastRepository podcastRepository;
    @MockitoBean
    private ViewStatisticsService viewStatisticsService;

    @BeforeEach
    void clearContent() {
        podcastRepository.deleteAll();
        videoRepository.deleteAll();
        articleRepository.deleteAll();
    }

    @Test
    void articlesSupportCrudWithLatinAndCyrillicMockData() throws Exception {
        for (String alphabet : new String[]{LATIN, CYRILLIC}) {
            String title = randomString(alphabet, 1, 255);
            String text = randomString(alphabet, 1, 1000);
            String author = randomString(alphabet, 1, 255);
            String request = articleJson(title, text, author);

            String created = mockMvc.perform(post("/api/articles")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.title").value(title))
                    .andReturn().getResponse().getContentAsString();
            long id = objectMapper.readTree(created).get("id").asLong();

            mockMvc.perform(get("/api/articles"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(id));
            mockMvc.perform(get("/api/articles/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.text").value(text))
                    .andExpect(jsonPath("$.author").value(author));

            String updatedTitle = randomString(alphabet, 1, 255);
            mockMvc.perform(put("/api/articles/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(articleJson(updatedTitle, text, author)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value(updatedTitle));

            mockMvc.perform(delete("/api/articles/{id}", id))
                    .andExpect(status().isNoContent());
            mockMvc.perform(get("/api/articles/{id}", id))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    void videosSupportCrudWithLatinAndCyrillicMockData() throws Exception {
        for (String alphabet : new String[]{LATIN, CYRILLIC}) {
            String title = randomString(alphabet, 1, 255);
            String url = randomUrl(alphabet, VIDEO_URL_PREFIX);
            String request = videoJson(title, url);

            String created = mockMvc.perform(post("/api/videos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.title").value(title))
                    .andReturn().getResponse().getContentAsString();
            long id = objectMapper.readTree(created).get("id").asLong();

            mockMvc.perform(get("/api/videos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(id));
            mockMvc.perform(get("/api/videos/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.url").value(url));

            String updatedTitle = randomString(alphabet, 1, 255);
            mockMvc.perform(put("/api/videos/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(videoJson(updatedTitle, url)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value(updatedTitle));

            mockMvc.perform(delete("/api/videos/{id}", id))
                    .andExpect(status().isNoContent());
            mockMvc.perform(get("/api/videos/{id}", id))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    void podcastsSupportCrudWithLatinAndCyrillicMockData() throws Exception {
        for (String alphabet : new String[]{LATIN, CYRILLIC}) {
            int episodeNumber = ThreadLocalRandom.current().nextInt(1, 10001);
            String title = randomString(alphabet, 1, 255);
            String episodeTitle = randomString(alphabet, 1, 255);
            String audioUrl = randomUrl(alphabet, AUDIO_URL_PREFIX);
            String request = podcastJson(title, episodeNumber, episodeTitle, audioUrl);

            String created = mockMvc.perform(post("/api/podcasts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.title").value(title))
                    .andExpect(jsonPath("$.episodes[0].title").value(episodeTitle))
                    .andReturn().getResponse().getContentAsString();
            long id = objectMapper.readTree(created).get("id").asLong();

            mockMvc.perform(get("/api/podcasts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(id));
            mockMvc.perform(get("/api/podcasts/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.episodes[0].audioUrl").value(audioUrl));

            String updatedTitle = randomString(alphabet, 1, 255);
            String updatedEpisodeTitle = randomString(alphabet, 1, 255);
            mockMvc.perform(put("/api/podcasts/{id}", id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(podcastJson(updatedTitle, episodeNumber, updatedEpisodeTitle, audioUrl)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value(updatedTitle))
                    .andExpect(jsonPath("$.episodes[0].title").value(updatedEpisodeTitle));

            mockMvc.perform(delete("/api/podcasts/{id}", id))
                    .andExpect(status().isNoContent());
            mockMvc.perform(get("/api/podcasts/{id}", id))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    void popularEndpointRejectsOutOfRangeLimit() throws Exception {
        mockMvc.perform(get("/api/popular").param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    private String articleJson(String title, String text, String author) throws Exception {
        return objectMapper.writeValueAsString(new ArticlePayload(
                title, text, author, LocalDateTime.now().withNano(0)));
    }

    private String videoJson(String title, String url) throws Exception {
        int durationSeconds = ThreadLocalRandom.current().nextInt(1, 7201);
        return objectMapper.writeValueAsString(new VideoPayload(title, url, durationSeconds));
    }

    private String podcastJson(String title, int episodeNumber, String episodeTitle, String audioUrl)
            throws Exception {
        int durationSeconds = ThreadLocalRandom.current().nextInt(1, 7201);
        return objectMapper.writeValueAsString(new PodcastPayload(title, new EpisodePayload[]{
                new EpisodePayload(episodeNumber, episodeTitle, audioUrl, durationSeconds)
        }));
    }

    private String randomUrl(String alphabet, String prefix) {
        return prefix + randomString(alphabet, 1, 2048 - prefix.length());
    }

    private String randomString(String alphabet, int minLength, int maxLength) {
        int length = ThreadLocalRandom.current().nextInt(minLength, maxLength + 1);
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            value.append(alphabet.charAt(ThreadLocalRandom.current().nextInt(alphabet.length())));
        }
        return value.toString();
    }

    private record ArticlePayload(String title, String text, String author, LocalDateTime publishedAt) {}

    private record VideoPayload(String title, String url, int durationSeconds) {}

    private record PodcastPayload(String title, EpisodePayload[] episodes) {}

    private record EpisodePayload(int episodeNumber, String title, String audioUrl, int durationSeconds) {}
}
