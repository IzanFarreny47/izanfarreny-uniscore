package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.features.repository.RelacioProfessorAssignaturaRepository;
import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaAssignaturaUseCase;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public class getValoracioMitjaAssignaturaUseCaseImpl implements getValoracioMitjaAssignaturaUseCase {
    private final ValoracioNumericaRepository valoracioNumericaRepository;

    public getValoracioMitjaAssignaturaUseCaseImpl(
            ValoracioNumericaRepository valoracioNumericaRepository) {
        this.valoracioNumericaRepository = valoracioNumericaRepository;
    }

    @Override
    public Single<Double> execute(String idAssignatura) {
        return valoracioNumericaRepository.getPromigValoracioAssignatura(idAssignatura);
    }
}
