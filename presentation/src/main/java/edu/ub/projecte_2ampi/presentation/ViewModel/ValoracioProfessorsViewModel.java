package edu.ub.projecte_2ampi.presentation.ViewModel;



import androidx.lifecycle.ViewModel;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesForProfessors;
import edu.ub.projecte_2ampi.features.usecases.GuardarValoracioUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetProfessorsByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.ValorarUnProfessorAmbComentariUseCase;
import edu.ub.projecte_2ampi.features.usecases.getByIdUseCase;
import edu.ub.projecte_2ampi.presentation.POS.ComentariPO;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.ComentariPOToComentariDomainMapper;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;

import edu.ub.projecte_2ampi.presentation.POS.mappers.ValPOToValDomainMapper;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class ValoracioProfessorsViewModel extends ViewModel {
    /* Use Cases */
    private final GetPreguntesForProfessors getPreguntesForProfessors;
    private final GetProfessorsByAssignaturaUseCase getProfessorByAssignaturaUseCase;
    private final GuardarValoracioUseCase guardarValoracioUseCase;
    private final ValorarUnProfessorAmbComentariUseCase valorarUnProfessorAmbComentariUseCase;
    private final getByIdUseCase getByIdUseCase;

    private static final Set<String> PARAULES_GROLLERES = new HashSet<>(
            Arrays.asList("idiota",
                    "estúpid",
                    "imbècil",
                    "tonto",
                    "ruc",
                    "cretí",
                    "fàstic",
                    "malparit",
                    "gilipolles",
                    "cabró",
                    "subnormal",
                    "bastard",
                    "pallasso",
                    "ruc",
                    "ximplet",
                    "desgraciat",
                    "inútil")
    );

    public ValoracioProfessorsViewModel(GetPreguntesForProfessors getPreguntesForProfessors,
                                        GetProfessorsByAssignaturaUseCase
                                                getProfessorByAssignaturaUseCase,
                                        GuardarValoracioUseCase guardarValoracioUseCase, ValorarUnProfessorAmbComentariUseCase valorarUnProfessorAmbComentariUseCase, edu.ub.projecte_2ampi.features.usecases.getByIdUseCase getByIdUseCase) {
        this.getPreguntesForProfessors = getPreguntesForProfessors;
        this.getProfessorByAssignaturaUseCase = getProfessorByAssignaturaUseCase;
        this.guardarValoracioUseCase = guardarValoracioUseCase;
        this.valorarUnProfessorAmbComentariUseCase = valorarUnProfessorAmbComentariUseCase;
        this.getByIdUseCase = getByIdUseCase;
    }

    public Observable<List<PreguntaPO>> getPreguntes(TipusValoracio tipusValoracio) {
        return getPreguntesForProfessors.execute(tipusValoracio)
                .subscribeOn(Schedulers.io())
                .map(preguntes -> DomainToPOMapper.mapList(preguntes, PreguntaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<ProfessorPO>> getProfessorsFromAssignatura(String idAssignatura) {
        return getProfessorByAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .map(professors-> DomainToPOMapper.mapList(professors, ProfessorPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Obté el nom del professor a partir del seu ID
     *
     * @param idProfessor ID del professor
     * @return Nom del professor
     */

    public Observable<String> getProfessorFromID(String idProfessor) {
        return getByIdUseCase.execute(idProfessor)
                .subscribeOn(Schedulers.io())
                .map(professor -> professor.getNom())
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Obté un usuari a partir del seu ID
     *
     * @param idUser ID de l'usuari
     * @return Observable amb l'usuari
     */
    public Observable<ProfessorPO> getUserById(String idUser){
        return getByIdUseCase.execute(idUser)
                .subscribeOn(Schedulers.io())
                .map(user -> DomainToPOMapper.mapObject(user, ProfessorPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Guarda la valoració d'un professor
     *
     * @param valoracio Valoració a guardar
     */
    public Completable guardarValoracio(ValoracioNumericaPO valoracio) {
        ValPOToValDomainMapper mapper = new ValPOToValDomainMapper();
        return guardarValoracioUseCase.execute(mapper.mapToDomain(valoracio))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Completable ValoracioAmbComentari(ComentariPO comentari){
        ComentariPOToComentariDomainMapper mapper = new ComentariPOToComentariDomainMapper();
        return valorarUnProfessorAmbComentariUseCase.execute(mapper.mapToDomain(comentari))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }

    /**
     * Comprova si el comentari conté llenguatge groller (és apte per ser enviat)
     *
     * @param comentari Comentari a comprovar
     * @return true si el comentari no conté llenguatge groller, false en cas contrari
     */
    public boolean comprovaMissatge(ComentariPO comentari) {
        String text = comentari.getComentari();
        String textNormalitzat = text.toLowerCase().replaceAll("[^a-zA-Z0-9 ]", ""); // Neteja el text
        for (String paraula : textNormalitzat.split(" ")) {
            if (PARAULES_GROLLERES.contains(paraula)) {
                return false;
            }
        }
        return true;
    }

}
