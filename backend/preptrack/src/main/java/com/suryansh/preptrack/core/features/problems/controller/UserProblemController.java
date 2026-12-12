package com.suryansh.preptrack.core.features.problems.controller;

import com.suryansh.preptrack.core.features.problems.command.addToUser.AddToUserCommand;
import com.suryansh.preptrack.core.features.problems.command.addToUser.AddToUserCommandHandler;
import com.suryansh.preptrack.core.features.problems.command.removeUserProblem.RemoveUserProblemCommand;
import com.suryansh.preptrack.core.features.problems.command.removeUserProblem.RemoveUserProblemHandler;
import com.suryansh.preptrack.core.features.problems.command.updateUserProblem.UpdateUserProblemCommand;
import com.suryansh.preptrack.core.features.problems.command.updateUserProblem.UpdateUserProblemHandler;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.query.getAllProblem.GetAllProblemQuery;
import com.suryansh.preptrack.core.features.problems.query.getUserProblem.GetUserProblemHandler;
import com.suryansh.preptrack.core.features.problems.query.getUserProblem.UserProblemResponse;
import com.suryansh.preptrack.core.shared.dto.PageResponse;
import com.suryansh.preptrack.core.shared.request.PageRequest;
import com.suryansh.preptrack.core.shared.request.SortDirectionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/me/problems")
@RequiredArgsConstructor
public class UserProblemController {
    private final AddToUserCommandHandler  addToUserCommandHandler;
    private final GetUserProblemHandler getUserProblemHandler;
    private final UpdateUserProblemHandler updateUserProblemHandler;
    private final RemoveUserProblemHandler removeUserProblemHandler;

    @PostMapping
    public String AddToUser(@RequestBody AddToUserCommand command) {
        return addToUserCommandHandler.handle(command);
    }

    @GetMapping
    public PageResponse<UserProblemResponse> GetAllUserProblems(@RequestParam(required = false) String search, @RequestParam(required = false) String topic,
                                                                @RequestParam(required = false) CatalogProblem.Difficulty difficulty, @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
                                                                @RequestParam(required = false, defaultValue = "DESC") SortDirectionRequest sortDirection, @RequestParam(required = false, defaultValue = "0") int page,
                                                                @RequestParam(required = false, defaultValue = "10") int size){
        var pageRequest = new PageRequest(size, page);
        var query = new GetAllProblemQuery(search, topic, difficulty, sortBy, sortDirection, pageRequest);

        return getUserProblemHandler.handle(query);
    }

    @PutMapping
    public void UpdateUserProblem(@RequestBody @Valid UpdateUserProblemCommand command){
        updateUserProblemHandler.handle(command);
    }

    @DeleteMapping("/{problemId}")
    public void RemoveUserProblem(@PathVariable Integer problemId){
        removeUserProblemHandler.handle(new RemoveUserProblemCommand(problemId));
    }
}
