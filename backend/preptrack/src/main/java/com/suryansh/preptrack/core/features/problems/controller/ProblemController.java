package com.suryansh.preptrack.core.features.problems.controller;

import com.suryansh.preptrack.core.features.problems.command.addProblem.AddProblemCommand;
import com.suryansh.preptrack.core.features.problems.command.addProblem.AddProblemCommandHandler;
import com.suryansh.preptrack.core.features.problems.command.addProblemBulk.AddProblemBulkCommand;
import com.suryansh.preptrack.core.features.problems.command.addProblemBulk.AddProblemBulkCommandHandler;
import com.suryansh.preptrack.core.features.problems.command.deleteProblem.DeleteProblemCommand;
import com.suryansh.preptrack.core.features.problems.command.updateProblem.UpdateProblemCommand;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.query.getAllProblem.GetAllProblemQuery;
import com.suryansh.preptrack.core.features.problems.query.getAllProblem.GetAllProblemQueryHandler;
import com.suryansh.preptrack.core.features.problems.query.getAllProblem.ProblemResponse;
import com.suryansh.preptrack.core.features.problems.query.getById.GetProblemByIdHandler;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/problems")
@RequiredArgsConstructor
public class ProblemController {
    private final AddProblemCommandHandler addProblemCommandHandler;
    private final AddProblemBulkCommandHandler addProblemBulkCommandHandler;
    private final GetAllProblemQueryHandler getAllProblemQueryHandler;
    private final GetProblemByIdHandler getProblemByIdHandler;
    private final com.suryansh.preptrack.core.features.problems.command.updateProblem.UpdateProblemCommandHandler updateProblemCommandHandler;
    private final com.suryansh.preptrack.core.features.problems.command.deleteProblem.DeleteProblemCommandHandler deleteProblemCommandHandler;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String AddProblem(@RequestBody @Valid AddProblemCommand command) {
        return addProblemCommandHandler.handle(command);
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public CompletableFuture<String> AddProblemBulk(@RequestBody @Valid AddProblemBulkCommand command) {
        return addProblemBulkCommandHandler.handle(command);
    }

    @GetMapping
    public PageResponse<ProblemResponse> GetAllProblems(@RequestParam(required = false) String search, @RequestParam(required = false) String topic, @RequestParam(required = false) CatalogProblem.Difficulty difficulty, @RequestParam(required = false, defaultValue = "createdAt") String sortBy, @RequestParam(required = false, defaultValue = "DESC") SortDirectionRequest sortDirection, @RequestParam(required = false, defaultValue = "0") int page, @RequestParam(required = false, defaultValue = "10") int size) {
        var pageRequest = new PageRequest(size, page);
        var query = new GetAllProblemQuery(search, topic, difficulty, sortBy, sortDirection, pageRequest);
        return getAllProblemQueryHandler.handle(query);
    }

    @GetMapping("/{id}")
    public ProblemResponse GetProblemById(@PathVariable Integer id) {
        return getProblemByIdHandler.handle(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String UpdateProblem(@PathVariable Integer id, @RequestBody @Valid UpdateProblemCommand command) {
        return updateProblemCommandHandler.handle(id, command);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public String DeleteProblem(@PathVariable Integer id) {
        return deleteProblemCommandHandler.handle(new DeleteProblemCommand(id));
    }

}
