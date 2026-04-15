
package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.features.repository.RelacioProfessorAssignaturaRepository;
import edu.ub.projecte_2ampi.features.usecases.GetUserByRolAndByAssignaturaUseCase;
import io.reactivex.rxjava3.core.Observable;

public class GetUserByRolAndByAssignaturaUseCaseImpl implements GetUserByRolAndByAssignaturaUseCase {
    /* Attributes */
    private final RelacioProfessorAssignaturaRepository relacioProfessorAssignaturaRepository;

    public GetUserByRolAndByAssignaturaUseCaseImpl(
            RelacioProfessorAssignaturaRepository relacioProfessorAssignaturaRepository) {
        this.relacioProfessorAssignaturaRepository = relacioProfessorAssignaturaRepository;
    }

    @Override
    public Observable<List<String>> execute(String idAssignatura, String rol) {
        return relacioProfessorAssignaturaRepository.getByRol(idAssignatura, rol);
    }
}
