package com.clashroyale.clashchecker.application.dto.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeckDTO {
    private String id;
    private String name;
    private List<CardDTO> cards;
    private Double averageElixirCost;
    private DeckStatsDTO stats;
    private DeckRatingDTO rating;
}
