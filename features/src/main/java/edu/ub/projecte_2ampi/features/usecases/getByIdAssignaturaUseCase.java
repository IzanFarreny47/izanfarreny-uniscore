package edu.ub.projecte_2ampi.features.usecases;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import io.reactivex.rxjava3.core.Single;

// Use Case per obtenir una assignatura pel seu id
public interface getByIdAssignaturaUseCase {
    Single<Assignatura> execute(String id);
}
