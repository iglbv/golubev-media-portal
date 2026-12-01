package com.golubev.media_portal.demo;

import com.golubev.media_portal.article.ArticleRepository;
import com.golubev.media_portal.podcast.PodcastRepository;
import com.golubev.media_portal.video.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "app.demo-data.enabled=true")
@ActiveProfiles("test")
class DemoDataSeederTest {
    @Autowired
    private DemoDataSeeder seeder;
    @Autowired
    private ArticleRepository articleRepository;
    @Autowired
    private VideoRepository videoRepository;
    @Autowired
    private PodcastRepository podcastRepository;

    @BeforeEach
    void clearContent() {
        podcastRepository.deleteAll();
        videoRepository.deleteAll();
        articleRepository.deleteAll();
    }

    @Test
    void addsBilingualRandomizedContentAndAppendsOnRepeatedRuns() throws Exception {
        seeder.run(new DefaultApplicationArguments(new String[0]));

        assertEquals(34, articleRepository.count());
        assertEquals(33, videoRepository.count());
        assertEquals(33, podcastRepository.count());
        assertTrue(articleRepository.findAll().stream().anyMatch(article -> containsLatin(article.getTitle())));
        assertTrue(articleRepository.findAll().stream().anyMatch(article -> containsCyrillic(article.getTitle())));
        assertTrue(videoRepository.findAll().stream().anyMatch(video -> containsLatin(video.getTitle())));
        assertTrue(videoRepository.findAll().stream().anyMatch(video -> containsCyrillic(video.getTitle())));
        assertTrue(podcastRepository.findAll().stream().anyMatch(podcast -> containsLatin(podcast.getTitle())));
        assertTrue(podcastRepository.findAll().stream().anyMatch(podcast -> containsCyrillic(podcast.getTitle())));

        seeder.run(new DefaultApplicationArguments(new String[0]));

        assertEquals(68, articleRepository.count());
        assertEquals(66, videoRepository.count());
        assertEquals(66, podcastRepository.count());
    }

    private boolean containsLatin(String value) {
        return value.chars().anyMatch(character -> character >= 'A' && character <= 'Z'
                || character >= 'a' && character <= 'z');
    }

    private boolean containsCyrillic(String value) {
        return value.chars().anyMatch(character -> character >= 'А' && character <= 'я'
                || character == 'Ё' || character == 'ё');
    }
}
