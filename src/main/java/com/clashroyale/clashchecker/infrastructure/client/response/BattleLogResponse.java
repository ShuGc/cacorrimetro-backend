package com.clashroyale.clashchecker.infrastructure.client.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BattleLogResponse {
    private String type;
    private String battleTime;
    private List<BattlePlayer> team;
    private List<BattlePlayer> opponent;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BattlePlayer {
        private String tag;
        private String name;
        private Integer trophies;
        private Integer crowns;
        private List<BattleCard> cards;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BattleCard {
        private String name;
        private Integer id;
        private Integer level;
        private Integer elixirCost;
        private IconUrlsResponse iconUrls;
        private String rarity;
    }
}
