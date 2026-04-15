package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.ViewModel;

import java.util.List;

import edu.ub.projecte_2ampi.features.usecases.getAssignaturesForUserUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.presentation.POS.AssignaturaPO;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class RuletaAssignaturesViewModel extends ViewModel {
    private final getAssignaturesForUserUseCase fetchAssignaturesForUserUseCase;

    public RuletaAssignaturesViewModel(getAssignaturesForUserUseCase fetchAssignaturesForUserUseCase) {
        this.fetchAssignaturesForUserUseCase = fetchAssignaturesForUserUseCase;

    }

    /* Metodes */
    /**
     * Obté les assignatures de l'usuari del repositori i actualitza l'estat
     */
    public Single<List<AssignaturaPO>> fetchAssignaturesForUser(String userId) {
        return fetchAssignaturesForUserUseCase.execute(userId)
                .subscribeOn(Schedulers.io())
                // Conversió de les assignatures a AssignaturaPO
                .map(assignatures -> DomainToPOMapper.mapList(assignatures, AssignaturaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }
}
