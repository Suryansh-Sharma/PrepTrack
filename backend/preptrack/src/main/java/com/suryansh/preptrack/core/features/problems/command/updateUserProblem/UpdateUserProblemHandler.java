package com.suryansh.preptrack.core.features.problems.command.updateUserProblem;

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
public class UpdateUserProblemHandler {
    private static final Logger logger = LoggerFactory.getLogger(UpdateUserProblemHandler.class);
    private final UserProblemRepository userProblemRepository;
    private final CurrentUserService currentUserService;

    public UpdateUserProblemHandler(UserProblemRepository userProblemRepository, CurrentUserService currentUserService) {
        this.userProblemRepository = userProblemRepository;
        this.currentUserService = currentUserService;
    }

    public void handle(UpdateUserProblemCommand command) {
        Integer userId = currentUserService.getUserId();
        var userProblemId = new UserProblemId(userId, command.problemId());

        var userProblem = userProblemRepository.findById(userProblemId)
                .orElseThrow(()->new ResourceNotFoundException("Unable to find user problem"));
        userProblem.setArchived(command.isArchived());
        userProblem.setPersonalNotes(command.note());
        try{
            userProblemRepository.save(userProblem);
            logger.info("User Problem is updated successfully !!");
        }catch (Exception e){
            logger.error("Unable to update user problem {} ",e.getMessage());
            throw e;
        }
    }
}
