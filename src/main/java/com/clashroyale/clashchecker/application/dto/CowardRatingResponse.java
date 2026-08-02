package com.clashroyale.clashchecker.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CowardRatingResponse {
    private int totalScore;
    private int percentage;
    private String title;
    private String roastMessage;
    private String emoji;
    private List<String> cardRoasts;
    private List<String> comboBonus;
    private Map<String, Integer> cardScores;
    private int comboPoints;
    private String recommendation;
    private List<CowardCardInfo> cards;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CowardCardInfo {
        private String id;
        private String name;
        private Integer elixirCost;
        private String rarity;
        private String imageUrl;
        private int cowardScore;
        private String roast;
    }
}
