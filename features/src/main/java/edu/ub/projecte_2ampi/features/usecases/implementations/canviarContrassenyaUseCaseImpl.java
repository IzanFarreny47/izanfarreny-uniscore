package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.canviarContrassenyaUseCase;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;

public class canviarContrassenyaUseCaseImpl implements canviarContrassenyaUseCase {
    private final UserRepository userRepo;
    public canviarContrassenyaUseCaseImpl(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public Completable execute(String userId, String contrassenya) {
        return userRepo.updateContrassenya(userId, contrassenya);
    }

}
