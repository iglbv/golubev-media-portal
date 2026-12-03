package com.golubev.media_portal.video;

import com.golubev.media_portal.popular.ContentType;
import com.golubev.media_portal.popular.ViewStatisticsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {
    private final VideoService service;
    private final ViewStatisticsService viewStatistics;

    public VideoController(VideoService service, ViewStatisticsService viewStatistics) {
        this.service = service;
        this.viewStatistics = viewStatistics;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VideoResponse create(@Valid @RequestBody VideoRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<VideoResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public VideoResponse get(@PathVariable Long id) {
        VideoResponse video = service.get(id);
        viewStatistics.recordView(ContentType.VIDEO, id);
        return video;
    }

    @PutMapping("/{id}")
    public VideoResponse update(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
