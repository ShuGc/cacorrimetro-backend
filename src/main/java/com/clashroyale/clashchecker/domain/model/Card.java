package com.clashroyale.clashchecker.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    private String name;
    private Integer id;
    private Integer maxLevel;
    private Integer maxEvolutionLevel;
    private Integer elixirCost;
    private IconUrls iconUrls;
    private String rarity;
}
