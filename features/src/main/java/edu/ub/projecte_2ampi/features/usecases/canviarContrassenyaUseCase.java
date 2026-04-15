package edu.ub.projecte_2ampi.features.usecases;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface canviarContrassenyaUseCase {
    Completable execute(String userId, String contrassenya);
}
