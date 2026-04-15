package edu.ub.projecte_2ampi.features.usecases;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public interface ValorarUnaAssignaturaUseCase {

    Completable execute(String id_professor, String id_alumne,
                        String id_pregunta, String tipus, double valoracio, String id_assignatura);

}
