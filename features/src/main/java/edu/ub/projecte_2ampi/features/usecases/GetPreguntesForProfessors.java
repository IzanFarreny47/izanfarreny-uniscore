package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;
import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import io.reactivex.rxjava3.core.Observable;

public interface GetPreguntesForProfessors {
    /**
     * Obté les preguntes dels professors
     *
     * @return Observable<List<PreguntaPO>>
     */
    Observable<List<Pregunta>> execute(TipusValoracio tipusValoracio);
}
