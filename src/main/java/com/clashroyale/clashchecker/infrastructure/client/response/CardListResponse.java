package com.clashroyale.clashchecker.infrastructure.client.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CardListResponse {
    private List<CardResponse> items;
}
