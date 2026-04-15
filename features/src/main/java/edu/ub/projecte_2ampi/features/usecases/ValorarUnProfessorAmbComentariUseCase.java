package edu.ub.projecte_2ampi.features.usecases;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;

public interface ValorarUnProfessorAmbComentariUseCase {
    Completable execute(Comentari comentari);
}