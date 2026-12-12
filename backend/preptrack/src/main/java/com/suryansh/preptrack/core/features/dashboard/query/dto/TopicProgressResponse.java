package com.suryansh.preptrack.core.features.dashboard.query.dto;

import java.math.BigDecimal;
import java.util.List;

public record TopicProgressResponse(
        List<TopicData> topics
) {
    public record TopicData(
            String topic,
            long total,
            long attempted,
            long solved,
            BigDecimal accuracy
    ) {}
}
