package edu.ub.projecte_2ampi.features.repository;

import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface UserRepository {


    interface OnUpdateListener {
        void update(Usuari user);
    }

    Single<Assignatura> getAssignaturaByUserIdAndAssignaturaId(String userId, String assignaturaId);
    Single<Void> add(Usuari user);
    Observable<Usuari> getById(String id);
    Observable<List<Usuari>> getAll();
    Single<List<Assignatura>> getAssignaturesForUser(String userId);
    Completable checkAndAddUser(String userId, Usuari user);
    Single<Usuari> logIn(String userId, String password);

    Single<Integer> getCursAlumne(String id);
    Single<String> getDepartamentProfessor(String id);
    Completable updateContrassenya(String userId, String contrassenya);



}

