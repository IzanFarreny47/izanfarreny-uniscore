package edu.ub.projecte_2ampi.features.usecases.implementations;


import edu.ub.projecte_2ampi.domain.Joc.GameState;
import edu.ub.projecte_2ampi.features.repository.SolitaireRepository;
import edu.ub.projecte_2ampi.features.usecases.ResetGameUseCase;
import io.reactivex.rxjava3.core.Observable;

/** Reinicia la partida a un estado completamente nuevo. */
public class ResetGameUseCaseImpl implements ResetGameUseCase {
    private final SolitaireRepository repository;

    public ResetGameUseCaseImpl(SolitaireRepository repository) {
        this.repository = repository;
    }

    public Observable<GameState> execute() {
        return Observable.fromCallable(() -> {
            repository.resetGame();
            return repository.getGameState();
        });
    }
}