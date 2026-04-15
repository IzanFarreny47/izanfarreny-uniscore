package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.ViewModel;

import edu.ub.projecte_2ampi.features.usecases.LogInUseCase;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;

import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

/**
 * ViewModel per gestionar la lògica d'inici de sessió i comunicar-se amb el servei d'autenticació.
 */
public class LoginViewModel extends ViewModel {
    private final LogInUseCase logInUseCase;

    /**
     * Constructor de la classe. Inicialitza el servei d'autenticació.
     */
    public LoginViewModel(LogInUseCase logInUseCase) {
        this.logInUseCase = logInUseCase; // Inicialitza el cas d'ús per gestionar l'inici de sessió.
    }

    /**
     * Mètode per iniciar sessió amb un correu electrònic i contrasenya.
     *
     * @param email    Correu electrònic de l'usuari.
     * @param password Contrasenya de l'usuari.
     */
    public Single<UsuariPO> logIn(String email, String password) {
        return logInUseCase.execute(email, password)
                .subscribeOn(Schedulers.io())
                .map(usuari -> DomainToPOMapper.mapObject(usuari, UsuariPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }
}
