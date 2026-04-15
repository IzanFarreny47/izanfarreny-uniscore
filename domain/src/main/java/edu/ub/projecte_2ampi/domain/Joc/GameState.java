// GameState.java (domain/model)
package edu.ub.projecte_2ampi.domain.Joc;

import java.util.*;

public class GameState {
    public List<Card> deck = new ArrayList<>();
    public Stack<Card> drawPile = new Stack<>();
    public Stack<Card> discardPile = new Stack<>();
    public List<Stack<Card>> tableau = new ArrayList<>();
    public List<Stack<Card>> foundations = new ArrayList<>();

    public GameState() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (int i = 1; i <= 13; i++) {
                deck.add(new Card(suit, i));
            }
        }
        Collections.shuffle(deck);

        for (int i = 0; i < 7; i++) {
            Stack<Card> pile = new Stack<>();
            for (int j = 0; j <= i; j++) {
                Card card = deck.remove(deck.size() - 1);
                if (j == i) card.faceUp = true;
                pile.push(card);
            }
            tableau.add(pile);
        }

        for (int i = 0; i < 4; i++) {
            foundations.add(new Stack<>());
        }

        drawPile.addAll(deck);
    }

    public boolean canMoveToFoundation(Card card, Stack<Card> foundation) {
        if (foundation.isEmpty()) return card.value == 1;
        Card top = foundation.peek();
        return top.suit == card.suit && card.value == top.value + 1;
    }

    public boolean canPlaceOn(Card base, Card moving) {
        return base.faceUp && base.value == moving.value + 1 && base.isRed() != moving.isRed();
    }
    public boolean canPlaceOnPile(Stack<Card> pile, Card moving) {
        if (pile.isEmpty()) {
            // Solo se permite poner un Rey en una pila vacía
            return moving.value == 13;
        } else {
            return canPlaceOn(pile.peek(), moving);
        }
    }
}