package com.clashroyale.clashchecker.domain.model;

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
public class DeckRating {
    private Double overallRating;      // 0-10
    private Double elixirScore;        // 0-10
    private Double rarityBalance;      // 0-10
    private Double composition;
    private Double versatility;        // 0-10
    private Double synergy;            // 0-10
    private String recommendation;
    private List<String> strengths;
    private List<String> weaknesses;
    private Map<CardCategory, Integer> deckComposition;
}