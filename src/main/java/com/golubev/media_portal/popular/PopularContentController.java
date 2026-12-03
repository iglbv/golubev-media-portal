package com.golubev.media_portal.popular;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/popular")
@Validated
public class PopularContentController {
    private final ViewStatisticsService viewStatistics;

    public PopularContentController(ViewStatisticsService viewStatistics) {
        this.viewStatistics = viewStatistics;
    }

    @GetMapping
    public List<PopularContentResponse> getPopular(
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit
    ) {
        return viewStatistics.getTop(limit);
    }
}
