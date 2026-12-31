package com.suryansh.preptrack.core.features.problems.query.getById;

import com.suryansh.preptrack.core.exception.ResourceNotFoundException;
import com.suryansh.preptrack.core.features.problems.domain.repository.CatalogProblemRepository;
import com.suryansh.preptrack.core.features.problems.query.getAllProblem.ProblemResponse;
import org.springframework.stereotype.Service;

@Service
public class GetProblemByIdHandler {
    private final CatalogProblemRepository catalogProblemRepository;

    public GetProblemByIdHandler(CatalogProblemRepository catalogProblemRepository) {
        this.catalogProblemRepository = catalogProblemRepository;
    }

    public ProblemResponse handle(Integer id) {
        var catalogProblem = catalogProblemRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Catalog problem not found"));
        return ProblemResponse.fromEntity(catalogProblem);
    }
}
