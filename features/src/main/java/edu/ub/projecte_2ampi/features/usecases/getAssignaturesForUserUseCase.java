package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;
import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import io.reactivex.rxjava3.core.Single;

// Use case per obtenir totes les assignatures per un usuari

public interface getAssignaturesForUserUseCase {

    Single<List<Assignatura>> execute(String userId);
}
