package com.clashroyale.clashchecker.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Deck {
    private String id;
    private String name;
    private List<Card> cards;
    private Double averageElixirCost;
    private DeckStats stats;
}