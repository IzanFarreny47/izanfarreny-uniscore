package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import io.reactivex.rxjava3.core.Observable;


// Use case per obtenir un usuari pel seu ID
public class getByIdUseCaseImpl implements getByIdUseCase {
/* Atributs */
    private final UserRepository userRepo;

    public getByIdUseCaseImpl(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public Observable<Usuari> execute(String id) {
        return userRepo.getById(id);
    }
}
