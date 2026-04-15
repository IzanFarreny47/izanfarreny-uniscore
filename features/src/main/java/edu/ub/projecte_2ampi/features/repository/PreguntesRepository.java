package edu.ub.projecte_2ampi.features.repository;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Relations.RelacioProfessorAssignatura;
import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface PreguntesRepository {
    Completable checkAndAddComentari(Pregunta pregunta);
    Single<Pregunta> getById(String id);
    Observable<List<Pregunta>> getbyTipus(TipusValoracio tipus);


}
