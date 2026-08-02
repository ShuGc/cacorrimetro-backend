package com.clashroyale.clashchecker.infrastructure.adapter;


import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.IconUrls;
import com.clashroyale.clashchecker.domain.port.CardRepository;
import com.clashroyale.clashchecker.infrastructure.client.ClashRoyaleApiClient;
import com.clashroyale.clashchecker.infrastructure.client.response.CardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class CardRepositoryAdapter implements CardRepository {

    private final ClashRoyaleApiClient apiClient;

    @Override
    public List<Card> findAllCards() {
        List<CardResponse> responses = apiClient.getCards();
        return responses.stream()
                .map(this::mapToCard)
                .collect(Collectors.toList());
    }

    private Card mapToCard(CardResponse response) {
        return Card.builder()
                .name(response.getName())
                .id(response.getId())
                .maxLevel(response.getMaxLevel())
                .maxEvolutionLevel(response.getMaxEvolutionLevel())
                .elixirCost(response.getElixirCost())
                .rarity(response.getRarity())
                .iconUrls(response.getIconUrls() != null ? IconUrls.builder()
                        .medium(response.getIconUrls().getMedium())
                        .evolutionMedium(response.getIconUrls().getEvolutionMedium())
                        .build() : null)
                .build();
    }
}
