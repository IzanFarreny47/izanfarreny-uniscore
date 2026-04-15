package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByAssignaturaUseCase;
import io.reactivex.rxjava3.core.Observable;

public class GetPreguntesByAssignaturaUseCaseImpl implements GetPreguntesByAssignaturaUseCase {
    private final PreguntesRepository preguntesRepository;

    public GetPreguntesByAssignaturaUseCaseImpl(PreguntesRepository preguntesRepository) {
        this.preguntesRepository = preguntesRepository;
    }

    @Override
    public Observable<List<Pregunta>> execute(String idClass) {
        return preguntesRepository.getbyTipus(TipusValoracio.ASSIGNATURA);
    }
}
