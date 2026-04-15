package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.ViewModel;

import java.util.List;

import edu.ub.projecte_2ampi.domain.AssignturaAndDeriv.Assignatura;
import edu.ub.projecte_2ampi.features.usecases.getAssignaturaForUserUseCase;
import edu.ub.projecte_2ampi.features.usecases.getAssignaturesForUserUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.getComentarisByAlumneIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.getComentarisByProfessorUseCase;
import edu.ub.projecte_2ampi.features.usecases.getDepartamentByIdUseCase;
import edu.ub.projecte_2ampi.features.usecases.getCursUsuariUseCase;
import edu.ub.projecte_2ampi.features.usecases.getValoracioProfessorUseCase;
import edu.ub.projecte_2ampi.presentation.POS.AssignaturaPO;
import edu.ub.projecte_2ampi.presentation.POS.ComentariPO;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;


public class UsuariPerfilActivityViewModel extends ViewModel {



    private final getByIdUseCase getByIdUseCase;
    private final getAssignaturesForUserUseCase fetchAssignaturesForUserUseCase;
    private final getComentarisByProfessorUseCase getComentarisByProfessorUseCase ;
    private final getCursUsuariUseCase getCursUsuariUseCase;
    private final getDepartamentByIdUseCase getDepartamentByIdUseCase;
    private final getAssignaturaForUserUseCase fetchAssignaturaForUserUseCase;
    private final getValoracioProfessorUseCase getValoracioProfessorUseCase;

    private final getComentarisByAlumneIdUseCase getComentarisByAlumneIdUseCase;
    public UsuariPerfilActivityViewModel(edu.ub.projecte_2ampi.features.usecases.getByIdUseCase getByIdUseCase, getAssignaturesForUserUseCase fetchAssignaturesForUserUseCase, edu.ub.projecte_2ampi.features.usecases.getCursUsuariUseCase getCursUsuariUseCase, getComentarisByProfessorUseCase getComentarisByProfessorUseCase, getAssignaturaForUserUseCase fetchAssignaturaForUserUseCase, getValoracioProfessorUseCase getValoracioProfessorUseCase, getDepartamentByIdUseCase getDepartamentByIdUseCase, getComentarisByAlumneIdUseCase getComentarisByAlumneIdUseCase) {
        this.getByIdUseCase = getByIdUseCase;
        this.fetchAssignaturesForUserUseCase = fetchAssignaturesForUserUseCase;
        this.getCursUsuariUseCase = getCursUsuariUseCase;
        this.getComentarisByProfessorUseCase = getComentarisByProfessorUseCase;
        this.fetchAssignaturaForUserUseCase = fetchAssignaturaForUserUseCase;
        this.getValoracioProfessorUseCase = getValoracioProfessorUseCase;
        this.getDepartamentByIdUseCase = getDepartamentByIdUseCase;
        this.getComentarisByAlumneIdUseCase = getComentarisByAlumneIdUseCase;

    }

    public Observable<UsuariPO> getUserById(String idUser){
        return getByIdUseCase.execute(idUser)
                .subscribeOn(Schedulers.io())
                .map(user -> DomainToPOMapper.mapObject(user, UsuariPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }
    public Single<List<AssignaturaPO>> fetchAssignaturesForUser(String userId) {
        return fetchAssignaturesForUserUseCase.execute(userId)
                .subscribeOn(Schedulers.io())
                // Conversió de les assignatures a AssignaturaPO
                .map(assignatures -> DomainToPOMapper.mapList(assignatures, AssignaturaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Integer> getCursUsuariUseCase(String id) {
        return getCursUsuariUseCase.execute(id)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }
    public Observable<List<ComentariPO>> getComentarisByProfessor(String idUser) {
        return getComentarisByProfessorUseCase.execute(idUser)
                .subscribeOn(Schedulers.io())
                .map(comentaris -> DomainToPOMapper.mapList(comentaris, ComentariPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<ComentariPO>> getComentarisByAlumne(String idUser) {
        return getComentarisByAlumneIdUseCase.execute(idUser)
                .subscribeOn(Schedulers.io())
                .map(comentaris -> DomainToPOMapper.mapList(comentaris, ComentariPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Assignatura> getAssignaturaByUserIdAndAssignaturaId(String userId, String idAssignatura) {
        return fetchAssignaturaForUserUseCase.execute(userId, idAssignatura)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }



    public Single<Double> getValoracioProfessor(String Idprofessor) {
        return getValoracioProfessorUseCase.execute(Idprofessor)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }


    public Single<String> getDepartamentProfe(String Idprofessor){
        return getDepartamentByIdUseCase.execute(Idprofessor)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());

    }

}