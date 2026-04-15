// Card.java (domain/model)
package edu.ub.projecte_2ampi.domain.Joc;

public class Card {
    public enum Suit { CLUBS, DIAMONDS, HEARTS, SPADES }

    public final Suit suit;
    public final int value; // 1 = A, 11 = J, 12 = Q, 13 = K
    public boolean faceUp;

    public Card(Suit suit, int value) {
        this.suit = suit;
        this.value = value;
        this.faceUp = false;
    }

    public String display() {
        String[] values = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        String valueStr = values[value - 1];
        String suitStr = switch (suit) {
            case CLUBS -> "♣";
            case DIAMONDS -> "♦";
            case HEARTS -> "♥";
            case SPADES -> "♠";
        };
        return valueStr + suitStr;
    }

    public boolean isRed() {
        return suit == Suit.HEARTS || suit == Suit.DIAMONDS;
    }
}