package com.suryansh.preptrack.core.features.dashboard.query.getTopicProgress;

import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import com.suryansh.preptrack.core.features.attempt.domain.repository.AttemptRepository;
import com.suryansh.preptrack.core.features.dashboard.query.dto.TopicProgressResponse;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class GetTopicProgressQuery {
    private final CurrentUserService currentUserService;
    private final CatalogProblemRepository catalogProblemRepository;
    private final AttemptRepository attemptRepository;

    public GetTopicProgressQuery(CurrentUserService currentUserService, CatalogProblemRepository catalogProblemRepository, AttemptRepository attemptRepository) {
        this.currentUserService = currentUserService;
        this.catalogProblemRepository = catalogProblemRepository;
        this.attemptRepository = attemptRepository;
    }

    public TopicProgressResponse handle() {
        Integer userId = currentUserService.getUserId();

        // 1. Get total problems per topic
        List<Object[]> totalCountsRaw = catalogProblemRepository.countProblemsByTopic();
        Map<String, Long> totalPerTopic = new HashMap<>();
        for (Object[] row : totalCountsRaw) {
            String topic = (String) row[0];
            Long total = ((Number) row[1]).longValue();
            totalPerTopic.put(topic, total);
        }

        // 2. Get user's attempts per topic
        List<Object[]> attemptResults = attemptRepository.findAttemptedProblemsWithResult(userId);

        // We need to group by Topic -> Unique Attempted Problem IDs, and Unique Solved Problem IDs
        Map<String, Set<Integer>> attemptedPerTopic = new HashMap<>();
        Map<String, Set<Integer>> solvedPerTopic = new HashMap<>();

        for (Object[] row : attemptResults) {
            String topic = (String) row[0];
            Integer problemId = (Integer) row[1];
            Attempt.RESULT result = (Attempt.RESULT) row[2];

            attemptedPerTopic.computeIfAbsent(topic, k -> new HashSet<>()).add(problemId);

            if (result == Attempt.RESULT.SOLVED) {
                solvedPerTopic.computeIfAbsent(topic, k -> new HashSet<>()).add(problemId);
            }
        }

        // 3. Combine them into the response
        List<TopicProgressResponse.TopicData> topicDataList = new ArrayList<>();

        for (Map.Entry<String, Long> entry : totalPerTopic.entrySet()) {
            String topic = entry.getKey();
            long total = entry.getValue();

            long attempted = attemptedPerTopic.containsKey(topic) ? attemptedPerTopic.get(topic).size() : 0;
            long solved = solvedPerTopic.containsKey(topic) ? solvedPerTopic.get(topic).size() : 0;

            BigDecimal accuracy = BigDecimal.ZERO;
            if (attempted > 0) {
                accuracy = BigDecimal.valueOf((double) solved / attempted * 100.0)
                        .setScale(2, RoundingMode.HALF_UP);
            }

            topicDataList.add(new TopicProgressResponse.TopicData(topic, total, attempted, solved, accuracy));
        }

        // Optional: Sort alphabetically or by highest solved count
        topicDataList.sort((a, b) -> Long.compare(b.solved(), a.solved()));

        return new TopicProgressResponse(topicDataList);
    }
}
