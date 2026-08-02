package com.clashroyale.clashchecker.domain.port;

import com.clashroyale.clashchecker.domain.model.Deck;

public interface GenerateRandomDeckUseCase {
    Deck generateRandomDeck();
    Deck generateBalancedDeck(); // Mazo más balanceado
}
