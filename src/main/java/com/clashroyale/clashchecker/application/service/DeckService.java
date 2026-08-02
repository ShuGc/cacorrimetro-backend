package com.clashroyale.clashchecker.application.service;


import com.clashroyale.clashchecker.application.dto.service.CardDTO;
import com.clashroyale.clashchecker.application.dto.service.DeckDTO;
import com.clashroyale.clashchecker.application.dto.service.DeckRatingDTO;
import com.clashroyale.clashchecker.application.dto.service.DeckStatsDTO;
import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.Deck;
import com.clashroyale.clashchecker.domain.model.DeckRating;
import com.clashroyale.clashchecker.domain.model.DeckStats;
import com.clashroyale.clashchecker.domain.model.CardCategory;
import com.clashroyale.clashchecker.domain.port.CardRepository;
import com.clashroyale.clashchecker.domain.port.CreateCustomDeckUseCase;
import com.clashroyale.clashchecker.domain.port.GenerateRandomDeckUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeckService implements GenerateRandomDeckUseCase, CreateCustomDeckUseCase {

    private final CardRepository cardRepository;
    private final DeckRatingService deckRatingService;
    private final CardCategorizationService categorizationService;
    private static final int DECK_SIZE = 8;

    @Override
    public Deck generateRandomDeck() {
        List<Card> allCards = cardRepository.findAllCards();

        // Selección completamente aleatoria
        Collections.shuffle(allCards);
        List<Card> selectedCards = allCards.stream()
                .limit(DECK_SIZE)
                .collect(Collectors.toList());

        return buildDeck(selectedCards, "Random Deck");
    }

    @Override
    public Deck generateBalancedDeck() {
        List<Card> allCards = cardRepository.findAllCards();

        // Filtrar cartas válidas (con elixirCost no nulo y > 0)
        allCards = allCards.stream()
                .filter(card -> card.getElixirCost() != null && card.getElixirCost() > 0)
                .collect(Collectors.toList());

        // Clasificar todas las cartas por categoría
        Map<CardCategory, List<Card>> cardsByCategory = new EnumMap<>(CardCategory.class);
        for (CardCategory category : CardCategory.values()) {
            cardsByCategory.put(category, new ArrayList<>());
        }
        for (Card card : allCards) {
            CardCategory category = categorizationService.categorizeCard(card);
            cardsByCategory.get(category).add(card);
        }

        // Shuffle cada categoría para variedad
        cardsByCategory.values().forEach(Collections::shuffle);

        List<Card> selectedCards = new ArrayList<>();
        Random random = new Random();

        /*
         * Estructura de un mazo balanceado según la comunidad competitiva:
         * 1. Win Condition (1 carta) - La carta que daña torres
         * 2. Big Spell (1 carta) - Fireball, Poison, Lightning, Rocket
         * 3. Small Spell (1 carta) - Log, Zap, Arrows, Snowball
         * 4. Anti-Air (1-2 cartas) - Musketeer, Mega Minion, etc.
         * 5. Tank/Mini-tank (1 carta) - Knight, Valkyrie, etc.
         * 6. Support (1 carta) - Utility/cycle
         * 7. Flex slots (1-2) - Completar con building o swarm o más support
         *
         * Objetivo de elixir promedio: 3.0 - 4.2
         */

        // 1. Win Condition (obligatorio - preferir costo <= 7 para mantener promedio bajo)
        List<Card> winConditions = cardsByCategory.getOrDefault(CardCategory.WIN_CONDITION, new ArrayList<>());
        List<Card> affordableWinCons = winConditions.stream()
                .filter(c -> c.getElixirCost() <= 7)
                .collect(Collectors.toList());
        if (!affordableWinCons.isEmpty()) {
            Collections.shuffle(affordableWinCons);
            selectedCards.add(affordableWinCons.get(0));
        } else {
            pickFromCategory(selectedCards, cardsByCategory, CardCategory.WIN_CONDITION, 1);
        }

        // 2. Big Spell (obligatorio)
        pickFromCategory(selectedCards, cardsByCategory, CardCategory.SPELL_BIG, 1);

        // 3. Small Spell (obligatorio)
        pickFromCategory(selectedCards, cardsByCategory, CardCategory.SPELL_SMALL, 1);

        // 4. Anti-Air (2 cartas para buena cobertura aérea)
        pickFromCategory(selectedCards, cardsByCategory, CardCategory.ANTI_AIR, 2);

        // 5. Tank/Mini-tank (1 carta)
        pickFromCategory(selectedCards, cardsByCategory, CardCategory.TANK, 1);

        // 6. Completar los 2 slots restantes con variedad
        // Decidir si agregar building, swarm, o support basado en probabilidad
        List<CardCategory> flexOptions = new ArrayList<>(Arrays.asList(
                CardCategory.BUILDING,
                CardCategory.SWARM,
                CardCategory.SUPPORT
        ));
        Collections.shuffle(flexOptions);

        for (CardCategory flexCategory : flexOptions) {
            if (selectedCards.size() >= DECK_SIZE) break;
            pickFromCategory(selectedCards, cardsByCategory, flexCategory, 1);
        }

        // Si aún faltan cartas (alguna categoría estaba vacía), completar con support/cycle
        while (selectedCards.size() < DECK_SIZE) {
            List<Card> remaining = allCards.stream()
                    .filter(c -> !selectedCards.contains(c))
                    .collect(Collectors.toList());
            if (remaining.isEmpty()) break;
            selectedCards.add(remaining.get(random.nextInt(remaining.size())));
        }

        // Validar costo de elixir promedio y ajustar si es demasiado alto
        double avgCost = selectedCards.stream()
                .mapToInt(Card::getElixirCost)
                .average()
                .orElse(0.0);

        // Si el promedio es > 4.2, intentar reemplazar la carta más cara (que no sea win condition/spell)
        // por una más barata
        if (avgCost > 4.2) {
            optimizeElixirCost(selectedCards, allCards);
        }

        return buildDeck(selectedCards, "Balanced Deck");
    }

    private void pickFromCategory(List<Card> selectedCards, Map<CardCategory, List<Card>> cardsByCategory,
                                   CardCategory category, int count) {
        List<Card> available = cardsByCategory.getOrDefault(category, new ArrayList<>());
        int added = 0;
        for (Card card : available) {
            if (added >= count || selectedCards.size() >= DECK_SIZE) break;
            if (!selectedCards.contains(card)) {
                selectedCards.add(card);
                added++;
            }
        }
    }

    private void optimizeElixirCost(List<Card> selectedCards, List<Card> allCards) {
        // Encontrar la carta más cara que no sea win condition ni spell
        Optional<Card> mostExpensive = selectedCards.stream()
                .filter(c -> {
                    CardCategory cat = categorizationService.categorizeCard(c);
                    return cat != CardCategory.WIN_CONDITION &&
                            cat != CardCategory.SPELL_BIG &&
                            cat != CardCategory.SPELL_SMALL;
                })
                .max(Comparator.comparingInt(Card::getElixirCost));

        if (mostExpensive.isPresent()) {
            Card expensive = mostExpensive.get();
            CardCategory expCategory = categorizationService.categorizeCard(expensive);

            // Buscar reemplazo de la misma categoría pero más barato
            Optional<Card> replacement = allCards.stream()
                    .filter(c -> !selectedCards.contains(c))
                    .filter(c -> categorizationService.categorizeCard(c) == expCategory)
                    .filter(c -> c.getElixirCost() != null && c.getElixirCost() < expensive.getElixirCost())
                    .findFirst();

            if (replacement.isPresent()) {
                selectedCards.remove(expensive);
                selectedCards.add(replacement.get());
            }
        }
    }

    @Override
    public Deck createCustomDeck(List<Integer> cardIds, String deckName) {
        if (cardIds == null || cardIds.size() != DECK_SIZE) {
            throw new IllegalArgumentException("El mazo debe tener exactamente " + DECK_SIZE + " cartas");
        }

        // Verificar que no haya IDs duplicados
        if (cardIds.stream().distinct().count() != DECK_SIZE) {
            throw new IllegalArgumentException("El mazo no puede tener cartas duplicadas");
        }

        List<Card> allCards = cardRepository.findAllCards();
        List<Card> selectedCards = new ArrayList<>();

        for (Integer cardId : cardIds) {
            Card card = allCards.stream()
                    .filter(c -> c.getId().equals(cardId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Carta con ID " + cardId + " no encontrada"));
            selectedCards.add(card);
        }

        return buildDeck(selectedCards, deckName != null ? deckName : "Custom Deck");
    }

    private Deck buildDeck(List<Card> cards, String name) {
        double averageElixir = cards.stream()
                .mapToInt(Card::getElixirCost)
                .average()
                .orElse(0.0);

        DeckStats stats = calculateStats(cards, averageElixir);

        return Deck.builder()
                .id(UUID.randomUUID().toString())
                .name(name)
                .cards(cards)
                .averageElixirCost(Math.round(averageElixir * 10.0) / 10.0)
                .stats(stats)
                .build();
    }

    private DeckStats calculateStats(List<Card> cards, double averageElixir) {
        Map<String, Long> rarityCount = cards.stream()
                .filter(card -> card.getRarity() != null) // ✅ Filtrar nulls
                .collect(Collectors.groupingBy(
                        card -> card.getRarity().toLowerCase(),
                        Collectors.counting()
                ));

        return DeckStats.builder()
                .totalCards(cards.size())
                .averageElixir(Math.round(averageElixir * 10.0) / 10.0)
                .commonCards(rarityCount.getOrDefault("common", 0L).intValue())
                .rareCards(rarityCount.getOrDefault("rare", 0L).intValue())
                .epicCards(rarityCount.getOrDefault("epic", 0L).intValue())
                .legendaryCards(rarityCount.getOrDefault("legendary", 0L).intValue())
                .championCards(rarityCount.getOrDefault("champion", 0L).intValue())
                .build();
    }

    public DeckDTO convertToDTO(Deck deck) {
        // Calcular rating
        DeckRating rating = deckRatingService.rateDeck(deck);

        return DeckDTO.builder()
                .id(deck.getId())
                .name(deck.getName())
                .cards(deck.getCards().stream()
                        .map(this::cardToDTO)
                        .collect(Collectors.toList()))
                .averageElixirCost(deck.getAverageElixirCost())
                .stats(DeckStatsDTO.builder()
                        .totalCards(deck.getStats().getTotalCards())
                        .averageElixir(deck.getStats().getAverageElixir())
                        .commonCards(deck.getStats().getCommonCards())
                        .rareCards(deck.getStats().getRareCards())
                        .epicCards(deck.getStats().getEpicCards())
                        .legendaryCards(deck.getStats().getLegendaryCards())
                        .championCards(deck.getStats().getChampionCards())
                        .build())
                .rating(DeckRatingDTO.builder()
                        .overallRating(rating.getOverallRating())
                        .elixirScore(rating.getElixirScore())
                        .rarityBalance(rating.getRarityBalance())
                        .versatility(rating.getVersatility())
                        .synergy(rating.getSynergy())
                        .recommendation(rating.getRecommendation())
                        .strengths(rating.getStrengths())
                        .weaknesses(rating.getWeaknesses())
                        .build())
                .build();
    }

    private CardDTO cardToDTO(Card card) {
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