package com.clashroyale.clashchecker.application.dto.service;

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
public class DeckRatingDTO {
    private Double overallRating;
    private Double elixirScore;
    private Double rarityBalance;
    private Double versatility;
    private Double synergy;
    private String recommendation;
    private List<String> strengths;
    private List<String> weaknesses;
    private Map<String, Integer> deckComposition;
}
