package com.suryansh.preptrack.core.features.ai.service;

import com.suryansh.preptrack.core.features.ai.query.dto.AttemptEvaluationResult;
import com.suryansh.preptrack.core.features.attempt.domain.Attempt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SpringAiAttemptEvaluator implements AttemptEvaluator {
    private static final Logger log = LoggerFactory.getLogger(SpringAiAttemptEvaluator.class);

    private final Resource promptTemplate;

    public SpringAiAttemptEvaluator(
            @Value("classpath:prompts/evaluate-attempt.st") Resource promptTemplate
    ) {
        this.promptTemplate = promptTemplate;
    }

    @Override
    public EvaluationOutput evaluate(Attempt attempt, String baseUrl, String apiKey, String model) {
        long startNanos = System.nanoTime();

        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .build();

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model(model)
                        .temperature(0.2)
                        .build())
                .build();

        ChatClient chatClient = ChatClient.create(chatModel);
        BeanOutputConverter<AttemptEvaluationResult> converter =
                new BeanOutputConverter<>(AttemptEvaluationResult.class);

        Map<String, Object> variables = Map.of(
                "problemTitle", attempt.getProblem().getTitle(),
                "topic", attempt.getProblem().getTopic(),
                "difficulty", attempt.getProblem().getDifficulty().name(),
                "language", attempt.getLanguage(),
                "result", attempt.getResult().name(),
                "approachNotes", safeText(attempt.getApproachNotes(), "(none provided)"),
                "solutionCode", safeText(attempt.getSolutionCode(), "(no code provided)")
        );

        ChatResponse response = chatClient.prompt()
                .user(u -> {
                    u.text(promptTemplate);
                    variables.forEach(u::param);
                })
                .system(converter.getFormat())
                .call()
                .chatResponse();

        long latencyMs = (System.nanoTime() - startNanos) / 1_000_000;
        String content = response != null && response.getResult() != null
                ? response.getResult().getOutput().getText()
                : null;
        if (content == null || content.isBlank()) {
            throw new IllegalStateException("LLM returned an empty evaluation response");
        }

        AttemptEvaluationResult parsed = converter.convert(content);
        if (parsed == null) {
            throw new IllegalStateException("Failed to parse structured evaluation response");
        }

        Integer tokensUsed = extractTotalTokens(response);
        log.info("AI evaluation completed: model={}, tokens={}, latencyMs={}", model, tokensUsed, latencyMs);
        return new EvaluationOutput(parsed, tokensUsed, latencyMs);
    }

    private static Integer extractTotalTokens(ChatResponse response) {
        if (response == null || response.getMetadata() == null || response.getMetadata().getUsage() == null) {
            return null;
        }
        return response.getMetadata().getUsage().getTotalTokens();
    }

    private static String safeText(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
