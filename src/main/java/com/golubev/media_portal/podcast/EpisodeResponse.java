package com.golubev.media_portal.podcast;

import java.io.Serializable;

public record EpisodeResponse(Long id, int episodeNumber, String title, String audioUrl, int durationSeconds)
        implements Serializable {
    public static EpisodeResponse from(PodcastEpisode episode) {
        return new EpisodeResponse(episode.getId(), episode.getEpisodeNumber(), episode.getTitle(),
                episode.getAudioUrl(), episode.getDurationSeconds());
    }
}
