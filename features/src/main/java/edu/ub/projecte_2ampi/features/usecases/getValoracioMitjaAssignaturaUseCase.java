package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface getValoracioMitjaAssignaturaUseCase {
    Single<Double> execute(String idAssignatura);
}
