package com.suryansh.preptrack.core.features.problems.command.addProblem;

import com.suryansh.preptrack.core.exception.DuplicateResourceException;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.security.CurrentUserService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Transactional
public class AddProblemCommandHandler {
    private static final Logger logger = LoggerFactory.getLogger(AddProblemCommandHandler.class);
    private final CatalogProblemRepository catalogProblemRepository;
    private final CurrentUserService currentUserService;

    public AddProblemCommandHandler(CatalogProblemRepository catalogProblemRepository,
            CurrentUserService currentUserService) {
        this.catalogProblemRepository = catalogProblemRepository;
        this.currentUserService = currentUserService;
    }

    public String handle(AddProblemCommand command) {
        var problem = catalogProblemRepository.findByTitle(command.title());
        if (problem.isPresent()) {
            throw new DuplicateResourceException("Problem with title " + command.title() + " already exists");
        }
        Instant now = Instant.now();
        CatalogProblem catalogProblem = CatalogProblem.builder()
                .title(command.title())
                .topic(command.topic())
                .difficulty(command.difficulty())
                .externalLink(command.externalLink())
                .source(command.source())
                .externalProblemId(command.externalProblemId())
                .createdAt(now)
                .updatedAt(now)
                .createdBy(currentUserService.getUser())
                .build();
        try {
            catalogProblemRepository.save(catalogProblem);
            logger.info("Problem added successfully. title={}, createdBy={}", command.title(),
                    currentUserService.getUser().getId());
            return "Problem added successfully !!";
        } catch (Exception ex) {
            logger.error("Failed to add problem. title={}, userId={}", command.title(), currentUserService.getUserId(),
                    ex);
            throw ex;
        }
    }
}
