package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;
import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.features.repository.ComentariRepository;
import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.GuardarValoracioUseCase;
import edu.ub.projecte_2ampi.features.usecases.ValorarUnProfessorAmbComentariUseCase;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class ValorarUnProfessorAmbComentariUseCaseImpl implements ValorarUnProfessorAmbComentariUseCase {

    private final ComentariRepository comentariRepository;

    public ValorarUnProfessorAmbComentariUseCaseImpl(ComentariRepository comentariRepository) {
        this.comentariRepository = comentariRepository;
    }
    @Override
    public Completable execute(Comentari comentari) {
        return comentariRepository.checkAndAddComentari(comentari);
    }

}


