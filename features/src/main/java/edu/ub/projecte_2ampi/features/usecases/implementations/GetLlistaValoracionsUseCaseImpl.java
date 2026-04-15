package edu.ub.projecte_2ampi.features.usecases.implementations;

import java.util.List;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.GetLlistaValoracionsUseCase;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;

public class GetLlistaValoracionsUseCaseImpl implements GetLlistaValoracionsUseCase {
    private final ValoracioNumericaRepository valoracioNumericaRepository;

    public GetLlistaValoracionsUseCaseImpl(ValoracioNumericaRepository valoracioNumericaRepository){
        this.valoracioNumericaRepository = valoracioNumericaRepository;
    }

    @Override
    public Observable<List<ValoracioNumerica>> execute(String idAssignatura,
                                                       TipusValoracio tipusValoracio) {
        Observable<List<ValoracioNumerica>> val = valoracioNumericaRepository.getValoracionsPerTipus(idAssignatura, tipusValoracio).toObservable();
        return val;
    }
}
