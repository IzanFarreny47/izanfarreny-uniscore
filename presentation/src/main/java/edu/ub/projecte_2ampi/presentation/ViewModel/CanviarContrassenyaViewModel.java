package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.canviarContrassenyaUseCase;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import edu.ub.projecte_2ampi.presentation.ui.CanviarContrassenyaActivity;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class CanviarContrassenyaViewModel extends ViewModel {
    private final getByIdUseCase getByIdUseCase;
    private final canviarContrassenyaUseCase canviarContrassenyaUseCase;

    public CanviarContrassenyaViewModel(getByIdUseCase getByIdUseCase,
                                        canviarContrassenyaUseCase canviarContrassenyaUseCase){
        this.getByIdUseCase = getByIdUseCase;
        this.canviarContrassenyaUseCase = canviarContrassenyaUseCase;
    }

    public Observable<UsuariPO> fetchUserData(String userId) {
        return getByIdUseCase.execute(userId)
                .subscribeOn(Schedulers.io())
                // Conversió de l'usuari a UsuariPO
                .map(usuari -> DomainToPOMapper.mapObject(usuari, UsuariPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Completable canviarContrassenya(String idUsuariPO, String novaContrassenya){
        return canviarContrassenyaUseCase.execute(idUsuariPO, novaContrassenya);
    }

}
