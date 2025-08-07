package com.yolo.bringit.gameservice.dto.gRpc;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class FaceAnalysisResponseDto {
    @JsonProperty("userId")
    private int userId;

    @JsonProperty("result")
    private String result;

    @JsonProperty("top_emotions")
    private List<String> topEmotions;

    @JsonProperty("error")
    private String error;
}