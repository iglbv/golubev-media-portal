package com.golubev.media_portal.demo;

import com.golubev.media_portal.article.Article;
import com.golubev.media_portal.article.ArticleRepository;
import com.golubev.media_portal.podcast.Podcast;
import com.golubev.media_portal.podcast.PodcastEpisode;
import com.golubev.media_portal.podcast.PodcastRepository;
import com.golubev.media_portal.video.Video;
import com.golubev.media_portal.video.VideoRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Component
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String LATIN = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String CYRILLIC = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя";
    private static final String[] ALPHABETS = {LATIN, CYRILLIC, LATIN + CYRILLIC};
    private static final String VIDEO_URL_PREFIX = "https://example.com/video/";
    private static final String AUDIO_URL_PREFIX = "https://example.com/audio/";
    private static final int ARTICLE_COUNT = 34;
    private static final int VIDEO_COUNT = 33;
    private static final int PODCAST_COUNT = 33;

    private final ArticleRepository articleRepository;
    private final VideoRepository videoRepository;
    private final PodcastRepository podcastRepository;

    public DemoDataSeeder(
            ArticleRepository articleRepository,
            VideoRepository videoRepository,
            PodcastRepository podcastRepository
    ) {
        this.articleRepository = articleRepository;
        this.videoRepository = videoRepository;
        this.podcastRepository = podcastRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedArticles();
        seedVideos();
        seedPodcasts();
        logger.info("Added {} demo articles, {} videos, and {} podcasts.",
                ARTICLE_COUNT, VIDEO_COUNT, PODCAST_COUNT);
    }

    private void seedArticles() {
        for (int i = 0; i < ARTICLE_COUNT; i++) {
            articleRepository.save(createArticle(alphabetFor(i)));
        }
    }

    private void seedVideos() {
        for (int i = 0; i < VIDEO_COUNT; i++) {
            videoRepository.save(createVideo(alphabetFor(i)));
        }
    }

    private void seedPodcasts() {
        for (int i = 0; i < PODCAST_COUNT; i++) {
            podcastRepository.save(createPodcast(alphabetFor(i)));
        }
    }

    private String alphabetFor(int index) {
        return ALPHABETS[index % ALPHABETS.length];
    }

    private Article createArticle(String alphabet) {
        Article article = new Article();
        article.setTitle(randomString(alphabet, 10, 255));
        article.setText(randomString(alphabet, 100, 2000));
        article.setAuthor(randomString(alphabet, 5, 80));
        article.setPublishedAt(LocalDateTime.now().withNano(0));
        return article;
    }

    private Video createVideo(String alphabet) {
        Video video = new Video();
        video.setTitle(randomString(alphabet, 10, 255));
        video.setUrl(VIDEO_URL_PREFIX + randomString(alphabet, 10, 160));
        video.setDurationSeconds(randomInt(1, 7200));
        return video;
    }

    private Podcast createPodcast(String alphabet) {
        Podcast podcast = new Podcast();
        podcast.setTitle(randomString(alphabet, 10, 255));

        int episodeCount = randomInt(2, 5);
        for (int episodeNumber = 1; episodeNumber <= episodeCount; episodeNumber++) {
            PodcastEpisode episode = new PodcastEpisode();
            episode.setEpisodeNumber(episodeNumber);
            episode.setTitle(randomString(alphabet, 10, 255));
            episode.setAudioUrl(AUDIO_URL_PREFIX + randomString(alphabet, 10, 160));
            episode.setDurationSeconds(randomInt(1, 7200));
            podcast.addEpisode(episode);
        }
        return podcast;
    }

    private String randomString(String alphabet, int minLength, int maxLength) {
        int length = randomInt(minLength, maxLength);
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            value.append(alphabet.charAt(ThreadLocalRandom.current().nextInt(alphabet.length())));
        }
        return value.toString();
    }

    private int randomInt(int minValue, int maxValue) {
        return ThreadLocalRandom.current().nextInt(minValue, maxValue + 1);
    }
}
