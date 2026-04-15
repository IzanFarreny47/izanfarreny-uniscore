package edu.ub.projecte_2ampi.features.usecases;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public interface GetLlistaValoracionsUseCase {
    /**
     * Obté les valoracions d'una assignatura
     *
     * @param idAssignatura id de l'assignatura
     * @return Single amb la llista de valoracions
     */
    Observable<List<ValoracioNumerica>> execute(String idAssignatura, TipusValoracio tipusValoracio);
}
