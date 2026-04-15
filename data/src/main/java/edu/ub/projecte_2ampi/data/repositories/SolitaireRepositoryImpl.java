package edu.ub.projecte_2ampi.data.repositories;

import edu.ub.projecte_2ampi.domain.Joc.GameState;
import edu.ub.projecte_2ampi.features.repository.SolitaireRepository;

public class SolitaireRepositoryImpl implements SolitaireRepository {

    private GameState currentGameState;

    @Override
    public GameState getGameState() {
        if (currentGameState == null) {
            currentGameState = new GameState(); // inicia partida nueva
        }
        return currentGameState;
    }

    @Override
    public void saveGameState(GameState gameState) {
        this.currentGameState = gameState;
    }

    @Override
    public void resetGame() {
        currentGameState = new GameState();
    }
}