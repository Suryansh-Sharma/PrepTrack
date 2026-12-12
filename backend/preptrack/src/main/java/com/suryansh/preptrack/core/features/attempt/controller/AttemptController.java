package com.suryansh.preptrack.core.features.attempt.controller;

import com.suryansh.preptrack.core.features.attempt.command.createAttempt.CreateAttemptCommand;
import com.suryansh.preptrack.core.features.attempt.command.createAttempt.CreateAttemptHandler;
import com.suryansh.preptrack.core.features.attempt.command.deleteAttempt.DeleteAttemptCommand;
import com.suryansh.preptrack.core.features.attempt.command.deleteAttempt.DeleteAttemptHandler;
import com.suryansh.preptrack.core.features.attempt.command.updateAttempt.UpdateAttemptCommand;
import com.suryansh.preptrack.core.features.attempt.command.updateAttempt.UpdateAttemptHandler;
import com.suryansh.preptrack.core.features.attempt.query.dto.AttemptResponse;
import com.suryansh.preptrack.core.features.attempt.query.getAttemptById.GetAttemptByIdQueryHandler;
import com.suryansh.preptrack.core.features.attempt.query.getAttemptsByProblem.GetAttemptsByProblemQuery;
import com.suryansh.preptrack.core.features.attempt.query.getAttemptsByProblem.GetAttemptsByProblemQueryHandler;
import com.suryansh.preptrack.core.features.attempt.query.getUserAttempts.GetUserAttemptQuery;
import com.suryansh.preptrack.core.features.attempt.query.getUserAttempts.GetUserAttemptsQueryHandler;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/attempts")
@RequiredArgsConstructor
public class AttemptController {
    private final UpdateAttemptHandler updateAttemptHandler;
    private final DeleteAttemptHandler deleteAttemptHandler;
    private final GetAttemptByIdQueryHandler getAttemptByIdQuery;
    private final GetUserAttemptsQueryHandler getUserAttemptsQuery;
    private final GetAttemptsByProblemQueryHandler getAttemptsByProblemQueryHandler;
    private final CreateAttemptHandler createAttemptHandler;

    @PostMapping
    public String createAttempt(@RequestBody @Valid CreateAttemptCommand command){
        return createAttemptHandler.handle(command);
    }

    @PutMapping
    public void updateAttempt(@RequestBody @Valid UpdateAttemptCommand command){
        updateAttemptHandler.handle(command);
    }

    @DeleteMapping("/{attemptId}")
    public void deleteAttempt(@PathVariable Integer attemptId){
        deleteAttemptHandler.handle(new DeleteAttemptCommand(attemptId));
    }

    @GetMapping("/{id}")
    public AttemptResponse getById(@PathVariable Integer id){
        return getAttemptByIdQuery.handle(id);
    }

    @GetMapping
    public PageResponse<AttemptResponse> getUserAttempts(@RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                                                         @RequestParam(required = false, defaultValue = "DESC") SortDirectionRequest sortDirection,
                                                         @RequestParam(required = false, defaultValue = "0") int page,
                                                         @RequestParam(required = false, defaultValue = "10") int size){
        var pageRequest = new PageRequest(size,page);
        var query = new GetUserAttemptQuery(sortBy,sortDirection,pageRequest);
        return getUserAttemptsQuery.handle(query);
    }

    @GetMapping("/problems/{problemId}")
    public PageResponse<AttemptResponse> getAttemptsByProblem(@PathVariable Integer problemId,
                                                              @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                                                              @RequestParam(required = false, defaultValue = "DESC") SortDirectionRequest sortDirection,
                                                              @RequestParam(required = false, defaultValue = "0") int page,
                                                              @RequestParam(required = false, defaultValue = "10") int size){
        var pageRequest = new PageRequest(size,page);
        var query = new GetAttemptsByProblemQuery(problemId, sortBy, sortDirection, pageRequest);
        return getAttemptsByProblemQueryHandler.handle(query);
    }
}

