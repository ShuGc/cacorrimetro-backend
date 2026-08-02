package com.clashroyale.clashchecker.application.service;


import com.clashroyale.clashchecker.application.dto.service.CardDTO;
import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.port.CardRepository;
import com.clashroyale.clashchecker.domain.port.GetAllCardsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService implements GetAllCardsUseCase {

    private final CardRepository cardRepository;

    @Override
    public List<Card> getAllCards() {
        return cardRepository.findAllCards();
    }

    public List<CardDTO> getAllCardsDTO() {
        List<Card> cards = cardRepository.findAllCards();
        return cards.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private CardDTO mapToDTO(Card card) {
        return CardDTO.builder()
                .id(String.valueOf(card.getId()))
                .name(card.getName())
                .maxLevel(card.getMaxLevel())
                .maxEvolutionLevel(card.getMaxEvolutionLevel())
                .elixirCost(card.getElixirCost())
                .rarity(card.getRarity())
                .imageUrl(card.getIconUrls() != null ? card.getIconUrls().getMedium() : null)
                .evolutionImageUrl(card.getIconUrls() != null ? card.getIconUrls().getEvolutionMedium() : null)
                .build();
    }
}