package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.ViewModel;

import java.util.List;

import edu.ub.projecte_2ampi.features.usecases.GetProfessorsByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaClassesAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaMetodeAvaluacioAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioMitjaProfessorEnAssignaturaUseCase;
import edu.ub.projecte_2ampi.presentation.POS.AssignaturaPO;
import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class AssignaturaProfessorViewModel extends ViewModel {
    private final getByIdAssignaturaUseCase getByIdAssignaturaUseCase;
    private final GetProfessorsByAssignaturaUseCase getProfessorsByAssignaturaUseCase;
    private final getByIdUseCase getByIdUseCase;
    private final getValoracioMitjaAssignaturaUseCase getValoracioMitjaAssignaturaUseCase;
    private final getValoracioMitjaClassesAssignaturaUseCase getValoracioMitjaClassesAssignaturaUseCase;
    private final getValoracioMitjaMetodeAvaluacioAssignaturaUseCase getValoracioMitjaMetodeAvaluacioAssignaturaUseCase;
    private final getValoracioMitjaProfessorEnAssignaturaUseCase getValoracioMitjaProfessorEnAssignaturaUseCase;
    public AssignaturaProfessorViewModel(getByIdAssignaturaUseCase getByIdAssignaturaUseCase,
                                         GetProfessorsByAssignaturaUseCase getProfessorsByAssignaturaUseCase,
                                         getByIdUseCase getByIdUseCase,
                                         getValoracioMitjaAssignaturaUseCase getValoracioMitjaAssignaturaUseCase,
                                         getValoracioMitjaClassesAssignaturaUseCase getValoracioMitjaClassesAssignaturaUseCase,
                                         getValoracioMitjaMetodeAvaluacioAssignaturaUseCase getValoracioMitjaMetodeAvaluacioAssignaturaUseCase,
                                         getValoracioMitjaProfessorEnAssignaturaUseCase getValoracioMitjaProfessorEnAssignaturaUseCase
                                ) {
        this.getByIdAssignaturaUseCase = getByIdAssignaturaUseCase;
        this.getProfessorsByAssignaturaUseCase = getProfessorsByAssignaturaUseCase;
        this.getByIdUseCase = getByIdUseCase;
        this.getValoracioMitjaAssignaturaUseCase = getValoracioMitjaAssignaturaUseCase;
        this.getValoracioMitjaClassesAssignaturaUseCase = getValoracioMitjaClassesAssignaturaUseCase;
        this.getValoracioMitjaMetodeAvaluacioAssignaturaUseCase = getValoracioMitjaMetodeAvaluacioAssignaturaUseCase;
        this.getValoracioMitjaProfessorEnAssignaturaUseCase = getValoracioMitjaProfessorEnAssignaturaUseCase;
    }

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

    public Single<Double> getValoracioMitjaAssignatura(String idAssignatura) {
        return getValoracioMitjaAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Double> getValoracioMitjaClasses(String idAssignatura) {
        return getValoracioMitjaClassesAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Double> getValoracioMitjaMetodes(String idAssignatura) {
        return getValoracioMitjaMetodeAvaluacioAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Double> getValoracioMitjaProfessor(String idProfessor, String idAssignatura) {
        return getValoracioMitjaProfessorEnAssignaturaUseCase.execute(idAssignatura, idProfessor)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

}
