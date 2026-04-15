package edu.ub.projecte_2ampi.features.usecases;


import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import io.reactivex.rxjava3.core.Observable;

// Use case per obtenir un usuari pel seu ID
public interface getByIdUseCase {

    Observable<Usuari> execute(String id);
}
