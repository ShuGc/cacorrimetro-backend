package com.clashroyale.clashchecker.infrastructure.client.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayerResponse {
    private String tag;
    private String name;
    private Integer trophies;
    private Integer bestTrophies;
    private Integer expLevel;
    private List<CurrentDeckCard> currentDeck;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CurrentDeckCard {
        private String name;
        private Integer id;
        private Integer level;
        private Integer maxLevel;
        private Integer elixirCost;
        private IconUrlsResponse iconUrls;
        private String rarity;
    }
}
