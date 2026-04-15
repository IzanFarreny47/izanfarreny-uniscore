package edu.ub.projecte_2ampi.features.usecases;

import edu.ub.projecte_2ampi.domain.Joc.GameState;
import io.reactivex.rxjava3.core.Observable;

public interface MoveCardUseCase {
    Observable<GameState> execute(int fromPile, int fromIndex, int toPile);
}
