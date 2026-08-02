package com.clashroyale.clashchecker.infrastructure.adapter;

import com.clashroyale.clashchecker.application.dto.CowardRatingResponse;
import com.clashroyale.clashchecker.application.dto.CreateDeckRequest;
import com.clashroyale.clashchecker.application.dto.service.DeckDTO;
import com.clashroyale.clashchecker.application.service.CowardRatingService;
import com.clashroyale.clashchecker.application.service.DeckService;
import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.CowardCardScore;
import com.clashroyale.clashchecker.domain.model.CowardRating;
import com.clashroyale.clashchecker.domain.model.Deck;
import com.clashroyale.clashchecker.domain.port.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/decks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DeckController {

    private final DeckService deckService;
    private final CardRepository cardRepository;
    private final CowardRatingService cowardRatingService;

    @GetMapping("/random")
    public ResponseEntity<DeckDTO> generateRandomDeck() {
        Deck deck = deckService.generateRandomDeck();
        return ResponseEntity.ok(deckService.convertToDTO(deck));
    }

    @GetMapping("/balanced")
    public ResponseEntity<DeckDTO> generateBalancedDeck() {
        Deck deck = deckService.generateBalancedDeck();
        return ResponseEntity.ok(deckService.convertToDTO(deck));
    }

    @PostMapping("/custom")
    public ResponseEntity<DeckDTO> createCustomDeck(@RequestBody CreateDeckRequest request) {
        Deck deck = deckService.createCustomDeck(request.getCardIds(), request.getDeckName());
        return ResponseEntity.ok(deckService.convertToDTO(deck));
    }

    @GetMapping("/most-coward")
    public ResponseEntity<CowardRatingResponse> generateMostCowardDeck() {
        List<Card> allCards = cardRepository.findAllCards();

        // Filtrar cartas con elixir cost válido
        allCards = allCards.stream()
                .filter(c -> c.getElixirCost() != null && c.getElixirCost() > 0)
                .collect(Collectors.toList());

        // Ordenar por puntaje de cobardía descendente
        allCards.sort((a, b) -> Integer.compare(
                CowardCardScore.getScoreForCard(b.getName()),
                CowardCardScore.getScoreForCard(a.getName())
        ));

        // Seleccionar las 8 más cobardes, priorizando combos
        List<Card> cowardDeck = selectMostCowardDeck(allCards);

        CowardRating rating = cowardRatingService.calculateCowardRating(cowardDeck);

        List<CowardRatingResponse.CowardCardInfo> cardInfos = cowardDeck.stream()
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

    private List<Card> selectMostCowardDeck(List<Card> sortedCards) {
        // Intentar incluir las cartas que forman los combos más potentes
        Set<String> mustHave = new LinkedHashSet<>(Arrays.asList(
                "Mega Knight", "Elite Barbarians", "Rage",  // MK + Ebarbs + Rage = máximo combo
                "Balloon", "Freeze",                         // Balloon Freeze
                "Electro Giant", "Wizard", "Witch"           // Completar con tier alto
        ));

        List<Card> selected = new ArrayList<>();

        // Primero intentar agregar las must-have
        for (String name : mustHave) {
            if (selected.size() >= 8) break;
            sortedCards.stream()
                    .filter(c -> c.getName().equalsIgnoreCase(name))
                    .findFirst()
                    .ifPresent(selected::add);
        }

        // Si no se llenó con must-have, completar con las de mayor score
        for (Card card : sortedCards) {
            if (selected.size() >= 8) break;
            if (!selected.contains(card)) {
                selected.add(card);
            }
        }

        return selected.stream().limit(8).collect(Collectors.toList());
    }
}
