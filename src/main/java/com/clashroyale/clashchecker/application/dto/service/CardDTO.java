package com.clashroyale.clashchecker.application.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDTO {
    private String id;
    private String name;
    private Integer maxLevel;
    private Integer maxEvolutionLevel;
    private Integer elixirCost;
    private String rarity;
    private String imageUrl;
    private String evolutionImageUrl;
}
