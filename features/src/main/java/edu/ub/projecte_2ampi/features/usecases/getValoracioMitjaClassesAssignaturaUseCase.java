package edu.ub.projecte_2ampi.features.usecases;

import io.reactivex.rxjava3.core.Single;

public interface getValoracioMitjaClassesAssignaturaUseCase {

    Single<Double> execute(String idAssignatura);

}
