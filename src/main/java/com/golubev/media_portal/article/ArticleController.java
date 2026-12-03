package com.golubev.media_portal.article;

import com.golubev.media_portal.popular.ContentType;
import com.golubev.media_portal.popular.ViewStatisticsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    private final ArticleService service;
    private final ViewStatisticsService viewStatistics;

    public ArticleController(ArticleService service, ViewStatisticsService viewStatistics) {
        this.service = service;
        this.viewStatistics = viewStatistics;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<ArticleResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable Long id) {
        ArticleResponse article = service.get(id);
        viewStatistics.recordView(ContentType.ARTICLE, id);
        return article;
    }

    @PutMapping("/{id}")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
