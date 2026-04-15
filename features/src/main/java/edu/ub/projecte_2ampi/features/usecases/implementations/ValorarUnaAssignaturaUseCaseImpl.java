package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.ValorarUnaAssignaturaUseCase;
import io.reactivex.rxjava3.core.Completable;

public class ValorarUnaAssignaturaUseCaseImpl implements ValorarUnaAssignaturaUseCase {

    private final ValoracioNumericaRepository valoracioNumericaRepository;

    public ValorarUnaAssignaturaUseCaseImpl(ValoracioNumericaRepository valoracioNumericaRepository){
        this.valoracioNumericaRepository = valoracioNumericaRepository;
    }

    public Completable execute(String id_professor, String id_alumne,
                               String id_pregunta,
                               String tipus, double valoracio, String id_assignatura) {

        TipusValoracio tipusValoracio = null;

        try {
            tipusValoracio = TipusValoracio.valueOf("ASSIGNATURA");
        } catch (IllegalArgumentException e) {

        }
        ValoracioNumerica valoracioNumerica = new ValoracioNumerica(
                id_alumne,
                id_pregunta,
                id_professor,
                tipusValoracio,
                valoracio,
                id_assignatura,
                0
        );
        return valoracioNumericaRepository.add(valoracioNumerica);
    }
}