package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.getAssignaturaForUserUseCase;
import io.reactivex.rxjava3.core.Single;

public class getAssignaturaForUserUseCaseImpl implements getAssignaturaForUserUseCase {

    private final UserRepository userRepo;

    public getAssignaturaForUserUseCaseImpl(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public Single<Assignatura> execute(String userId, String assignaturaId) {
        return userRepo.getAssignaturaByUserIdAndAssignaturaId(userId, assignaturaId);
    }
}
