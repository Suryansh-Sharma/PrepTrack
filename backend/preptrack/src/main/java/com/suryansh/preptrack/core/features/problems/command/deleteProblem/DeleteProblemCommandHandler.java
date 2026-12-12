package com.suryansh.preptrack.core.features.problems.command.deleteProblem;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.problems.domain.CatalogProblem;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class DeleteProblemCommandHandler {
    private static final Logger logger = LoggerFactory.getLogger(DeleteProblemCommandHandler.class);
    private final CatalogProblemRepository catalogProblemRepository;

    public DeleteProblemCommandHandler(CatalogProblemRepository catalogProblemRepository) {
        this.catalogProblemRepository = catalogProblemRepository;
    }

    public String handle(DeleteProblemCommand command) {
        CatalogProblem problem = catalogProblemRepository.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("Catalog problem not found with id " + command.id()));

        try {
            catalogProblemRepository.delete(problem);
            logger.info("Problem deleted successfully. id={}", command.id());
            return "Problem deleted successfully !!";
        } catch (Exception ex) {
            logger.error("Failed to delete problem. id={}", command.id(), ex);
            throw ex;
        }
    }
}
