package com.clashroyale.clashchecker.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DuelResponse {
    private DuelPlayer player1;
    private DuelPlayer player2;
    private String winnerId; // tag del más cobarde
    private String verdict;  // Mensaje del veredicto

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DuelPlayer {
        private String name;
        private String tag;
        private Integer trophies;
        private int cowardPercentage;
        private String cowardTitle;
        private String emoji;
        private CowardRatingResponse cowardRating;
    }
}
