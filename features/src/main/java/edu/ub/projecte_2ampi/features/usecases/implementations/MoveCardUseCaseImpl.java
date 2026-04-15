package edu.ub.projecte_2ampi.features.usecases.implementations;


import java.util.Stack;

import edu.ub.projecte_2ampi.domain.Joc.Card;
import edu.ub.projecte_2ampi.domain.Joc.GameState;
import edu.ub.projecte_2ampi.features.repository.SolitaireRepository;
import edu.ub.projecte_2ampi.features.usecases.MoveCardUseCase;
import io.reactivex.rxjava3.core.Observable;

/**
 * Mueve una secuencia de cartas desde una pila a otra,
 * respetando las reglas (alternar color, valor descendente, voltear carta).
 */
public class MoveCardUseCaseImpl implements MoveCardUseCase {
    private final SolitaireRepository repository;

    public MoveCardUseCaseImpl(SolitaireRepository repository) {
        this.repository = repository;
    }

    public Observable<GameState> execute(int fromPile, int fromIndex, int toPile) {
        return Observable.fromCallable(() -> {
            GameState state = repository.getGameState();
            // ✅ 0. Mover a fundación (palo) si toPile >= 100
            if (toPile >= 100 && toPile < 104) {
                int foundationIndex = toPile - 100;
                Stack<Card> foundation = state.foundations.get(foundationIndex);

                Card selected;

                if (fromPile == -1) { // Desde descarte
                    if (state.discardPile.isEmpty() || fromIndex < 0 || fromIndex >= state.discardPile.size()) {
                        throw new IndexOutOfBoundsException("Índice de descarte inválido");
                    }
                    selected = state.discardPile.get(fromIndex);
                } else {
                    Stack<Card> source = state.tableau.get(fromPile);
                    if (fromIndex < 0 || fromIndex >= source.size()) {
                        throw new IndexOutOfBoundsException("Índice de carta inválido");
                    }
                    selected = source.get(fromIndex);
                }

                if (state.canMoveToFoundation(selected, foundation)) {
                    if (fromPile == -1) {
                        state.discardPile.remove(fromIndex);
                    } else {
                        Stack<Card> source = state.tableau.get(fromPile);
                        source.remove(fromIndex);
                        if (!source.isEmpty()) {
                            source.peek().faceUp = true;
                        }
                    }

                    foundation.push(selected);
                    repository.saveGameState(state);
                }

                return state;
            }
            // ✅ 1. Mover desde el descarte
            if (fromPile == -1) {
                var discard = state.discardPile;
                if (discard.isEmpty() || fromIndex < 0 || fromIndex >= discard.size()) {
                    throw new IndexOutOfBoundsException("Índice de descarte inválido: " + fromIndex);
                }

                Card selected = discard.get(fromIndex);
                var dest = state.tableau.get(toPile);

                if (dest.isEmpty() || state.canPlaceOn(dest.peek(), selected)) {
                    discard.remove(fromIndex);
                    dest.push(selected);
                    repository.saveGameState(state);
                }

                return state;
            }

            // ✅ 2. Mover desde el tableau
            if (fromPile < 0 || fromPile >= state.tableau.size()) {
                throw new IndexOutOfBoundsException("Índice de pila inválido: " + fromPile);
            }

            var source = state.tableau.get(fromPile);
            var dest = state.tableau.get(toPile);

            if (fromIndex < 0 || fromIndex >= source.size()) {
                throw new IndexOutOfBoundsException("Índice de carta inválido: " + fromIndex);
            }

            Card selected = source.get(fromIndex);

            if (dest.isEmpty()) {
                if (selected.value == 13) { // Solo se puede poner un Rey en pila vacía
                    // Permitir mover
                    var temp = new Stack<Card>();
                    while (!source.isEmpty() && source.peek() != selected) {
                        temp.push(source.pop());
                    }
                    temp.push(source.pop());
                    while (!temp.isEmpty()) {
                        dest.push(temp.pop());
                    }
                    if (!source.isEmpty()) {
                        source.peek().faceUp = true;
                    }
                    repository.saveGameState(state);
                }
            } else if (state.canPlaceOn(dest.peek(), selected)) {
                // Lógica actual para pila no vacía
                var temp = new Stack<Card>();
                while (!source.isEmpty() && source.peek() != selected) {
                    temp.push(source.pop());
                }
                temp.push(source.pop());
                while (!temp.isEmpty()) {
                    dest.push(temp.pop());
                }
                if (!source.isEmpty()) {
                    source.peek().faceUp = true;
                }
                repository.saveGameState(state);
            }

            return state;
        });
    }
}