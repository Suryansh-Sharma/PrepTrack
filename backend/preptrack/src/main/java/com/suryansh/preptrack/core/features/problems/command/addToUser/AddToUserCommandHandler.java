package com.suryansh.preptrack.core.features.problems.command.addToUser;

import com.suryansh.preptrack.core.exception.DuplicateResourceException;
import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.problems.domain.UserProblem;
import com.suryansh.preptrack.core.features.problems.domain.UserProblemId;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.features.problems.domain.repository.UserProblemRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Transactional
public class AddToUserCommandHandler {
    private final CurrentUserService currentUserService;
    private final UserProblemRepository userProblemRepository;
    private final CatalogProblemRepository catalogProblemRepository;
    private static final Logger logger = LoggerFactory.getLogger(AddToUserCommandHandler.class);

    public AddToUserCommandHandler(CurrentUserService currentUserService, UserProblemRepository userProblemRepository, CatalogProblemRepository catalogProblemRepository) {
        this.currentUserService = currentUserService;
        this.userProblemRepository = userProblemRepository;
        this.catalogProblemRepository = catalogProblemRepository;
    }

    public String handle(AddToUserCommand command) {
        var user = currentUserService.getUser();
        var problem = catalogProblemRepository.findById(command.problemId()).orElseThrow(() -> new ResourceNotFoundException("Unable to find problem"));
        try {
            var userProblemId = new UserProblemId(user.getId(), problem.getId());

            if (userProblemRepository.existsById(userProblemId)) {
                throw new DuplicateResourceException("Problem already added by this user");
            }
            var userProblem = new UserProblem();
            userProblem.setId(userProblemId);
            userProblem.setUser(user);
            userProblem.setProblem(problem);
            userProblem.setArchived(false);
            userProblem.setPersonalNotes(command.personalNotes());
            userProblem.setCreatedAt(Instant.now());

            userProblemRepository.save(userProblem);
            logger.info("Adding user problem {} to user problem {}", userProblemId, command.problemId());
            return "Problem added successfully";
        } catch (Exception e) {
            logger.error("Error while trying to handle problem {}", command.problemId(), e);
            throw e;
        }
    }
}
