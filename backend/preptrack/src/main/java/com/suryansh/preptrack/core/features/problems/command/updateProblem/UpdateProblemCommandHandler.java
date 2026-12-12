package com.suryansh.preptrack.core.features.problems.command.updateProblem;

import com.suryansh.preptrack.core.exception.DuplicateResourceException;
import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@Transactional
public class UpdateProblemCommandHandler {
    private static final Logger logger = LoggerFactory.getLogger(UpdateProblemCommandHandler.class);
    private final CatalogProblemRepository catalogProblemRepository;

    public UpdateProblemCommandHandler(CatalogProblemRepository catalogProblemRepository) {
        this.catalogProblemRepository = catalogProblemRepository;
    }

    public String handle(Integer id, UpdateProblemCommand command) {
        CatalogProblem problem = catalogProblemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog problem not found with id " + id));

        // Check if title is being changed and if it already exists
        if (!problem.getTitle().equals(command.title())) {
            Optional<CatalogProblem> existingTitleProblem = catalogProblemRepository.findByTitle(command.title());
            if (existingTitleProblem.isPresent()) {
                throw new DuplicateResourceException("Problem with title " + command.title() + " already exists");
            }
        }

        problem.setTitle(command.title());
        problem.setTopic(command.topic());
        problem.setDifficulty(command.difficulty());
        problem.setExternalLink(command.externalLink());
        problem.setSource(command.source());
        problem.setExternalProblemId(command.externalProblemId());
        problem.setUpdatedAt(Instant.now());

        try {
            catalogProblemRepository.save(problem);
            logger.info("Problem updated successfully. id={}, title={}", id, command.title());
            return "Problem updated successfully !!";
        } catch (Exception ex) {
            logger.error("Failed to update problem. id={}, title={}", id, command.title(), ex);
            throw ex;
        }
    }
}
