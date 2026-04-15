package edu.ub.projecte_2ampi.features.repository;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Relations.RelacioProfessorAssignatura;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface RelacioProfessorAssignaturaRepository {
    Completable checkAndAddComentari(RelacioProfessorAssignatura relacio);
    Single<RelacioProfessorAssignatura> getById(String id);
    Observable<List<String>> getByRol(String idAssignatura, String rol);
}
