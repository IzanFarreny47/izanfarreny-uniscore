package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaMetodeAvaluacioAssignaturaUseCase;
import io.reactivex.rxjava3.core.Single;

public class getValoracioMitjaMetodeAvaluacioAssignaturaUseCaseImpl implements getValoracioMitjaMetodeAvaluacioAssignaturaUseCase {
    private final ValoracioNumericaRepository valoracioNumericaRepository;

    public getValoracioMitjaMetodeAvaluacioAssignaturaUseCaseImpl(
            ValoracioNumericaRepository valoracioNumericaRepository) {
        this.valoracioNumericaRepository = valoracioNumericaRepository;
    }

    @Override
    public Single<Double> execute(String idAssignatura) {
        return valoracioNumericaRepository.getPromigValoracioMetodesAvaluacioAssignatura(idAssignatura);
    }
}
