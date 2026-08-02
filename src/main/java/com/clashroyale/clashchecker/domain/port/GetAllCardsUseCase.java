package com.clashroyale.clashchecker.domain.port;

import com.clashroyale.clashchecker.domain.model.Card;

import java.util.List;

public interface GetAllCardsUseCase {
    List<Card> getAllCards();
}