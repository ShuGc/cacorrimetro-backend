package com.clashroyale.clashchecker.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BattleRoastResponse {
    private String playerName;
    private String playerTag;
    private List<BattleRoast> battles;
    private BattleSummary summary;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BattleRoast {
        private String battleType;
        private String battleTime;
        private int playerCrowns;
        private int opponentCrowns;
        private boolean won;
        private int cowardPercentage;
        private String cowardTitle;
        private List<String> cardNames;
        private String roastMessage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BattleSummary {
        private int totalBattles;
        private int wins;
        private int losses;
        private int averageCowardPercentage;
        private String mostUsedCowardCard;
        private int mostUsedCowardCardCount;
        private String overallRoast;
    }
}
