package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import io.reactivex.rxjava3.core.Observable;

public interface GetProfessorsByAssignaturaUseCase {
    Observable<List<Usuari>> execute(String idAssignatura);
}
