package edu.ub.projecte_2ampi.features.usecases;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import io.reactivex.rxjava3.core.Completable;

public interface GuardarValoracioUseCase {
    Completable execute(ValoracioNumerica valoracio);
}
