package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import io.reactivex.rxjava3.core.Observable;

public interface GetPreguntesByEvaluationMethodUseCase {
    /**
     * Obté les preguntes d'un mètode d'avaluació
     *
     * @param idMetAval id del mètode d'avaluació
     * @return Observable<List<PreguntaPO>>
     */
    Observable<List<Pregunta>> execute(String idMetAval);
}
