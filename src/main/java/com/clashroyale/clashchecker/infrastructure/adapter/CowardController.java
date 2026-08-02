package com.clashroyale.clashchecker.infrastructure.adapter;

import com.clashroyale.clashchecker.application.dto.CowardRatingResponse;
import com.clashroyale.clashchecker.application.dto.CreateDeckRequest;
import com.clashroyale.clashchecker.application.service.CowardRatingService;
import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.CowardCardScore;
import com.clashroyale.clashchecker.domain.model.CowardRating;
import com.clashroyale.clashchecker.domain.port.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/decks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CowardController {

    private final CowardRatingService cowardRatingService;
    private final CardRepository cardRepository;

    @PostMapping("/coward-rating")
    public ResponseEntity<CowardRatingResponse> getCowardRating(@RequestBody CreateDeckRequest request) {
        if (request.getCardIds() == null || request.getCardIds().size() != 8) {
            return ResponseEntity.badRequest().build();
        }

        List<Card> allCards = cardRepository.findAllCards();
        List<Card> selectedCards = new ArrayList<>();

        for (Integer cardId : request.getCardIds()) {
            Card card = allCards.stream()
                    .filter(c -> c.getId().equals(cardId))
                    .findFirst()
                    .orElse(null);
            if (card != null) {
                selectedCards.add(card);
            }
        }

        if (selectedCards.size() != 8) {
            return ResponseEntity.badRequest().build();
        }

        CowardRating rating = cowardRatingService.calculateCowardRating(selectedCards);

        // Construir response con info de cartas
        List<CowardRatingResponse.CowardCardInfo> cardInfos = selectedCards.stream()
                .map(card -> CowardRatingResponse.CowardCardInfo.builder()
                        .id(String.valueOf(card.getId()))
                        .name(card.getName())
                        .elixirCost(card.getElixirCost())
                        .rarity(card.getRarity())
                        .imageUrl(card.getIconUrls() != null ? card.getIconUrls().getMedium() : null)
                        .cowardScore(CowardCardScore.getScoreForCard(card.getName()))
                        .roast(CowardCardScore.getRoastForCard(card.getName()))
                        .build())
                .collect(Collectors.toList());

        CowardRatingResponse response = CowardRatingResponse.builder()
                .totalScore(rating.getTotalScore())
                .percentage(rating.getPercentage())
                .title(rating.getTitle())
                .roastMessage(rating.getRoastMessage())
                .emoji(rating.getEmoji())
                .cardRoasts(rating.getCardRoasts())
                .comboBonus(rating.getComboBonus())
                .cardScores(rating.getCardScores())
                .comboPoints(rating.getComboPoints())
                .recommendation(rating.getRecommendation())
                .cards(cardInfos)
                .build();

        return ResponseEntity.ok(response);
    }
}
