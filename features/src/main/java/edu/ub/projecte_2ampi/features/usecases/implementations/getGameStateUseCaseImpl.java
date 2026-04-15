package edu.ub.projecte_2ampi.features.usecases.implementations;


import edu.ub.projecte_2ampi.domain.Joc.GameState;
import edu.ub.projecte_2ampi.features.repository.SolitaireRepository;
import edu.ub.projecte_2ampi.features.usecases.getGameStateUseCase;
import io.reactivex.rxjava3.core.Observable;



import io.reactivex.rxjava3.core.Observable;

public class getGameStateUseCaseImpl implements getGameStateUseCase {
    private final SolitaireRepository repository;


    public getGameStateUseCaseImpl(SolitaireRepository repository) {
        this.repository = repository;
    }

    /** Obtiene (o inicia) el estado de la partida. */
    public Observable<GameState> execute() {
        return Observable.fromCallable(repository::getGameState);
    }
}