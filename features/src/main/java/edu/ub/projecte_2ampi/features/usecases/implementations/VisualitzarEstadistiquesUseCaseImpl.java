package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.VisualitzarEstadistiquesUseCase;
import io.reactivex.rxjava3.core.Single;

public class VisualitzarEstadistiquesUseCaseImpl implements VisualitzarEstadistiquesUseCase {
// Atributs
    private final ValoracioNumericaRepository valnumRepo;

    public VisualitzarEstadistiquesUseCaseImpl(ValoracioNumericaRepository valnumRepo) {
        this.valnumRepo = valnumRepo;
    }

    @Override
    public Single<List<Double>> execute(String id_assignatura) {
        return valnumRepo.getValoracioAssignatura(id_assignatura);
    }
}
