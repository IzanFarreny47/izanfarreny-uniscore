package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.getValoracioProfessorUseCase;
import io.reactivex.rxjava3.core.Single;

public class getValoracioProfessorUseCaseImpl implements getValoracioProfessorUseCase {
    private final ValoracioNumericaRepository valoracioNumericaRepository;

    public getValoracioProfessorUseCaseImpl(
            ValoracioNumericaRepository valoracioNumericaRepository) {
        this.valoracioNumericaRepository = valoracioNumericaRepository;
    }

    @Override
    public Single<Double> execute( String idProfessor) {
        return valoracioNumericaRepository.getValoracioProfessor( idProfessor);
    }
}
