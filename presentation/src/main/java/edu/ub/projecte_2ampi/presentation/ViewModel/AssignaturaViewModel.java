package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.ViewModel;

import java.util.List;

import edu.ub.projecte_2ampi.features.usecases.getByIdAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetProfessorsByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.presentation.POS.AssignaturaPO;

import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class AssignaturaViewModel extends ViewModel {
    /* Use cases */
    private final getByIdAssignaturaUseCase getByIdAssignaturaUseCase;
    private final GetProfessorsByAssignaturaUseCase getProfessorsByAssignaturaUseCase;
    private final getByIdUseCase getByIdUseCase;
    /* Constructor */
    public AssignaturaViewModel(getByIdAssignaturaUseCase getByIdAssignaturaUseCase,
                                GetProfessorsByAssignaturaUseCase
                                        getProfessorsByAssignaturaUseCase,
                                getByIdUseCase getByIdUseCase) {
        this.getByIdAssignaturaUseCase = getByIdAssignaturaUseCase;
        this.getProfessorsByAssignaturaUseCase = getProfessorsByAssignaturaUseCase;
        this.getByIdUseCase = getByIdUseCase;
    }

    /* Metodes */
    /**
     * Obté les dades de l'assignatura del repositori i actualitza l'estat
     */
    public Single<AssignaturaPO> getAssignatura(String idAssignatura) {
        return getByIdAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .map(assignatura -> DomainToPOMapper.mapObject(assignatura,
                        AssignaturaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Obté les dades de l'usuari del repositori i actualitza l'estat
     */
    public Observable<List<ProfessorPO>> getProfessorsFromAssignatura(String idAssignatura) {
        return getProfessorsByAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .map(professors ->
                        DomainToPOMapper.mapList(professors, ProfessorPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Obté les dades de l'usuari del repositori i actualitza l'estat
     */
    public Observable<UsuariPO> getUser(String idUser) {
        return getByIdUseCase.execute(idUser)
                .subscribeOn(Schedulers.io())
                .map(user -> DomainToPOMapper.mapObject(user, UsuariPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }
}
