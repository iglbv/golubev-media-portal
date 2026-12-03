package com.golubev.media_portal.video;

import java.io.Serializable;

public record VideoResponse(Long id, String title, String url, int durationSeconds) implements Serializable {
    public static VideoResponse from(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
