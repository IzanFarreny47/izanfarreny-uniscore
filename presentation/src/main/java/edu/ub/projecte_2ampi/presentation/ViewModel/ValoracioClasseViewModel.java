package edu.ub.projecte_2ampi.presentation.ViewModel;

import android.util.Log;

import androidx.lifecycle.ViewModel;

import java.lang.String;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.features.usecases.GetUserByRolAndByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByClasseUseCase;
import edu.ub.projecte_2ampi.features.usecases.GuardarValoracioUseCase;

import edu.ub.projecte_2ampi.presentation.POS.AssignaturaPO;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import edu.ub.projecte_2ampi.presentation.POS.mappers.ValPOToValDomainMapper;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class ValoracioClasseViewModel extends ViewModel {
    /* Use cases */
    private final GetUserByRolAndByAssignaturaUseCase
            getUserByRolAndByAssignaturaUseCase;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private final getByIdUseCase getByIdUseCase;
    private final GetPreguntesByClasseUseCase getPreguntesByClassUseCase;
    private final GuardarValoracioUseCase guardarValoracionUseCase;

    private final getByIdAssignaturaUseCase getByIdAssignaturaUseCase;

    /* Constructor */
    public ValoracioClasseViewModel(GetUserByRolAndByAssignaturaUseCase
                                            getUserByRolAndByAssignaturaUseCase,
                                    getByIdUseCase getByIdUseCase,
                                    GetPreguntesByClasseUseCase
                                            getPreguntesByClassUseCase,
                                    GuardarValoracioUseCase guardarValoracioUseCase,
                                    getByIdAssignaturaUseCase getByIdAssignaturaUseCase) {
        this.getUserByRolAndByAssignaturaUseCase = getUserByRolAndByAssignaturaUseCase;
        this.getByIdUseCase = getByIdUseCase;
        this.getPreguntesByClassUseCase = getPreguntesByClassUseCase;
        this.guardarValoracionUseCase = guardarValoracioUseCase;
        this.getByIdAssignaturaUseCase = getByIdAssignaturaUseCase;
    }

    /* Metodes */
    /**
     * Obté les dades del coordinador de l'assignatura del repositori i actualitza l'estat
     */
    public Observable<List<ProfessorPO>> getCoordinadorFromAssignatura(String idAssignatura, String rol) {
        return getUserByRolAndByAssignaturaUseCase
                // Torna Observable<List<String>>
                .execute(idAssignatura, rol)
                .subscribeOn(Schedulers.io())
                // Iterem per cada id
                .flatMap(ids -> Observable.fromIterable(ids)
                        // getUserById retorna Observable<ProfessorPO>
                        .flatMap(this::getUserById)
                        // Tornem a juntar-los en List<ProfessorPO>
                        .toList()
                        // Tornem a convertir-ho a Observable<List<ProfessorPO>>
                        .toObservable()
                )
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

    public Single<AssignaturaPO> getAssignatura(String idAssignatura) {
        return getByIdAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .map(assignatura -> DomainToPOMapper.mapObject(assignatura,
                        AssignaturaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Obté les preguntes d'un tipus de classe
     *
     * @param tipusClasse id del tipus de classe
     * @return Observable<HashMap<String, List<PreguntaClassePO>>>
     */
    public Observable<HashMap<String, List<PreguntaPO>>> getPreguntesByClasse(String tipusClasse) {
        return getPreguntesByClassUseCase.execute(tipusClasse)
                .subscribeOn(Schedulers.io())
                .map(preguntes -> {
                    List<PreguntaPO> preguntaPOList = DomainToPOMapper
                            .mapList(preguntes, PreguntaPO.class);

                    HashMap<String, List<PreguntaPO>> groupedMap = new HashMap<>();

                    for (PreguntaPO pregunta : preguntaPOList) {
                        String nomClasse = pregunta.getNomMetodeAvaluacio();

                        if (!groupedMap.containsKey(nomClasse)) {
                            groupedMap.put(nomClasse, new ArrayList<>());
                        }

                        groupedMap.get(nomClasse).add(pregunta);
                    }

                    return groupedMap;
                })
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Guarda la valoració d'un tipus de classe
     *
     * @param valoracio Valoració a guardar
     */
    public void guardarValoracio(ValoracioNumericaPO valoracio) {
        ValPOToValDomainMapper mapper = new ValPOToValDomainMapper();

        disposables.add(
                guardarValoracionUseCase.execute(mapper.mapToDomain(valoracio))
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                () -> Log.d("ViewModel", "Guardado exitoso"),
                                error -> Log.e("ViewModel", "Error al guardar", error)
                        )
        );
    }

    @Override
    protected void onCleared() {
        disposables.clear();
        super.onCleared();
    }
}
