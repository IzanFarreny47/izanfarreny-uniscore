package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByEvaluationMethodUseCase;
import io.reactivex.rxjava3.core.Observable;

public class GetPreguntesByEvaluationMethodUseCaseImpl implements GetPreguntesByEvaluationMethodUseCase {
    private final PreguntesRepository preguntesRepository;

    public GetPreguntesByEvaluationMethodUseCaseImpl(PreguntesRepository preguntesRepository) {
        this.preguntesRepository = preguntesRepository;
    }

    @Override
    public Observable<List<Pregunta>> execute(String idMetVal) {
        return preguntesRepository.getbyTipus(TipusValoracio.valueOf(idMetVal));
    }
}
