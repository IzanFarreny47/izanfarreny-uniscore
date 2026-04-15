package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import io.reactivex.rxjava3.core.Observable;

public interface GetUserByRolAndByAssignaturaUseCase {
    /**
     * Obté el coordinador d'una assignatura
     *
     * @param idAssignatura id de l'assignatura
     * @return llista amb els id's del usuaris que ten el rol a l'assignatura
     */
    Observable<List<String>> execute(String idAssignatura, String rol);
}
