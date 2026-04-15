package edu.ub.projecte_2ampi.features.repository;

import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;


public interface AssignaturaRepository {
    Completable checkAndAddAssignatura(String assignaturaId, Assignatura assignatura);
    Single<Assignatura> getById(String id);
    Single<Void> add(Assignatura assignatura);
    Single<List<Assignatura>> getAll();
}
