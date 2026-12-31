package com.suryansh.preptrack.core.features.problems.command.addProblemBulk;

import com.suryansh.preptrack.core.exception.DuplicateResourceException;
import com.suryansh.preptrack.core.features.problems.command.addProblem.AddProblemCommand;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class AddProblemBulkCommandHandler {
    private static final Logger logger = LoggerFactory.getLogger(AddProblemBulkCommandHandler.class);
    private final CatalogProblemRepository catalogProblemRepository;
    private final CurrentUserService currentUserService;

    public AddProblemBulkCommandHandler(CatalogProblemRepository catalogProblemRepository,
            CurrentUserService currentUserService) {
        this.catalogProblemRepository = catalogProblemRepository;
        this.currentUserService = currentUserService;
    }

    @Async("securityAwareExecutor")
    public CompletableFuture<String> handle(AddProblemBulkCommand command) {
        Instant now = Instant.now();
        List<CatalogProblem> catalogProblems = new ArrayList<>();
        var user = currentUserService.getUser();

        for (AddProblemCommand problemCommand : command.problems()) {
            var existingProblem = catalogProblemRepository.findByTitle(problemCommand.title());
            if (existingProblem.isPresent()) {
                throw new DuplicateResourceException("Problem with title " + problemCommand.title() + " already exists");
            }
            CatalogProblem catalogProblem = CatalogProblem.builder()
                    .title(problemCommand.title())
                    .topic(problemCommand.topic())
                    .difficulty(problemCommand.difficulty())
                    .externalLink(problemCommand.externalLink())
                    .source(problemCommand.source())
                    .externalProblemId(problemCommand.externalProblemId())
                    .createdAt(now)
                    .updatedAt(now)
                    .createdBy(user)
                    .build();
            catalogProblems.add(catalogProblem);
        }

        try {
            catalogProblemRepository.saveAll(catalogProblems);
            logger.info("Bulk problems added successfully. count={}, createdBy={}", catalogProblems.size(),
                    user.getId());
            return CompletableFuture.completedFuture(catalogProblems.size() + " Problems added successfully !!");
        } catch (Exception ex) {
            logger.error("Failed to add bulk problems. count={}, userId={}", catalogProblems.size(), currentUserService.getUserId(),
                    ex);
            throw ex;
        }
    }
}
