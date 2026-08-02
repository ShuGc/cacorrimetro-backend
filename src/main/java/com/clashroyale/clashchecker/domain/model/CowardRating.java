package com.clashroyale.clashchecker.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CowardRating {
    private int totalScore;           // Puntaje total de cobardía (0-100+)
    private int percentage;           // Porcentaje de cobardía (0-100)
    private String title;             // Título del cobarde
    private String roastMessage;      // Mensaje principal de roast
    private String emoji;             // Emoji representativo
    private List<String> cardRoasts;  // Roasts individuales por carta
    private List<String> comboBonus;  // Bonificaciones por combos detectados
    private Map<String, Integer> cardScores; // Puntaje por cada carta
    private int comboPoints;          // Puntos extra por combos
    private String recommendation;    // Recomendación sarcástica
}
