package com.clashroyale.clashchecker.application.service;

import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.CardCategory;
import com.clashroyale.clashchecker.domain.model.Deck;
import com.clashroyale.clashchecker.domain.model.DeckRating;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeckRatingService {

    private final CardCategorizationService categorizationService;

    public DeckRating rateDeck(Deck deck) {
        List<Card> cards = deck.getCards();

        Map<CardCategory, Integer> composition = categorizationService.analyzeDeckComposition(cards);
        List<String> compositionIssues = categorizationService.getDeckCompositionIssues(composition);

        double elixirScore = calculateElixirScore(deck.getAverageElixirCost());
        double rarityScore = calculateRarityBalance(deck.getStats());
        double versatilityScore = calculateVersatilityScore(cards);
        double compositionScore = calculateCompositionScore(composition, compositionIssues);

        double overallRating = (elixirScore * 0.25) +
                (rarityScore * 0.15) +
                (versatilityScore * 0.20) +
                (compositionScore * 0.40);

        return DeckRating.builder()
                .overallRating(Math.round(overallRating * 10.0) / 10.0)
                .elixirScore(Math.round(elixirScore * 10.0) / 10.0)
                .rarityBalance(Math.round(rarityScore * 10.0) / 10.0)
                .versatility(Math.round(versatilityScore * 10.0) / 10.0)
                .composition(Math.round(compositionScore * 10.0) / 10.0)
                .recommendation(getRecommendation(overallRating))
                .strengths(identifyStrengths(elixirScore, rarityScore, versatilityScore, compositionScore, composition))
                .weaknesses(identifyWeaknesses(elixirScore, rarityScore, versatilityScore, compositionScore, compositionIssues))
                .deckComposition(composition)
                .build();
    }

    private double calculateElixirScore(double avgElixir) {
        if (avgElixir >= 3.0 && avgElixir <= 4.0) {
            return 10.0;
        } else if (avgElixir >= 2.5 && avgElixir < 3.0) {
            return 8.5;
        } else if (avgElixir > 4.0 && avgElixir <= 4.5) {
            return 8.0;
        } else if (avgElixir > 4.5 && avgElixir <= 5.0) {
            return 6.0;
        } else if (avgElixir < 2.5) {
            return 7.0;
        } else {
            return 4.0;
        }
    }

    private double calculateRarityBalance(com.clashroyale.clashchecker.domain.model.DeckStats stats) {
        int totalCards = stats.getTotalCards();
        if (totalCards == 0) return 0.0;

        int rarityTypes = 0;
        if (stats.getCommonCards() > 0) rarityTypes++;
        if (stats.getRareCards() > 0) rarityTypes++;
        if (stats.getEpicCards() > 0) rarityTypes++;
        if (stats.getLegendaryCards() > 0) rarityTypes++;
        if (stats.getChampionCards() > 0) rarityTypes++;

        int highRarity = stats.getLegendaryCards() + stats.getChampionCards();

        double score = (rarityTypes / 5.0) * 10.0;

        if (highRarity >= 5) {
            score -= 3.0;
        } else if (highRarity >= 3) {
            score -= 1.0;
        }

        return Math.max(0, Math.min(10, score));
    }

    private double calculateVersatilityScore(List<Card> cards) {
        Map<Integer, Integer> costDistribution = new HashMap<>();

        for (Card card : cards) {
            int cost = card.getElixirCost();
            costDistribution.put(cost, costDistribution.getOrDefault(cost, 0) + 1);
        }

        boolean hasLow = costDistribution.keySet().stream().anyMatch(c -> c <= 2);
        boolean hasMid = costDistribution.keySet().stream().anyMatch(c -> c >= 3 && c <= 4);
        boolean hasHigh = costDistribution.keySet().stream().anyMatch(c -> c >= 5);

        int varietyCount = (hasLow ? 1 : 0) + (hasMid ? 1 : 0) + (hasHigh ? 1 : 0);

        return (varietyCount / 3.0) * 10.0;
    }

    private double calculateCompositionScore(Map<CardCategory, Integer> composition, List<String> issues) {
        double score = 10.0;

        score -= issues.size() * 2.0;

        int winConditions = composition.getOrDefault(CardCategory.WIN_CONDITION, 0);
        int antiAir = composition.getOrDefault(CardCategory.ANTI_AIR, 0);
        int spellBig = composition.getOrDefault(CardCategory.SPELL_BIG, 0);
        int spellSmall = composition.getOrDefault(CardCategory.SPELL_SMALL, 0);

        if (winConditions >= 1 && winConditions <= 2) score += 1.0;
        if (antiAir >= 1) score += 1.0;
        if (spellBig >= 1) score += 0.5;
        if (spellSmall >= 1) score += 0.5;

        return Math.max(0, Math.min(10, score));
    }

    private String getRecommendation(double rating) {
        if (rating >= 9.0) return "Mazo meta. Tu rival ya está llorando antes de empezar.";
        if (rating >= 8.0) return "Mazo sólido. Puedes subir ladder sin que te insulten (mucho).";
        if (rating >= 7.0) return "Mazo decente. No ganarás torneos pero al menos es divertido.";
        if (rating >= 6.0) return "Mazo mediocre. Tu rival bosteza mientras te gana.";
        if (rating >= 5.0) return "Mazo flojo. ¿Lo armaste con los ojos cerrados?";
        return "Mazo basura. Hasta un bot de arena 1 te ganaría con esto.";
    }

    private List<String> identifyStrengths(double elixir, double rarity, double versatility, double composition,
                                           Map<CardCategory, Integer> comp) {
        List<String> strengths = new java.util.ArrayList<>();

        // Composición estratégica con humor
        int winConditions = comp.getOrDefault(CardCategory.WIN_CONDITION, 0);
        if (winConditions >= 1 && winConditions <= 2) {
            strengths.add("Tienes win condition clara. Al menos sabes cómo se gana.");
        }

        int antiAir = comp.getOrDefault(CardCategory.ANTI_AIR, 0);
        if (antiAir >= 2) {
            strengths.add("Buena defensa antiaérea. Los usuarios de Lumberloon te odian.");
        }

        int bigSpells = comp.getOrDefault(CardCategory.SPELL_BIG, 0);
        int smallSpells = comp.getOrDefault(CardCategory.SPELL_SMALL, 0);
        if (bigSpells >= 1 && smallSpells >= 1) {
            strengths.add("Hechizos bien distribuidos. Puedes matar enjambres Y bombear torres.");
        }

        int buildings = comp.getOrDefault(CardCategory.BUILDING, 0);
        if (buildings >= 1) {
            strengths.add("Tienes edificio. Los Hog Riders y Giants lloran.");
        }

        int tanks = comp.getOrDefault(CardCategory.TANK, 0);
        if (tanks >= 1 && tanks <= 2) {
            strengths.add("Buen frontline. Tus tropas no mueren como moscas... tanto.");
        }

        if (elixir >= 9.0) {
            strengths.add("Costo de elixir perfecto. Ciclas más rápido que tu rival piensa.");
        }
        if (composition >= 8.0) {
            strengths.add("Composición de pro player. ¿Copiaste del top ladder?");
        }
        if (versatility >= 8.0) {
            strengths.add("Versátil como navaja suiza. Tienes respuesta para todo.");
        }

        if (strengths.isEmpty()) {
            strengths.add("Puntos fuertes: que es gratis jugar Clash Royale.");
        }

        return strengths;
    }

    private List<String> identifyWeaknesses(double elixir, double rarity, double versatility, double composition,
                                            List<String> compositionIssues) {
        List<String> weaknesses = new java.util.ArrayList<>();

        if (elixir < 6.0) weaknesses.add("Tu costo de elixir está raro. O muy caro o muy barato.");
        if (composition < 6.0) weaknesses.add("La composición está más perdida que gringo en taquería.");

        // Traducir los issues de composición a versiones con humor
        for (String issue : compositionIssues) {
            weaknesses.add(translateIssueWithHumor(issue));
        }

        if (weaknesses.isEmpty()) {
            weaknesses.add("No encontramos debilidades obvias. Eso o el algoritmo se rindió.");
        }

        return weaknesses;
    }

    private String translateIssueWithHumor(String issue) {
        if (issue.contains("Sin carta de victoria")) {
            return "Sin win condition. ¿Cómo piensas tirar torres? ¿Con la mirada?";
        }
        if (issue.contains("Demasiadas cartas de victoria")) {
            return "Muchas win conditions. Decidite por una, no sos un buffet.";
        }
        if (issue.contains("Sin hechizos")) {
            return "Sin hechizos. Un Skeleton Army te va a hacer llorar.";
        }
        if (issue.contains("Demasiados hechizos")) {
            return "Muchos hechizos. ¿Qué eres, Harry Potter? Necesitas tropas.";
        }
        if (issue.contains("Sin hechizo grande")) {
            return "Sin big spell. Un Wizard atrás de un tanque te destruye.";
        }
        if (issue.contains("Sin hechizo pequeño")) {
            return "Sin small spell. Skeleton Army y Goblin Gang te hacen picadillo.";
        }
        if (issue.contains("Sin defensa antiárea")) {
            return "CERO antiaérea. Un Balloon te saca del juego en 10 segundos.";
        }
        if (issue.contains("Poca defensa antiárea")) {
            return "Poca antiaérea. Si te sacan el counter, adiós torres.";
        }
        if (issue.contains("Sin tanque")) {
            return "Sin tanque. Tus tropas mueren antes de cruzar el puente.";
        }
        if (issue.contains("Demasiadas tropas enjambre")) {
            return "Demasiado enjambre. Un Fireball y te quedas sin mazo.";
        }
        return issue;
    }
}