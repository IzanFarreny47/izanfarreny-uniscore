package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.Valoracions.ValoracioNumerica;
import edu.ub.projecte_2ampi.features.repository.ValoracioNumericaRepository;
import edu.ub.projecte_2ampi.features.usecases.GuardarValoracioUseCase;
import io.reactivex.rxjava3.core.Completable;

public class GuardarValoracioUseCaseImpl implements GuardarValoracioUseCase {
    private final ValoracioNumericaRepository valRepo;
    private String a;
    public GuardarValoracioUseCaseImpl(ValoracioNumericaRepository valRepo) {
        this.valRepo = valRepo;
    }

    @Override
    public Completable execute(ValoracioNumerica valoracio) {
        return valRepo.add(valoracio)
                .doOnSubscribe(disposable ->
                        //Log.d(TAG, "Iniciando guardado para: " + valoracio.toString()))
                        a = "1")
                .doOnComplete(() ->
                        //Log.d(TAG, "Guardado completado para ID: " + valoracio.getId()))
                        a = "2")
                .doOnError(error ->
                        //Log.e(TAG, "Error al guardar: " + error.getMessage()));
                        a = "3");
    }
}
