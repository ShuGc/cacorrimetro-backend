package com.clashroyale.clashchecker.application.service;

import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.CardCategory;
import com.clashroyale.clashchecker.domain.model.CardType;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CardCategorizationService {

    public CardCategory categorizeCard(Card card) {
        return CardType.getCategoryForCard(card.getName());
    }

    public Map<CardCategory, Integer> analyzeDeckComposition(List<Card> cards) {
        Map<CardCategory, Integer> composition = new EnumMap<>(CardCategory.class);

        for (Card card : cards) {
            CardCategory category = categorizeCard(card);
            composition.put(category, composition.getOrDefault(category, 0) + 1);
        }

        return composition;
    }

    public List<String> getDeckCompositionIssues(Map<CardCategory, Integer> composition) {
        List<String> issues = new ArrayList<>();

        int winConditions = composition.getOrDefault(CardCategory.WIN_CONDITION, 0);
        if (winConditions == 0) {
            issues.add("Sin carta de victoria (Win Condition)");
        } else if (winConditions > 2) {
            issues.add("Demasiadas cartas de victoria (" + winConditions + ")");
        }

        int bigSpells = composition.getOrDefault(CardCategory.SPELL_BIG, 0);
        int smallSpells = composition.getOrDefault(CardCategory.SPELL_SMALL, 0);
        int totalSpells = bigSpells + smallSpells;

        if (totalSpells == 0) {
            issues.add("Sin hechizos para defensa");
        } else if (totalSpells > 3) {
            issues.add("Demasiados hechizos (" + totalSpells + ")");
        }

        if (bigSpells == 0) {
            issues.add("Sin hechizo grande (daño pesado)");
        }

        if (smallSpells == 0) {
            issues.add("Sin hechizo pequeño (anti-enjambre)");
        }

        int antiAir = composition.getOrDefault(CardCategory.ANTI_AIR, 0);
        if (antiAir == 0) {
            issues.add("Sin defensa antiárea - vulnerable a Globo/Dragones");
        } else if (antiAir == 1) {
            issues.add("Poca defensa antiárea (solo 1 carta)");
        }

        int tanks = composition.getOrDefault(CardCategory.TANK, 0);
        if (tanks == 0) {
            issues.add("Sin tanque para absorber daño");
        }

        int swarm = composition.getOrDefault(CardCategory.SWARM, 0);
        if (swarm > 3) {
            issues.add("Demasiadas tropas enjambre - vulnerable a hechizos");
        }

        return issues;
    }

    public List<String> getDeckCompositionStrengths(Map<CardCategory, Integer> composition) {
        List<String> strengths = new ArrayList<>();

        int winConditions = composition.getOrDefault(CardCategory.WIN_CONDITION, 0);
        if (winConditions >= 1 && winConditions <= 2) {
            strengths.add("Tiene " + winConditions + " win condition(s) clara(s)");
        }

        int antiAir = composition.getOrDefault(CardCategory.ANTI_AIR, 0);
        if (antiAir >= 2) {
            strengths.add("Excelente defensa antiárea (" + antiAir + " cartas)");
        }

        int bigSpells = composition.getOrDefault(CardCategory.SPELL_BIG, 0);
        int smallSpells = composition.getOrDefault(CardCategory.SPELL_SMALL, 0);
        if (bigSpells >= 1 && smallSpells >= 1) {
            strengths.add("Balance perfecto de hechizos");
        }

        int buildings = composition.getOrDefault(CardCategory.BUILDING, 0);
        if (buildings >= 1) {
            strengths.add("Tiene edificio para defensa/distracción");
        }

        int tanks = composition.getOrDefault(CardCategory.TANK, 0);
        if (tanks >= 1 && tanks <= 2) {
            strengths.add("Buen balance de tanques");
        }

        return strengths;
    }
}
