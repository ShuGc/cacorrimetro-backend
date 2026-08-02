package com.clashroyale.clashchecker.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeckStats {
    private Integer totalCards;
    private Double averageElixir;
    private Integer commonCards;
    private Integer rareCards;
    private Integer epicCards;
    private Integer legendaryCards;
    private Integer championCards;
}
