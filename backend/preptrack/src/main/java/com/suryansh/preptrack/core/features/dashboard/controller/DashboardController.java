package com.suryansh.preptrack.core.features.dashboard.controller;

import com.suryansh.preptrack.core.features.dashboard.query.dto.DashboardProgressResponse;
import com.suryansh.preptrack.core.features.dashboard.query.dto.DashboardResponse;
import com.suryansh.preptrack.core.features.dashboard.query.dto.TopicProgressResponse;
import com.suryansh.preptrack.core.features.dashboard.query.dto.DashboardActivityItem;
import com.suryansh.preptrack.core.features.dashboard.query.getDashboard.GetDashboardQuery;
import com.suryansh.preptrack.core.features.dashboard.query.getProgress.GetProgressQuery;
import com.suryansh.preptrack.core.features.dashboard.query.getTopicProgress.GetTopicProgressQuery;
import com.suryansh.preptrack.core.features.dashboard.query.getActivityTimeline.GetActivityTimelineQuery;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final GetDashboardQuery getDashboardQuery;
    private final GetProgressQuery getProgressQuery;
    private final GetTopicProgressQuery getTopicProgressQuery;
    private final GetActivityTimelineQuery getActivityTimelineQuery;

    @GetMapping
    public DashboardResponse getDashboardResponse(){
        return getDashboardQuery.handle();
    }
    
    @GetMapping("/progress")
    public DashboardProgressResponse getDashboardProgress(@RequestParam DashboardProgressResponse.ProgressPeriod period){
        return getProgressQuery.handle(period);
    }

    @GetMapping("/topics")
    public TopicProgressResponse getTopicProgressResponse() {
        return getTopicProgressQuery.handle();
    }

    @GetMapping("/activity")
    public PageResponse<DashboardActivityItem> getActivityTimeline(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return getActivityTimelineQuery.handle(page, size);
    }
}
