package edu.ub.projecte_2ampi.features.usecases.implementations;

import edu.ub.projecte_2ampi.domain.Joc.Card;
import edu.ub.projecte_2ampi.domain.Joc.GameState;
import edu.ub.projecte_2ampi.features.repository.SolitaireRepository;
import edu.ub.projecte_2ampi.features.usecases.DrawCardUseCase;
import io.reactivex.rxjava3.core.Observable;

public class DrawCardUseCaseImpl implements DrawCardUseCase {
    private final SolitaireRepository repository;

    public DrawCardUseCaseImpl(SolitaireRepository repository) {
        this.repository = repository;
    }

    /**
     * 1. Saca una carta del mazo (drawPile).
     * 2. La voltea y la añade al descarte (discardPile).
     * 3. Persiste el estado.
     *
     * La UI de SimpleSolitaire deberá renderizar únicamente discardPile.
     */
    @Override
    public Observable<GameState> execute() {
        return Observable.fromCallable(() -> {
            GameState state = repository.getGameState();

            if (!state.drawPile.isEmpty()) {
                // Robar una carta del mazo
                var card = state.drawPile.pop();
                card.faceUp = true;
                state.discardPile.push(card);
            } else if (!state.discardPile.isEmpty()) {
                // Si el mazo está vacío, reciclar las cartas del descarte
                var tempStack = new java.util.Stack<Card>();
                while (!state.discardPile.isEmpty()) {
                    var card = state.discardPile.pop();
                    card.faceUp = false;
                    tempStack.push(card);  // Para mantener el orden inverso
                }
                // Opcional: Collections.shuffle(tempStack);  // Si quieres barajarlas

                while (!tempStack.isEmpty()) {
                    state.drawPile.push(tempStack.pop());
                }
            }

            repository.saveGameState(state);
            return state;
        });
    }
}