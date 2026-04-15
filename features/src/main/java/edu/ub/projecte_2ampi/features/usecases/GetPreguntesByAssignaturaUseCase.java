package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import io.reactivex.rxjava3.core.Observable;

public interface GetPreguntesByAssignaturaUseCase {

    Observable<List<Pregunta>> execute(String idAssignatura);
}
