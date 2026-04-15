package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.Pregunta;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.PreguntesRepository;
import edu.ub.projecte_2ampi.features.usecases.GetPreguntesByClasseUseCase;
import io.reactivex.rxjava3.core.Observable;

public class GetPreguntesByClasseUseCaseImpl implements GetPreguntesByClasseUseCase {
    private final PreguntesRepository preguntesRepository;

    public GetPreguntesByClasseUseCaseImpl(PreguntesRepository preguntesRepository) {
        this.preguntesRepository = preguntesRepository;
    }

    @Override
    public Observable<List<Pregunta>> execute(String idClass) {
        return preguntesRepository.getbyTipus(TipusValoracio.valueOf(idClass));
    }
}
