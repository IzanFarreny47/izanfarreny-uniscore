package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.getAssignaturesForUserUseCase;
import io.reactivex.rxjava3.core.Single;

// Use case per obtenir totes les assignatures per un usuari

public class getAssignaturesForUserUseCaseImpl implements getAssignaturesForUserUseCase {
/* Atributs */
    private final UserRepository userRepo;

    public getAssignaturesForUserUseCaseImpl(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public Single<List<Assignatura>> execute(String userId) {
        return userRepo.getAssignaturesForUser(userId);
    }
}
