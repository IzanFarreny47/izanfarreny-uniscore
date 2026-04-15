package edu.ub.projecte_2ampi.presentation.POS.mappers;


import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

import edu.ub.projecte_2ampi.domain.Joc.Card;
import edu.ub.projecte_2ampi.domain.Joc.GameState;
import edu.ub.projecte_2ampi.presentation.POS.CardPO;
import edu.ub.projecte_2ampi.presentation.POS.GameStatePO;

public class DomainToPOMapperEE {


        public static CardPO mapCard(Card card) {
            return new CardPO(
                    card.display(),
                    card.faceUp,
                    card.isRed()
            );
        }

        public static GameStatePO mapGameState(GameState gameState) {
            GameStatePO po = new GameStatePO();

            // Mapear tableau: lista de listas de cartas
            List<List<CardPO>> tableauMapped = gameState.tableau.stream()
                    .map(stack -> stack.stream()
                            .map(DomainToPOMapperEE::mapCard)
                            .collect(Collectors.toList()))
                    .collect(Collectors.toList());

            po.setTableau(tableauMapped);

            // Mapear drawPile
            po.setDrawPile(gameState.drawPile.stream()
                    .map(DomainToPOMapperEE::mapCard)
                    .collect(Collectors.toList()));

            // Mapear discardPile
            po.setDiscardPile(gameState.discardPile.stream()
                    .map(DomainToPOMapperEE::mapCard)
                    .collect(Collectors.toList()));
            // Mapear discardPile
            List<List<CardPO>> foundationsMapped = gameState.foundations.stream()
                    .map(stack -> stack.stream()
                            .map(DomainToPOMapperEE::mapCard)
                            .collect(Collectors.toList()))
                    .collect(Collectors.toList());

            po.setFoundations(foundationsMapped);


            return po;
        }
    }