package edu.ub.projecte_2ampi.features.usecases;

import edu.ub.projecte_2ampi.domain.Clients.Usuari;
import io.reactivex.rxjava3.core.Single;

// Use case per fer log in amb un usuari i contrasenya

public interface LogInUseCase {
    Single<Usuari> execute(String email, String password);
}
