package com.suryansh.preptrack.core.features.problems.command.removeUserProblem;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.problems.domain.UserProblemId;
import com.suryansh.preptrack.core.features.problems.domain.repository.UserProblemRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class RemoveUserProblemHandler {
    private static final Logger logger = LoggerFactory.getLogger(RemoveUserProblemHandler.class);
    private final UserProblemRepository userProblemRepository;
    private final CurrentUserService currentUserService;

    public RemoveUserProblemHandler(UserProblemRepository userProblemRepository, CurrentUserService currentUserService) {
        this.userProblemRepository = userProblemRepository;
        this.currentUserService = currentUserService;
    }

    public void handle(RemoveUserProblemCommand command) {
        Integer userId = currentUserService.getUserId();
        var userProblemId = new UserProblemId(userId, command.problemId());

        if (!userProblemRepository.existsById(userProblemId)) {
            throw new ResourceNotFoundException("Unable to find user problem");
        }

        try {
            userProblemRepository.deleteById(userProblemId);
            logger.info("User Problem removed successfully !!");
        } catch (Exception e) {
            logger.error("Unable to remove user problem {} ", e.getMessage());
            throw e;
        }
    }
}
