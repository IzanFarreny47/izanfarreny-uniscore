package edu.ub.projecte_2ampi.features.usecases;

import io.reactivex.rxjava3.core.Single;

public interface getValoracioMitjaProfessorEnAssignaturaUseCase {
    Single<Double> execute(String idAssignatura, String idProfessor);
}
