package com.clashroyale.clashchecker.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoastPlayerResponse {
    private String playerName;
    private String playerTag;
    private Integer trophies;
    private Integer bestTrophies;
    private CowardRatingResponse cowardRating;
}
