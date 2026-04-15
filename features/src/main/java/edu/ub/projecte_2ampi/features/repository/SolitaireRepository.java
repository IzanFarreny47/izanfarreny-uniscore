package edu.ub.projecte_2ampi.features.repository;

import edu.ub.projecte_2ampi.domain.Joc.GameState;

public interface SolitaireRepository {
    GameState getGameState();
    void saveGameState(GameState gameState);
    void resetGame();
}