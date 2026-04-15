package edu.ub.projecte_2ampi.presentation.ViewModel;

import androidx.lifecycle.ViewModel;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.usecases.GetLlistaValoracionsUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByAssignaturaUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByClasseUseCase;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByEvaluationMethodUseCase;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.POS.mappers.DomainToPOMapper;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class EstadistiquesViewModel extends ViewModel {
    private final GetLlistaValoracionsUseCase getLlistaValoracionsUseCase;
    private final GetPreguntesByAssignaturaUseCase getPreguntesByAssignaturaUseCase;
    private final GetPreguntesByClasseUseCase getPreguntesByClasseUseCase;
    private final GetPreguntesByEvaluationMethodUseCase getPreguntesByEvaluationMethodUseCase;

    private Map<String, Map<String, List<ValoracioNumericaPO>>> MapaValoracions = new HashMap<>();

    private String idAssignatura;
    public EstadistiquesViewModel(GetLlistaValoracionsUseCase getLlistaValoracionsUseCase,
                                  GetPreguntesByAssignaturaUseCase getPreguntesByAssignaturaUseCase,
                                  GetPreguntesByClasseUseCase getPreguntesByClasseUseCase,
                                  GetPreguntesByEvaluationMethodUseCase getPreguntesByEvaluationMethodUseCase){
        this.getLlistaValoracionsUseCase = getLlistaValoracionsUseCase;
        this.getPreguntesByAssignaturaUseCase = getPreguntesByAssignaturaUseCase;
        this.getPreguntesByClasseUseCase = getPreguntesByClasseUseCase;
        this.getPreguntesByEvaluationMethodUseCase = getPreguntesByEvaluationMethodUseCase;
    }

    /**
     * Get the valoracions from the use case and map them to PO
     */
    public Observable<List<ValoracioNumericaPO>> getValoracionsAssignatura() {
        return getLlistaValoracionsUseCase.execute(idAssignatura, TipusValoracio.ASSIGNATURA)
                .subscribeOn(Schedulers.io())
                .map(valoracions -> DomainToPOMapper.mapList(valoracions,
                        ValoracioNumericaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<ValoracioNumericaPO>> getValoracionsMetodes(){
        return getLlistaValoracionsUseCase.execute(idAssignatura, TipusValoracio.METODE_AVALUACIO)
            .subscribeOn(Schedulers.io())
            .map(valoracions -> DomainToPOMapper.mapList(valoracions,
                    ValoracioNumericaPO.class))
            .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<ValoracioNumericaPO>> getValoracionsClasse() {
        return getLlistaValoracionsUseCase.execute(idAssignatura, TipusValoracio.CLASSE)
                .subscribeOn(Schedulers.io())
                .map(valoracions -> DomainToPOMapper.mapList(valoracions,
                        ValoracioNumericaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<PreguntaPO>> getPreguntesByAssignatura() {
        return getPreguntesByAssignaturaUseCase.execute(idAssignatura)
                .subscribeOn(Schedulers.io())
                .map(preguntes -> DomainToPOMapper.mapList(preguntes, PreguntaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<PreguntaPO>> getPreguntesByClasse(String idClasse) {
        return getPreguntesByClasseUseCase.execute(idClasse)
                .subscribeOn(Schedulers.io())
                .map(preguntes -> DomainToPOMapper.mapList(preguntes, PreguntaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    public Observable<List<PreguntaPO>> getPreguntesByMetodeAvaluacio(String idMetode) {
        return getPreguntesByEvaluationMethodUseCase.execute(idMetode)
                .subscribeOn(Schedulers.io())
                .map(preguntes -> DomainToPOMapper.mapList(preguntes, PreguntaPO.class))
                .observeOn(AndroidSchedulers.mainThread());
    }

    // Càlcul de la mitjana
    public float calcularMitjana(List<Float> valoracions) {
        return (float) valoracions.stream().mapToDouble(Float::doubleValue).average().orElse(0.0);
    }

    // Càlcul Mediana
    public float calcularMediana(List<Float> valoracions) {
        if (valoracions == null || valoracions.isEmpty()) {
            return 0.0f;
        }

        Collections.sort(valoracions);
        int mida = valoracions.size();
        if (mida % 2 == 0) {
            return (float) ((valoracions.get(mida / 2 - 1) + valoracions.get(mida / 2)) / 2.0);
        } else {
            return valoracions.get(mida / 2);
        }
    }

    // Càlcul de la desviació estàndard
    public float calcularDesviacioEstandar(List<Float> valoracions, double mitjana) {
        double sumaQuadrats = 0;
        for (float val : valoracions) {
            sumaQuadrats += Math.pow(val - mitjana, 2);
        }
        return (float) Math.sqrt(sumaQuadrats / valoracions.size());
    }

    public void setIdAssignatura(String idAssignatura) {
        this.idAssignatura = idAssignatura;
    }
}
