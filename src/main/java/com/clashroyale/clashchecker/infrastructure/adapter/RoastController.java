package com.clashroyale.clashchecker.infrastructure.adapter;

import com.clashroyale.clashchecker.application.dto.BattleRoastResponse;
import com.clashroyale.clashchecker.application.dto.CowardRatingResponse;
import com.clashroyale.clashchecker.application.dto.DuelResponse;
import com.clashroyale.clashchecker.application.dto.RoastPlayerResponse;
import com.clashroyale.clashchecker.application.service.CowardRatingService;
import com.clashroyale.clashchecker.domain.model.Card;
import com.clashroyale.clashchecker.domain.model.CowardCardScore;
import com.clashroyale.clashchecker.domain.model.CowardRating;
import com.clashroyale.clashchecker.domain.model.IconUrls;
import com.clashroyale.clashchecker.infrastructure.client.ClashRoyaleApiClient;
import com.clashroyale.clashchecker.infrastructure.client.response.BattleLogResponse;
import com.clashroyale.clashchecker.infrastructure.client.response.PlayerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/roast")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RoastController {

    private final ClashRoyaleApiClient apiClient;
    private final CowardRatingService cowardRatingService;

    @GetMapping("/player/{playerTag}")
    public ResponseEntity<RoastPlayerResponse> roastPlayer(@PathVariable String playerTag) {
        PlayerResponse player = apiClient.getPlayer(playerTag);

        if (player == null) {
            return ResponseEntity.notFound().build();
        }

        if (player.getCurrentDeck() == null || player.getCurrentDeck().size() != 8) {
            return ResponseEntity.badRequest().build();
        }

        List<Card> cards = mapCurrentDeckToCards(player.getCurrentDeck());
        CowardRating rating = cowardRatingService.calculateCowardRating(cards);
        CowardRatingResponse cowardResponse = buildCowardResponse(rating, cards);

        RoastPlayerResponse response = RoastPlayerResponse.builder()
                .playerName(player.getName())
                .playerTag(player.getTag())
                .trophies(player.getTrophies())
                .bestTrophies(player.getBestTrophies())
                .cowardRating(cowardResponse)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/player/{playerTag}/battles")
    public ResponseEntity<BattleRoastResponse> roastBattleLog(@PathVariable String playerTag) {
        PlayerResponse player = apiClient.getPlayer(playerTag);
        if (player == null) {
            return ResponseEntity.notFound().build();
        }

        List<BattleLogResponse> battles = apiClient.getBattleLog(playerTag);
        if (battles == null || battles.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        List<BattleRoastResponse.BattleRoast> battleRoasts = new ArrayList<>();
        Map<String, Integer> cardUsageCount = new HashMap<>();
        int totalCoward = 0;
        int wins = 0;
        int losses = 0;

        for (BattleLogResponse battle : battles) {
            if (battle.getTeam() == null || battle.getTeam().isEmpty()) continue;

            BattleLogResponse.BattlePlayer teamPlayer = battle.getTeam().get(0);
            int opponentCrowns = (battle.getOpponent() != null && !battle.getOpponent().isEmpty())
                    ? battle.getOpponent().get(0).getCrowns() : 0;

            if (teamPlayer.getCards() == null || teamPlayer.getCards().size() != 8) continue;

            List<Card> battleCards = teamPlayer.getCards().stream()
                    .map(bc -> Card.builder()
                            .id(bc.getId())
                            .name(bc.getName())
                            .elixirCost(bc.getElixirCost())
                            .rarity(bc.getRarity())
                            .iconUrls(bc.getIconUrls() != null ? IconUrls.builder()
                                    .medium(bc.getIconUrls().getMedium())
                                    .build() : null)
                            .build())
                    .collect(Collectors.toList());

            CowardRating battleRating = cowardRatingService.calculateCowardRating(battleCards);
            totalCoward += battleRating.getPercentage();

            boolean won = teamPlayer.getCrowns() > opponentCrowns;
            if (won) wins++;
            else losses++;

            // Track card usage
            for (Card card : battleCards) {
                if (CowardCardScore.getScoreForCard(card.getName()) >= 7) {
                    cardUsageCount.merge(card.getName(), 1, Integer::sum);
                }
            }

            String roastMsg = won
                    ? getBattleWinRoast(battleRating.getPercentage())
                    : getBattleLossRoast(battleRating.getPercentage());

            battleRoasts.add(BattleRoastResponse.BattleRoast.builder()
                    .battleType(battle.getType())
                    .battleTime(battle.getBattleTime())
                    .playerCrowns(teamPlayer.getCrowns())
                    .opponentCrowns(opponentCrowns)
                    .won(won)
                    .cowardPercentage(battleRating.getPercentage())
                    .cowardTitle(battleRating.getTitle())
                    .cardNames(battleCards.stream().map(Card::getName).collect(Collectors.toList()))
                    .roastMessage(roastMsg)
                    .build());
        }

        // Summary
        int avgCoward = battleRoasts.isEmpty() ? 0 : totalCoward / battleRoasts.size();
        String mostUsedCard = cardUsageCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Ninguna carta cobarde");
        int mostUsedCount = cardUsageCount.values().stream().max(Integer::compareTo).orElse(0);

        String overallRoast = getOverallBattleRoast(avgCoward, wins, losses, mostUsedCard, mostUsedCount, battleRoasts.size());

        BattleRoastResponse.BattleSummary summary = BattleRoastResponse.BattleSummary.builder()
                .totalBattles(battleRoasts.size())
                .wins(wins)
                .losses(losses)
                .averageCowardPercentage(avgCoward)
                .mostUsedCowardCard(mostUsedCard)
                .mostUsedCowardCardCount(mostUsedCount)
                .overallRoast(overallRoast)
                .build();

        return ResponseEntity.ok(BattleRoastResponse.builder()
                .playerName(player.getName())
                .playerTag(player.getTag())
                .battles(battleRoasts)
                .summary(summary)
                .build());
    }

    @GetMapping("/duel/{tag1}/{tag2}")
    public ResponseEntity<DuelResponse> duel(@PathVariable String tag1, @PathVariable String tag2) {
        PlayerResponse player1 = apiClient.getPlayer(tag1);
        PlayerResponse player2 = apiClient.getPlayer(tag2);

        if (player1 == null || player2 == null) {
            return ResponseEntity.notFound().build();
        }

        if (player1.getCurrentDeck() == null || player1.getCurrentDeck().size() != 8 ||
                player2.getCurrentDeck() == null || player2.getCurrentDeck().size() != 8) {
            return ResponseEntity.badRequest().build();
        }

        List<Card> cards1 = mapCurrentDeckToCards(player1.getCurrentDeck());
        List<Card> cards2 = mapCurrentDeckToCards(player2.getCurrentDeck());

        CowardRating rating1 = cowardRatingService.calculateCowardRating(cards1);
        CowardRating rating2 = cowardRatingService.calculateCowardRating(cards2);

        CowardRatingResponse response1 = buildCowardResponse(rating1, cards1);
        CowardRatingResponse response2 = buildCowardResponse(rating2, cards2);

        String winnerId = rating1.getPercentage() >= rating2.getPercentage() ? player1.getTag() : player2.getTag();
        String verdict = getDuelVerdict(player1.getName(), player2.getName(),
                rating1.getPercentage(), rating2.getPercentage());

        return ResponseEntity.ok(DuelResponse.builder()
                .player1(DuelResponse.DuelPlayer.builder()
                        .name(player1.getName())
                        .tag(player1.getTag())
                        .trophies(player1.getTrophies())
                        .cowardPercentage(rating1.getPercentage())
                        .cowardTitle(rating1.getTitle())
                        .emoji(rating1.getEmoji())
                        .cowardRating(response1)
                        .build())
                .player2(DuelResponse.DuelPlayer.builder()
                        .name(player2.getName())
                        .tag(player2.getTag())
                        .trophies(player2.getTrophies())
                        .cowardPercentage(rating2.getPercentage())
                        .cowardTitle(rating2.getTitle())
                        .emoji(rating2.getEmoji())
                        .cowardRating(response2)
                        .build())
                .winnerId(winnerId)
                .verdict(verdict)
                .build());
    }

    // === HELPERS ===

    private List<Card> mapCurrentDeckToCards(List<PlayerResponse.CurrentDeckCard> currentDeck) {
        return currentDeck.stream()
                .map(dc -> Card.builder()
                        .id(dc.getId())
                        .name(dc.getName())
                        .elixirCost(dc.getElixirCost())
                        .rarity(dc.getRarity())
                        .iconUrls(dc.getIconUrls() != null ? IconUrls.builder()
                                .medium(dc.getIconUrls().getMedium())
                                .evolutionMedium(dc.getIconUrls().getEvolutionMedium())
                                .build() : null)
                        .build())
                .collect(Collectors.toList());
    }

    private CowardRatingResponse buildCowardResponse(CowardRating rating, List<Card> cards) {
        List<CowardRatingResponse.CowardCardInfo> cardInfos = cards.stream()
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

        return CowardRatingResponse.builder()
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
    }

    private String getBattleWinRoast(int percentage) {
        if (percentage >= 70) return "Ganaste... con un mazo cobarde. No cuenta.";
        if (percentage >= 50) return "Victoria sospechosa. Ese mazo huele a queso.";
        if (percentage >= 30) return "Ganaste con algo de dignidad. Bien por ti.";
        return "Victoria limpia. Así se juega.";
    }

    private String getBattleLossRoast(int percentage) {
        if (percentage >= 70) return "Perdiste CON un mazo cobarde. Eso es otro nivel de malo.";
        if (percentage >= 50) return "Ni siendo rata pudiste ganar. Triste.";
        if (percentage >= 30) return "Perdiste honorablemente. Al menos tienes dignidad.";
        return "Perdiste con un mazo honesto. Respeto en la derrota.";
    }

    private String getOverallBattleRoast(int avgCoward, int wins, int losses, String topCard, int topCount, int total) {
        StringBuilder sb = new StringBuilder();

        if (avgCoward >= 60) {
            sb.append("Promedio de cobardía del ").append(avgCoward).append("% en tus batallas. Eres consistente en ser rata. ");
        } else if (avgCoward >= 40) {
            sb.append("Cobardía promedio de ").append(avgCoward).append("%. Estás en la zona gris entre honor y cobardía. ");
        } else {
            sb.append("Solo ").append(avgCoward).append("% de cobardía promedio. Jugador relativamente honorable. ");
        }

        if (topCount > 0) {
            sb.append("Usaste ").append(topCard).append(" en ").append(topCount).append(" de ").append(total).append(" batallas. ");
            if (topCount >= total / 2) {
                sb.append("Es tu carta de cabecera. Adicto confirmado.");
            }
        }

        double winRate = total > 0 ? (wins / (double) total) * 100 : 0;
        if (winRate >= 70 && avgCoward >= 50) {
            sb.append(" Ganas mucho pero con mazos sucios. Victoria sin honor.");
        } else if (winRate < 40 && avgCoward >= 50) {
            sb.append(" Eres cobarde Y pierdes. Lo peor de ambos mundos.");
        }

        return sb.toString().trim();
    }

    private String getDuelVerdict(String name1, String name2, int pct1, int pct2) {
        int diff = Math.abs(pct1 - pct2);
        String winner = pct1 >= pct2 ? name1 : name2;
        String loser = pct1 >= pct2 ? name2 : name1;
        int winnerPct = Math.max(pct1, pct2);
        int loserPct = Math.min(pct1, pct2);

        if (diff <= 5) {
            return "Empate técnico de cobardía. " + name1 + " (" + pct1 + "%) vs " + name2 + " (" + pct2 + "%). Son igual de ratas.";
        }
        if (diff >= 40) {
            return winner + " (" + winnerPct + "%) DESTRUYE a " + loser + " (" + loserPct + "%) en cobardía. Ni se acerca. " + winner + " es el rey de las ratas.";
        }
        if (diff >= 20) {
            return winner + " (" + winnerPct + "%) es claramente más cobarde que " + loser + " (" + loserPct + "%). La diferencia es notable.";
        }
        return winner + " (" + winnerPct + "%) le gana por poco a " + loser + " (" + loserPct + "%) en cobardía. Pelea cerrada de ratas.";
    }
}
