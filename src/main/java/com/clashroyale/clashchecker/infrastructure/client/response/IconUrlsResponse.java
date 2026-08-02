package com.clashroyale.clashchecker.infrastructure.client.response;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IconUrlsResponse {
    private String medium;
    private String evolutionMedium;
}
