package com.clashroyale.clashchecker.domain.port;

import com.clashroyale.clashchecker.domain.model.Deck;

import java.util.List;

public interface CreateCustomDeckUseCase {
    Deck createCustomDeck(List<Integer> cardIds, String deckName);
}
