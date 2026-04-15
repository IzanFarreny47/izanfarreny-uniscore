package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.features.repository.AssignaturaRepository;
import edu.ub.projecte_2ampi.features.usecases.getByIdAssignaturaUseCase;
import io.reactivex.rxjava3.core.Single;

// Use Case per obtenir una assignatura pel seu id
public class getByIdAssignaturaUseCaseImpl implements getByIdAssignaturaUseCase {
/* Atributs */
    private final AssignaturaRepository assignaturaRepository;

    public getByIdAssignaturaUseCaseImpl(AssignaturaRepository assignaturaRepository) {
        this.assignaturaRepository = assignaturaRepository;
    }

    @Override
    public Single<Assignatura> execute(String id) {
        return assignaturaRepository.getById(id);
    }
}
