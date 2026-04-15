package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.ViewModel;

import java.util.List;

import edu.ub.projecte_2ampi.features.usecases.GetUserByRolAndByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.ValorarUnaAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.GuardarValoracioUseCase;

import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import edu.ub.projecte_2ampi.presentation.POS.mappers.ValPOToValDomainMapper;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class ValoracioAssignaturesViewModel extends ViewModel {

    /* Use cases */
    private final ValorarUnaAssignaturaUseCase valorarUnaAssignatura;
    private final GetUserByRolAndByAssignaturaUseCase getUserByRolAndByAssignaturaUseCase;
    private final getByIdUseCase getByIdUseCase;
    private final GuardarValoracioUseCase guardarValoracionUseCase;
    private final GetPreguntesByAssignaturaUseCase getPreguntesByAssignaturaUseCase;

    /* Constructor */
    public ValoracioAssignaturesViewModel(
            ValorarUnaAssignaturaUseCase valorarUnaAssignatura,
            GetUserByRolAndByAssignaturaUseCase getUserByRolAndByAssignaturaUseCase,
            getByIdUseCase getByIdUseCase,
            GuardarValoracioUseCase guardarValoracioUseCase,
            GetPreguntesByAssignaturaUseCase
                    getPreguntesByAssignaturaUseCase
            ) {

        this.valorarUnaAssignatura = valorarUnaAssignatura;
        this.getUserByRolAndByAssignaturaUseCase = getUserByRolAndByAssignaturaUseCase;
        this.getByIdUseCase = getByIdUseCase;
        this.guardarValoracionUseCase = guardarValoracioUseCase;
        this.getPreguntesByAssignaturaUseCase = getPreguntesByAssignaturaUseCase;
    }

    /* Métodos principales */
    /**
     * Obtiene el coordinador de la asignatura
     */
    public Observable<List<ProfessorPO>> getCoordinadorDeAssignatura(String idAssignatura) {
        return getUserByRolAndByAssignaturaUseCase
                .execute(idAssignatura, "coordinador")
                .subscribeOn(Schedulers.io())
                .flatMap(ids -> Observable.fromIterable(ids)
                        .flatMap(this::getProfessorById)
                        .toList()
                        .toObservable()
                );
    }

    /**
     * Obtiene los datos de un profesor por su ID
     */
    public Observable<ProfessorPO> getProfessorById(String idProfessor) {
        return getByIdUseCase.execute(idProfessor)
                .subscribeOn(Schedulers.io())
                .map(user -> DomainToPOMapper.mapObject(user, ProfessorPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Guarda una valoración numérica de la asignatura
     */
    public Completable guardarValoracioAssignatura(ValoracioNumericaPO valoracio) {
        ValPOToValDomainMapper mapper = new ValPOToValDomainMapper();
        return guardarValoracionUseCase.execute(mapper.mapToDomain(valoracio))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<PreguntaPO>> getPreguntes(String method) {
        return getPreguntesByAssignaturaUseCase.execute(method)
                .subscribeOn(Schedulers.io())
                .map(preguntes ->
                        DomainToPOMapper.mapList(preguntes, PreguntaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Obté les dades de l'usuari del repositori i actualitza l'estat
     */
    public Observable<ProfessorPO> getUserById(String idUser){
        return getByIdUseCase.execute(idUser)
                .subscribeOn(Schedulers.io())
                .map(user -> DomainToPOMapper.mapObject(user, ProfessorPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }
}