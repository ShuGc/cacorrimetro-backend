package com.clashroyale.clashchecker.infrastructure.client;


import com.clashroyale.clashchecker.infrastructure.client.response.BattleLogResponse;
import com.clashroyale.clashchecker.infrastructure.client.response.CardListResponse;
import com.clashroyale.clashchecker.infrastructure.client.response.PlayerResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import com.clashroyale.clashchecker.infrastructure.client.response.CardResponse;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClashRoyaleApiClient {

    private final WebClient webClient;

    public List<CardResponse> getCards() {
        log.info("Fetching all cards from Clash Royale API");

        CardListResponse response = webClient.get()
                .uri("/cards")
                .retrieve()
                .bodyToMono(CardListResponse.class)
                .block();

        return response != null ? response.getItems() : List.of();
    }

    public PlayerResponse getPlayer(String playerTag) {
        String cleanTag = playerTag.replace("#", "");
        log.info("Fetching player data for tag: #{}", cleanTag);

        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/players/{tag}")
                            .build("#" + cleanTag))
                    .retrieve()
                    .bodyToMono(PlayerResponse.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Player not found: {}", cleanTag);
            return null;
        } catch (WebClientResponseException.Forbidden e) {
            log.error("Access denied for player: {}", cleanTag);
            return null;
        }
    }

    public List<BattleLogResponse> getBattleLog(String playerTag) {
        String cleanTag = playerTag.replace("#", "");
        log.info("Fetching battle log for tag: #{}", cleanTag);

        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/players/{tag}/battlelog")
                            .build("#" + cleanTag))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<BattleLogResponse>>() {})
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Battle log not found for: {}", cleanTag);
            return List.of();
        } catch (WebClientResponseException.Forbidden e) {
            log.error("Access denied for battle log: {}", cleanTag);
            return List.of();
        }
    }
}
