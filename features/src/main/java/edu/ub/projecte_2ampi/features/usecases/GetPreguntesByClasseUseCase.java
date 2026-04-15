package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import io.reactivex.rxjava3.core.Observable;

public interface GetPreguntesByClasseUseCase {
    /**
     * Obté les preguntes d'un tipus de classe
     *
     * @param idClass id del tipus de classe
     * @return Observable<List<PreguntaClassePO>>
     */

    //S'ha de passar l'String "CLASSE"
    Observable<List<Pregunta>> execute(String idClass);
}
