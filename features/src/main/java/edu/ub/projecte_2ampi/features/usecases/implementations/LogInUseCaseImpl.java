package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.features.usecases.LogInUseCase;
import io.reactivex.rxjava3.core.Single;

// Use case per fer log in amb un usuari i contrasenya
public class LogInUseCaseImpl implements LogInUseCase {
/* Atributs */

    private final UserRepository userRepository;

    public LogInUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public Single<Usuari> execute(String email, String password) {
        return userRepository.logIn(email, password);
    }
}
