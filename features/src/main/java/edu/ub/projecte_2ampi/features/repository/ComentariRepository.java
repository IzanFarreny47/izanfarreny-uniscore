package edu.ub.projecte_2ampi.features.repository;

import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import edu.ub.projecte_2ampi.domain.Valoracions.Comentari;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface ComentariRepository {

    Completable checkAndAddComentari(Comentari comentari);
    Single<Comentari> getById(String id);
    Observable<List<Comentari>> getComentarisforProfessor(String id_professor);
    Observable<List<Comentari>> getComentarisforAssignatura(String id_comentari);
    public Observable<List<Comentari>> getComentarisforAlumne(String id_alumne);


}
