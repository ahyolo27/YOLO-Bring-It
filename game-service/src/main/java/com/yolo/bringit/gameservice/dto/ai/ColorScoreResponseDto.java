package com.yolo.bringit.gameservice.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ColorScoreResponseDto {
    @JsonProperty("userId")
    private int userId;

    @JsonProperty("result")
    private String result;

    @JsonProperty("colorScore")
    private double colorScore; // 유사도 점수 (%)

    @JsonProperty("error")
    private String error;
}