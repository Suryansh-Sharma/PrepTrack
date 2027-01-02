package com.suryansh.preptrack.core.features.ai.controller;

import com.suryansh.preptrack.core.features.ai.command.deleteAiConfig.DeleteAiConfigHandler;
import com.suryansh.preptrack.core.features.ai.command.upsertAiConfig.UpsertAiConfigCommand;
import com.suryansh.preptrack.core.features.ai.command.upsertAiConfig.UpsertAiConfigHandler;
import com.suryansh.preptrack.core.features.ai.query.dto.AiConfigResponse;
import com.suryansh.preptrack.core.features.ai.query.getAiConfig.GetAiConfigHandler;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/me/ai-config")
@RequiredArgsConstructor
public class AiConfigController {
    private final GetAiConfigHandler getAiConfigHandler;
    private final UpsertAiConfigHandler upsertAiConfigHandler;
    private final DeleteAiConfigHandler deleteAiConfigHandler;

    @GetMapping
    public AiConfigResponse getAiConfig() {
        return getAiConfigHandler.handle();
    }

    @PutMapping
    public AiConfigResponse upsertAiConfig(@RequestBody @Valid UpsertAiConfigCommand command) {
        return upsertAiConfigHandler.handle(command);
    }

    @DeleteMapping
    public void deleteAiConfig() {
        deleteAiConfigHandler.handle();
    }
}
