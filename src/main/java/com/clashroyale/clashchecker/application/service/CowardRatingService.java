package com.clashroyale.clashchecker.application.service;

import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.CowardCardScore;
import com.clashroyale.clashchecker.domain.model.CowardRating;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CowardRatingService {

    private static final int MAX_CARD_SCORE = 80; // 8 cartas * 10 max

    public CowardRating calculateCowardRating(List<Card> cards) {
        // Calcular puntaje individual por carta
        Map<String, Integer> cardScores = new LinkedHashMap<>();
        List<String> cardRoasts = new ArrayList<>();
        int baseScore = 0;

        for (Card card : cards) {
            int score = CowardCardScore.getScoreForCard(card.getName());
            String roast = CowardCardScore.getRoastForCard(card.getName());
            cardScores.put(card.getName(), score);
            baseScore += score;

            if (score >= 8) {
                cardRoasts.add(card.getName() + ": " + roast);
            }
        }

        // Detectar combos de cobardía
        List<String> comboBonus = new ArrayList<>();
        int comboPoints = calculateComboPoints(cards, comboBonus);

        // Puntaje total
        int totalScore = baseScore + comboPoints;

        // Calcular porcentaje (sobre un máximo teórico de 100)
        int maxPossible = MAX_CARD_SCORE + 50; // base + combos posibles
        int percentage = Math.min(100, (int) ((totalScore / (double) maxPossible) * 100));

        // Si tiene Mega Knight + Ebarbs, mínimo 85%
        if (hasCard(cards, "Mega Knight") && hasCard(cards, "Elite Barbarians")) {
            percentage = Math.max(percentage, 85);
        }

        // Determinar título y roast
        String title = getTitle(percentage);
        String roastMessage = getRoastMessage(percentage, cards);
        String emoji = getEmoji(percentage);
        String recommendation = getRecommendation(percentage, cards);

        return CowardRating.builder()
                .totalScore(totalScore)
                .percentage(percentage)
                .title(title)
                .roastMessage(roastMessage)
                .emoji(emoji)
                .cardRoasts(cardRoasts)
                .comboBonus(comboBonus)
                .cardScores(cardScores)
                .comboPoints(comboPoints)
                .recommendation(recommendation)
                .build();
    }

    private int calculateComboPoints(List<Card> cards, List<String> comboBonus) {
        int points = 0;

        // Mega Knight + Elite Barbarians = ULTRA COBARDE
        if (hasCard(cards, "Mega Knight") && hasCard(cards, "Elite Barbarians")) {
            points += 15;
            comboBonus.add("+15 COMBO: Mega Knight + Ebarbs. El dúo más odiado de la historia.");
        }

        // Ebarbs + Rage = Crimen de guerra
        if (hasCard(cards, "Elite Barbarians") && hasCard(cards, "Rage")) {
            points += 12;
            comboBonus.add("+12 COMBO: Ebarbs + Rage. Crímenes de guerra confirmados.");
        }

        // Balloon + Freeze = Loon Freeze
        if (hasCard(cards, "Balloon") && hasCard(cards, "Freeze")) {
            points += 10;
            comboBonus.add("+10 COMBO: Balloon + Freeze. Tu rival rompió el celular.");
        }

        // Lumberjack + Balloon = Lumberloon
        if (hasCard(cards, "Lumberjack") && hasCard(cards, "Balloon")) {
            points += 8;
            comboBonus.add("+8 COMBO: Lumberloon. La lobotomía hecha mazo.");
        }

        // X-Bow + Tesla = Turtle
        if (hasCard(cards, "X-Bow") && hasCard(cards, "Tesla")) {
            points += 8;
            comboBonus.add("+8 COMBO: X-Bow + Tesla. Rata atrincherada detectada.");
        }

        // X-Bow + Tornado = Anti-fun
        if (hasCard(cards, "X-Bow") && hasCard(cards, "Tornado")) {
            points += 6;
            comboBonus.add("+6 COMBO: X-Bow + Tornado. Anti-diversión certificada.");
        }

        // Mega Knight + Wizard = Midladder classic
        if (hasCard(cards, "Mega Knight") && hasCard(cards, "Wizard")) {
            points += 8;
            comboBonus.add("+8 COMBO: MK + Wizard. El menú del midladder.");
        }

        // Mega Knight + Witch = Arena 5 flashbacks
        if (hasCard(cards, "Mega Knight") && hasCard(cards, "Witch")) {
            points += 7;
            comboBonus.add("+7 COMBO: MK + Witch. Flashbacks de arena 5.");
        }

        // Electro Giant + Tornado = Imán de cobardía
        if (hasCard(cards, "Electro Giant") && hasCard(cards, "Tornado")) {
            points += 10;
            comboBonus.add("+10 COMBO: E-Giant + Tornado. Aspiras tropas al cobarde eléctrico.");
        }

        // Golem + Night Witch = Golem NW beatdown
        if (hasCard(cards, "Golem") && hasCard(cards, "Night Witch")) {
            points += 6;
            comboBonus.add("+6 COMBO: Golem + Night Witch. Pon golem atrás y ve a preparar café.");
        }

        // Royal Giant + Furnace = Spam combo
        if (hasCard(cards, "Royal Giant") && hasCard(cards, "Furnace")) {
            points += 7;
            comboBonus.add("+7 COMBO: Royal Giant + Furnace. Spam profesional.");
        }

        // Goblin Barrel + Princess = Log Bait
        if (hasCard(cards, "Goblin Barrel") && hasCard(cards, "Princess")) {
            points += 5;
            comboBonus.add("+5 COMBO: Barrel + Princess. Log bait. Juego de rata confirmado.");
        }

        // Triple spawner check
        long spawnerCount = cards.stream()
                .filter(c -> isSpawner(c.getName()))
                .count();
        if (spawnerCount >= 3) {
            points += 10;
            comboBonus.add("+10 COMBO: TRIPLE SPAWNER. Eres un NPC literal.");
        } else if (spawnerCount == 2) {
            points += 5;
            comboBonus.add("+5 COMBO: Doble spawner. Camino a ser un NPC.");
        }

        // Freeze + Graveyard
        if (hasCard(cards, "Freeze") && hasCard(cards, "Graveyard")) {
            points += 8;
            comboBonus.add("+8 COMBO: Freeze + Graveyard. RNG + Freeze = Máximo cringe.");
        }

        // Clone + cualquier tanque pesado
        if (hasCard(cards, "Clone") && (hasCard(cards, "Golem") || hasCard(cards, "Lava Hound"))) {
            points += 6;
            comboBonus.add("+6 COMBO: Clone + Tanque pesado. La apuesta del desesperado.");
        }

        // Mirror + Mega Knight o Ebarbs
        if (hasCard(cards, "Mirror") && (hasCard(cards, "Mega Knight") || hasCard(cards, "Elite Barbarians"))) {
            points += 8;
            comboBonus.add("+8 COMBO: Mirror + MK/Ebarbs. Cuando una rata no es suficiente, dos ratas.");
        }

        return points;
    }

    private boolean isSpawner(String cardName) {
        return cardName.equalsIgnoreCase("Furnace") ||
                cardName.equalsIgnoreCase("Goblin Hut") ||
                cardName.equalsIgnoreCase("Barbarian Hut") ||
                cardName.equalsIgnoreCase("Tombstone") ||
                cardName.equalsIgnoreCase("Goblin Drill");
    }

    private boolean hasCard(List<Card> cards, String cardName) {
        return cards.stream().anyMatch(c -> c.getName().equalsIgnoreCase(cardName));
    }

    private String getTitle(int percentage) {
        if (percentage >= 90) return "COBARDE SUPREMO";
        if (percentage >= 80) return "Rata Profesional";
        if (percentage >= 70) return "Desinstalador de Juegos Ajenos";
        if (percentage >= 60) return "Terrorista del Midladder";
        if (percentage >= 50) return "NPC con WiFi";
        if (percentage >= 40) return "Algo Sucio";
        if (percentage >= 30) return "Tibio";
        if (percentage >= 20) return "Casi Honorable";
        if (percentage >= 10) return "Jugador Decente";
        return "Caballero del Honor";
    }

    private String getRoastMessage(int percentage, List<Card> cards) {
        if (percentage >= 90) {
            if (hasCard(cards, "Mega Knight") && hasCard(cards, "Elite Barbarians")) {
                return "Mega Knight + Ebarbs. Felicidades, eres la razón por la que existe el botón de reportar. Tu rival no rompió el celular, rompió la mesa entera.";
            }
            return "Este mazo es un crimen contra la humanidad. Supercell debería banearte por daño psicológico colectivo. Eres la definición de 'si no puedo ganar con skill, gano con cancer'.";
        }
        if (percentage >= 80) {
            return "Tu mazo huele a midladder con cartas nivel 14 contra gente nivel 11. Eres el tipo de persona que hace BM con el Rey llorando después de ganar con Ebarbs Rage.";
        }
        if (percentage >= 70) {
            return "Cada vez que juegas este mazo, un jugador honesto desinstala Clash Royale. ¿Estás orgulloso? Porque deberías avergonzarte.";
        }
        if (percentage >= 60) {
            return "Tu mazo está en la frontera entre 'molesto' y 'deberías ir preso'. Tu rival seguro tiró el celular al menos una vez contra ti.";
        }
        if (percentage >= 50) {
            return "Ni cobarde supremo ni honorable. Estás en el limbo de los que quieren ganar fácil pero les da un poco de vergüenza admitirlo.";
        }
        if (percentage >= 40) {
            return "Hay algo de cobardía aquí, pero nada que te haga perder amigos. Todavía. Podrías ir por el camino oscuro si no te cuidas.";
        }
        if (percentage >= 30) {
            return "Mazo relativamente limpio. Tu rival no romperá el celular pero sí va a bufar un poco. Aceptable.";
        }
        if (percentage >= 20) {
            return "Casi un jugador honorable. Tus rivales te respetan... o al menos no te odian activamente.";
        }
        if (percentage >= 10) {
            return "Mazo de jugador con dignidad. Usas cartas que requieren cerebro. El mundo necesita más como tú.";
        }
        return "Eres un caballero del Clash Royale. Tu mazo es puro skill y honor. Los Larrys te saludan.";
    }

    private String getEmoji(int percentage) {
        if (percentage >= 90) return "\uD83D\uDC00"; // Rata
        if (percentage >= 80) return "\uD83E\uDDA8"; // Zorrillo
        if (percentage >= 70) return "\uD83D\uDCA9"; // Poop
        if (percentage >= 60) return "\uD83D\uDE21"; // Cara enojada
        if (percentage >= 50) return "\uD83D\uDE12"; // Cara neutral
        if (percentage >= 40) return "\uD83E\uDD28"; // Cara con ceja levantada
        if (percentage >= 30) return "\uD83D\uDE10"; // Neutral
        if (percentage >= 20) return "\uD83D\uDE42"; // Sonrisa leve
        if (percentage >= 10) return "\uD83D\uDC4D"; // Pulgar arriba
        return "\uD83D\uDC51"; // Corona
    }

    private String getRecommendation(int percentage, List<Card> cards) {
        if (percentage >= 90) {
            return "Recomendación: Desinstala el juego y reflexiona sobre tus decisiones de vida.";
        }
        if (percentage >= 80) {
            return "Recomendación: Busca un tutorial de 'cómo ganar con skill' en YouTube. Si es que existe para ti.";
        }
        if (percentage >= 70) {
            return "Recomendación: Quita al menos 2 cartas cobardes. Tus rivales te lo agradecerán. O no, porque probablemente no te importa.";
        }
        if (percentage >= 60) {
            return "Recomendación: Estás a una carta de cruzar la línea. Piensa si realmente quieres ser ESE tipo de jugador.";
        }
        if (percentage >= 50) {
            return "Recomendación: Podrías ir para cualquier lado. Elige sabiamente... o no. Es tu reputación.";
        }
        if (percentage >= 40) {
            return "Recomendación: Vas bien, pero unas cartas ahí huelen sospechoso. Vigílalas.";
        }
        if (percentage >= 30) {
            return "Recomendación: Mazo respetable. Sigue así y la comunidad no te odiará.";
        }
        if (percentage >= 20) {
            return "Recomendación: Buen mazo. Tus rivales te respetan aunque pierdan contra ti.";
        }
        return "Recomendación: Eres un ejemplo a seguir. Ojalá todos jugaran así.";
    }
}
