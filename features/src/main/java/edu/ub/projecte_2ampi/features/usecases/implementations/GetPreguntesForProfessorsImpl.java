package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesForProfessors;
import io.reactivex.rxjava3.core.Observable;

public class GetPreguntesForProfessorsImpl implements GetPreguntesForProfessors {
// Atributs

    private final PreguntesRepository preguntesRepository;

    public GetPreguntesForProfessorsImpl(PreguntesRepository preguntesRepository) {
        this.preguntesRepository = preguntesRepository;
    }


    @Override
    public Observable<List<Pregunta>> execute(TipusValoracio tipusValoracio) {
        return preguntesRepository.getbyTipus(tipusValoracio);
    }
}
