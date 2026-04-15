package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaProfessorEnAssignaturaUseCase;
import io.reactivex.rxjava3.core.Single;

public class getValoracioMitjaProfessorEnAssignaturaUseCaseImpl implements getValoracioMitjaProfessorEnAssignaturaUseCase {
    private final ValoracioNumericaRepository valoracioNumericaRepository;

    public getValoracioMitjaProfessorEnAssignaturaUseCaseImpl(
            ValoracioNumericaRepository valoracioNumericaRepository) {
        this.valoracioNumericaRepository = valoracioNumericaRepository;
    }

    @Override
    public Single<Double> execute(String idAssignatura, String idProfessor) {
        return valoracioNumericaRepository.getPromigValoracioProfessorAssignatura(idAssignatura, idProfessor);
    }
}
