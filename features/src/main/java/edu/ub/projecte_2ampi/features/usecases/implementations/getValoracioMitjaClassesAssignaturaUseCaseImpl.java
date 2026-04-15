package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaClassesAssignaturaUseCase;
import io.reactivex.rxjava3.core.Single;

public class getValoracioMitjaClassesAssignaturaUseCaseImpl implements getValoracioMitjaClassesAssignaturaUseCase {

    private final ValoracioNumericaRepository valoracioNumericaRepository;

    public getValoracioMitjaClassesAssignaturaUseCaseImpl(
            ValoracioNumericaRepository valoracioNumericaRepository) {
        this.valoracioNumericaRepository = valoracioNumericaRepository;
    }

    @Override
    public Single<Double> execute(String idAssignatura) {
        return valoracioNumericaRepository.getPromigValoracioClassesAssignatura(idAssignatura);
    }
}
