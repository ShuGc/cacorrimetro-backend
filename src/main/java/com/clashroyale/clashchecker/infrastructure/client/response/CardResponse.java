package com.clashroyale.clashchecker.infrastructure.client.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardResponse {
    private String name;
    private Integer id;
    private Integer maxLevel;
    private Integer maxEvolutionLevel;
    private Integer elixirCost;
    private IconUrlsResponse iconUrls;
    private String rarity;
}